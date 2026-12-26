# Hugo Sale Macro (Fabric 1.21.11)

Client-side helper for the normal /ah sell <price> command.

- Menu: Right Shift
- Start: F7
- Immediate stop: F8
- Price default: 80000
- Random delay default: 1000-2000 ms
- Repeat disabled by default; enable it explicitly in the menu
- Config: .minecraft/config/hugo-sale.json
- Uses Minecraft's normal chat screen submission method; no custom packets or anti-cheat bypasses.

## Build
Requires JDK 21 and Gradle. Run: gradle build
The JAR is created in build/libs/.

## Install
Put the JAR into the mods folder of a Fabric 1.21.11 installation with Fabric API installed.
Only use automation where the server rules permit it.
