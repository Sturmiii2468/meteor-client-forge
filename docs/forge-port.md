# Forge 1.20.1 development port

Baseline: upstream Meteor Client 0.5.4, commit `6d76982a87ed175642d4f2ba2703179ab816cde3` (the supplied source archive).

This branch is experimental. It is separate from the NeoForge 1.21.1 port. Do not install its build on NeoForge or on a dedicated server.

## First build

- Minecraft 1.20.1, Forge 47.4.0, JDK 17.
- Architectury Loom 1.6.422, Gradle 8.7, Yarn mappings.
- Download [Baritone 1.10.1](https://github.com/cabaletta/baritone/releases/tag/v1.10.1), specifically `baritone-unoptimized-forge-1.10.1.jar`. Put it in this checkout's `libs/` folder. This is intentionally a separate dependency; the original Meteor 0.5.4 code uses Baritone directly.
- Run `gradlew.bat clean build` on Windows, or `./gradlew clean build` on Linux.
- For development, run `gradlew.bat runClient`. For a packaged test, install the resulting remapped Meteor jar and the same Forge Baritone jar in a fresh Forge client profile.

Do not copy the existing 1.21.1 Meteor configuration into the initial test profile. Check the build output first, then the main menu, a disposable single-player world, the Meteor GUI and basic modules.

## Porting stages

1. Native Forge metadata, build and loader setup (initial implementation; not yet built).
2. Compile/API and mixin corrections for Forge 1.20.1.
3. Client startup, GUI and event verification.
4. Forge model/mesh rendering compatibility.
5. Version-specific Embeddium/Oculus adapters and tests.
6. Transfer applicable NeoForge settings and module safety fixes and regression-test.

Fabric-specific ASM and renderer integrations are excluded from this initial build. Xray and WallHack are disabled when Embeddium/Rubidium/Oculus is detected until their compatibility is implemented. Java service-provider addon discovery is experimental, not full Fabric addon compatibility.
