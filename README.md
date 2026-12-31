# CrackWorldINvite — Minecraft 26.3

This project has two parts:

- `mod/`: Fabric client mod for every player.
- `relay/`: public WebSocket relay used for accounts, friend requests and world tunnels.

## Deploy the relay (one time)

1. Sign in to Render and open **New → Blueprint**.
2. Connect this GitHub repository and select branch `compatibility/mc-1.21.1-to-26.4`.
3. Render detects the root `render.yaml`. Review the service and click **Apply**.
4. Wait until the service is **Live**. Open its Render URL; it should show “CrackWorldINvite relay chal raha hai”.
5. In Minecraft, enter the secure WebSocket version of that URL in **Relay address**. Example: if Render gives `https://crackworldinvite-relay.onrender.com`, enter `wss://crackworldinvite-relay.onrender.com`.
6. Every friend uses the same relay address, but chooses their own Minecraft username and a new password (minimum 4 characters). The first login creates that username; later logins must use the same password.

The Render blueprint uses the free instance in Singapore. Free instances can sleep when idle and their local files are ephemeral; account/friend data may be lost after a restart or redeploy. This is a testing setup, not guaranteed permanent account storage. For persistent accounts, attach persistent storage or use a hosting plan that supports it.

## Use in game

1. Install the same compatible Fabric mod JAR on each player's Minecraft 26.3 client.
2. Main menu → **Login / Set Pass** → relay address, username, password → **Login**.
3. Main menu → **Add Friend** → enter your friend's exact in-game username → **Request bhejo**.
4. Your friend opens **Pending** and presses **Accept**.
5. Host opens a singleplayer world and presses **K** (or opens the friends/invite screen), then invites the online friend.
6. The friend accepts the invite from the friends screen.

Both players must be online on the same relay. Game traffic passes through the relay, so ping depends on the relay region and network. Invite/join behavior still needs real two-client testing after the relay is deployed.

## Security notes

- Use a unique password for this mod; never reuse an email, Microsoft, or banking password.
- Only add people you trust. The tunnel forwards the host's singleplayer world to the invited friend.
- The free Render instance may take around a minute to wake up after inactivity.
