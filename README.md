<img src="src/main/resources/assets/damage-swap/icon.png" width="128" align="right" alt="Logo: a heart between two arrows">

# Damage Swap

Take damage and you swap places with a random other player. Try to beat Minecraft anyway.

A Fabric mod for Minecraft 26.3 and newer. Only the server needs it, together with [Fabric API](https://modrinth.com/mod/fabric-api). It also works in singleplayer, but needs at least two players. Players who have a challenge mod installed see at the top right that it is on.

## How it works

- Only positions swap. Items and health stay with each player.
- It works between the Overworld, the Nether and the End.
- After a swap both players have 3 seconds of rest, so fire and lava don't swap people nonstop.
- The fall stops at a swap: whoever ends up in mid-air starts falling from there.
- Chat says who swapped with whom.

## Commands

It is off until an operator starts it.

| Command | What it does |
|---|---|
| `/challenge start damage-swap` | On for everyone |
| `/challenge start damage-swap <players>` | Only damage to these players causes a swap. Anyone can be the other one |
| `/challenge set damage-swap <0-600>` | The seconds of rest after a swap. 0 means every hit counts |
| `/challenge stop damage-swap` | Turns it off |

## Build

Needs Java 25. `./gradlew build` puts the mod in `build/libs`.

## More challenges

This mod is part of [Panic's Challenges](https://github.com/navaneethkrishna30/panics-challenges), a modpack with all of them.

## License

[MIT](LICENSE.txt). You can freely use, copy, change and share this mod, also in your own mods, modpacks and videos. In return, credit it with a link to this repository: <https://github.com/navaneethkrishna30/damage-swap>. The license text has that link, so keep the text with every copy.
