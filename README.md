# Character Possession & Animation Mod (Fabric 1.21.1)

A modular Minecraft Java Edition **1.21.1 (Fabric)** mod that imports your exact Blockbench character models (**Happy**, **Sad**, **Black Face**), lossless 512×512 textures, and all 11 Bedrock animations via **GeckoLib 4**.

## Features

- **3 Exact Custom Character Entities:** `happy_character`, `sad_character`, `black_face_character` (using the exact `.geo.json` files and 512×512 PNGs extracted from your `.bbmodel.txt` files).
- **Commands:**
  - `/spawnmodel happy`
  - `/spawnmodel sad`
  - `/spawnmodel blackface`
  - `/removemodel <all|happy|sad|blackface>` (only way to remove them).
- **Genuine Character Possession (No Riding / No Spectator):**
  - Approach a character and press **Shift + Right Click** to possess it.
  - Your original player body stays frozen/AFK at its exact original location with its inventory and identity intact.
  - Press **Shift + Right Click** again while possessing to return to your original body.
- **Full Independent Controls & F5 Camera:**
  - `W / A / S / D`, `Space` (jump), `Shift` (crouch), `Sprint`, mouse look, left-click attack, hotbar selection.
  - Native **F5** cycling: First Person, Third Person Back, Third Person Front. Restores your previous perspective on exit.
- **Infinite Health & Complete Damage Immunity:**
  - Enforced server-side (`damage()`, `isInvulnerableTo()`, `isInvulnerable()`, `isFireImmune()`, `canBreatheInWater()`, void & `kill()` blocked).
- **Independent 41-Slot Character Inventory:**
  - 9 hotbar + 27 main + 4 armor + 1 offhand slot, saved to entity NBT.
  - Press `E` while possessing to open the character's inventory.
- **Animation System & Keybind GUI (`Z` Key):**
  - **Auto Movement Animations:** `idle`, `walk`, `run`, `jump`, `fall`, `land`, `crouching`, `standing`.
  - **Custom Cinematic Animations (separate configurable keybinds):**
    - `emotional_sitting` (28.0s) — default **`G`**
    - `defeated_sitting` (30.0s) — default **`H`**
    - `sitting` (2.2s) — default **`J`**
  - While any custom animation is playing, **WASD and Jump are locked**, and the top-left HUD displays **`Press ESC to cancel animation`**. Pressing **ESC** cancels the animation and returns to idle/movement.
  - Press **`Z`** to open the Mod Config GUI showing all 3 character cards and animation keybind editor (saved to `config/charpossession.json`).

## Requirements

- Minecraft **1.21.1**
- **Fabric Loader** `>=0.16.0`
- **Fabric API** (`0.104.0+1.21.1`)
- **GeckoLib 4** (`geckolib-fabric-1.21.1:4.6.6`)
- Java **21**

## Building the `.jar`

```bash
gradle build
```
*(Or `./gradlew build` if you add a Gradle wrapper via `gradle wrapper`.)*

The compiled mod JAR will be output to:
`build/libs/character-possession-mod-1.0.0.jar`

Copy that JAR (along with Fabric API and GeckoLib 4) into your `.minecraft/mods/` folder (and server `mods/` folder for multiplayer).

## Testing Note

This sandbox environment does not have `gradle` or internet access to download Minecraft/Fabric/GeckoLib Maven dependencies, so **compilation and in-game testing were not executed here**. Run `gradle build` on a machine with Java 21, Gradle, and internet access to compile and verify in-game.
