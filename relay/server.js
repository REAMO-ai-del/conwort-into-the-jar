// CrackWorldINvite relay: accounts, friends, invites aur game traffic ka tunnel.
const fs = require('fs');
const http = require('http');
const crypto = require('crypto');
const { WebSocketServer, createWebSocketStream } = require('ws');

const PORT = process.env.PORT || 8080;
const DATA = process.env.DATA_FILE || 'users.json';
const KEY = process.env.RELAY_KEY || '';          // optional group password
const NAME = /^[A-Za-z0-9_]{3,16}$/;

const users = Object.assign(Object.create(null),
  fs.existsSync(DATA) ? JSON.parse(fs.readFileSync(DATA, 'utf8')) : {});
const save = () => fs.writeFileSync(DATA, JSON.stringify(users));
const online = new Map();   // id -> { ws, token }
const invites = new Map();  // host id -> Set(guest id)
const waiting = new Map();  // tunnel id -> { guest, host, timer }

const send = (ws, ...parts) => ws.readyState === 1 && ws.send(parts.join('\t'));
const hash = (pw, salt) => crypto.scryptSync(pw, salt, 32).toString('hex');
const safeEqual = (a, b) => a.length === b.length && crypto.timingSafeEqual(Buffer.from(a), Buffer.from(b));

function sendFriends(id) {
  const me = online.get(id);
  if (!me) return;
  const u = users[id];
  const rows = [
    ...u.friends.map(f => `${users[f].name},${online.has(f) ? 'online' : 'offline'}`),
    ...u.incoming.map(f => `${users[f].name},in`),
    ...Object.keys(users).filter(o => users[o].incoming.includes(id)).map(o => `${users[o].name},out`),
  ];
  send(me.ws, 'FRIENDS', ...rows);
}
const notifyFriends = id => users[id].friends.forEach(sendFriends);
const drop = (list, x) => { const i = list.indexOf(x); if (i >= 0) list.splice(i, 1); };

function login(ws, name, password) {
  if (!NAME.test(name || '')) return send(ws, 'ERR', 'Username 3-16 letters, numbers ya _ ka ho');
  if (!password || password.length < 4) return send(ws, 'ERR', 'Password kam se kam 4 characters');
  const id = name.toLowerCase();
  let u = users[id];
  if (!u) {
    const salt = crypto.randomBytes(16).toString('hex');
    u = users[id] = { name, salt, hash: hash(password, salt), friends: [], incoming: [] };
    save();
  } else if (!safeEqual(u.hash, hash(password, u.salt))) {
    return send(ws, 'ERR', 'Password galat hai (ya ye username kisi aur ka hai)');
  }
  const old = online.get(id);
  if (old) { send(old.ws, 'ERR', 'Ye account kahin aur login ho gaya'); old.ws.close(); }
  const token = crypto.randomBytes(24).toString('hex');
  ws.id = id;
  online.set(id, { ws, token });
  invites.delete(id);
  send(ws, 'OK', u.name, token);
  sendFriends(id);
  notifyFriends(id);
}

function command(ws, cmd, arg) {
  const id = ws.id, u = users[id];
  const other = String(arg || '').toLowerCase();
  const o = users[other];
  if (!o || other === id) return send(ws, 'ERR', 'Aisa koi player nahi mila (usne pehle login kiya hai?)');
  if (cmd === 'ADD') {
    if (u.friends.includes(other)) return;
    if (u.incoming.includes(other)) {            // uski request pehle se hai = accept
      drop(u.incoming, other); drop(o.incoming, id);
      u.friends.push(other); o.friends.push(id);
    } else if (!o.incoming.includes(id)) {
      o.incoming.push(id);
    }
  } else if (cmd === 'REMOVE') {                 // reject / cancel / unfriend
    drop(u.incoming, other); drop(o.incoming, id);
    drop(u.friends, other); drop(o.friends, id);
    invites.get(id)?.delete(other); invites.get(other)?.delete(id);
  } else if (cmd === 'INVITE') {
    if (!u.friends.includes(other)) return send(ws, 'ERR', 'Sirf friends ko invite kar sakte ho');
    if (!online.has(other)) return send(ws, 'ERR', o.name + ' offline hai');
    if (!invites.has(id)) invites.set(id, new Set());
    invites.get(id).add(other);
    send(online.get(other).ws, 'INVITE', u.name);
    return send(ws, 'INFO', 'Invite bhej diya: ' + o.name);
  } else return;
  save();
  sendFriends(id);
  sendFriends(other);
}

function control(ws) {
  let tries = 0;
  ws.on('message', (data, binary) => {
    if (binary) return;
    const [cmd, a, b] = data.toString().split('\t');
    if (cmd === 'PING') return;
    if (ws.id) return command(ws, cmd, a);
    if (cmd !== 'LOGIN' || ++tries > 5) return ws.close();
    login(ws, a, b);
  });
  ws.on('close', () => {
    if (!ws.id || online.get(ws.id)?.ws !== ws) return;
    online.delete(ws.id);
    invites.delete(ws.id);
    notifyFriends(ws.id);
  });
}

function pipe(a, b) {
  const x = createWebSocketStream(a), y = createWebSocketStream(b);
  const end = () => { x.destroy(); y.destroy(); };
  x.on('error', end).on('close', end);
  y.on('error', end).on('close', end);
  x.pipe(y); y.pipe(x);
}

const byToken = t => [...online].find(([, v]) => v.token === t)?.[0];

function tunnel(ws) {
  ws.once('message', data => {
    const [cmd, token, arg] = data.toString().split('\t');
    const me = byToken(token);
    if (!me) return ws.close();
    if (cmd === 'JOIN') {
      const host = String(arg || '').toLowerCase();
      if (!invites.get(host)?.has(me) || !online.has(host)) return ws.close();
      const id = crypto.randomBytes(12).toString('hex');
      const timer = setTimeout(() => { waiting.delete(id); ws.close(); }, 15000);
      waiting.set(id, { guest: ws, host, timer });
      ws.on('close', () => { clearTimeout(timer); waiting.delete(id); });
      send(online.get(host).ws, 'OPEN', id);
    } else if (cmd === 'HOST') {
      const w = waiting.get(arg);
      if (!w || w.host !== me) return ws.close();
      waiting.delete(arg);
      clearTimeout(w.timer);
      pipe(w.guest, ws);
      send(w.guest, 'READY');
      send(ws, 'READY');
    } else ws.close();
  });
}

const server = http.createServer((req, res) => {
  if (req.url === '/healthz') {
    res.writeHead(200, { 'content-type': 'text/plain; charset=utf-8' });
    return res.end('ok');
  }
  res.writeHead(200, { 'content-type': 'text/plain; charset=utf-8' });
  res.end('CrackWorldINvite relay chal raha hai');
});
const wss = new WebSocketServer({ server, maxPayload: 1 << 20 });
wss.on('connection', (ws, req) => {
  const url = new URL(req.url, 'http://x');
  if (KEY && url.searchParams.get('key') !== KEY) return ws.close();
  ws.alive = true;
  ws.on('pong', () => { ws.alive = true; });
  ws.on('error', () => {});
  (url.pathname === '/tunnel' ? tunnel : control)(ws);
});
setInterval(() => wss.clients.forEach(ws => {
  if (!ws.alive) return ws.terminate();
  ws.alive = false;
  ws.ping();
}), 30000);
server.listen(PORT, () => console.log('CrackWorldINvite relay port ' + PORT));
