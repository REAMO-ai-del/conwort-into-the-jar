# CrackWorldINvite (Fabric, Minecraft 1.21.1)

Do hisse hain: `mod/` (har dost ke game mein) aur `relay/` (internet par ek baar chalana hai).
Jar abhi build nahi hui; neeche Step 1 se banegi.

## Step 1: Jar banao (GitHub par, free)
1. github.com par nayi repository banao.
2. Is folder ki sab files upload karo. `.github/workflows/build.yml` zaroor ho
   (web par na aaye to "Add file > Create new file" mein ye poora naam likh kar paste karo).
3. Repo ke "Actions" tab mein "Build mod" ke green hone ka wait karo.
4. Us run ke neeche `CrackWorldINvite-jar` download karke unzip karo.
   Red ho to error copy karke mujhe bhejo.

## Step 2: Relay chalao (ek hi dost kare)
Render.com par "New > Web Service", apni repo chuno:
- Root Directory: `relay`
- Build Command: `npm install`
- Start Command: `npm start`
- Instance: Free
- Environment variable: `RELAY_KEY` = koi lamba secret lafz (sirf letters aur numbers)

Sab dost mod mein ye address dalein:
`wss://TUMHARA-NAAM.onrender.com/?key=TUMHARA_SECRET`

Free plan: 15 minute khali rahe to so jata hai (jagne mein ~1 minute), aur accounts mit
jate hain. Dobara Login karne se account phir ban jata hai; mod dost yaad rakhta hai aur
dono ke login karne par jod deta hai.

## Step 3: Install (har dost)
1. Minecraft 1.21.1 ke liye Fabric Loader install karo.
2. `mods` folder mein dalo: Fabric API (1.21.1) aur `CrackWorldINvite-mc1.21.1-1.0.0.jar`.

## Step 4: Khelo
1. Main menu par neeche left mein **LOG** > relay address, username, password > Login.
2. Upar **Friends** > dost ka username > Request bhejo. Dost "Pending" mein Accept kare.
3. Host apna world khole, **K** dabaye, dost ke naam par Invite kare.
4. Dost **Accept** dabaye. Bas.

K ko Options > Controls > Key Binds > CrackWorldINvite se badal sakte ho.

## Dhyan rakho
- Sirf un doston ko add karo jinhe jante ho. World offline-mode mein khulta hai.
- Koi aur password (bank, email) yahan use mat karo.
- Game traffic relay se ghoomta hai, is liye ping thoda zyada ho sakta hai.
  Relay ka region Pakistan/Dubai ke qareeb (jaise Singapore ya Frankfurt) chuno.
