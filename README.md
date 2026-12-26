# Hugo Sale Macro

Client-side Fabric mod for Minecraft Java 1.21.11.

## Features
- Open the configuration screen with **Right Shift** (default).
- Configure the auction-house sell price (default: 80000).
- Configure a minimum and maximum delay (default: 100–200 ms); a fresh delay is chosen for each repeat.
- Repeating sales are disabled by default and require explicit activation.
- Dedicated stop key; stopping is checked independently of the delay.
- Settings are stored in `.minecraft/config/hugo-sell.json`.

## Safety and server rules
The mod is intended to interact through the visible in-game chat UI only. It does not send custom packets or attempt to bypass server limits or anti-cheat. Use only where macros are permitted by the server.

## Build
Requires JDK 21 and Gradle. Run:

```sh
gradle build
```

The remapped mod JAR is written to `build/libs/`.

## Install
Put the generated JAR in `.minecraft/mods/` alongside Fabric Loader and the matching Fabric API.

> Build and in-game testing must be performed before treating a release as verified.
