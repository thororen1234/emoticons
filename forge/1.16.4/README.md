# Forge 1.16.4 on newer Java 8

These ZIPs assume you already have the [latest Forge for Minecraft 1.16.4](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.16.4.html) (35.1.37). Both include Emoticons and use ModLauncher 8.1.3 for Java 8u492. Remove any older Emoticons jar from `mods`.

## Minecraft Launcher

Close the launcher and extract the client ZIP into `.minecraft`. Create an installation using version `1.16.4-forge-35.1.37-ml813` and Java 8. If you use a separate game directory, move the included mod jar into its `mods` folder.

## Dedicated server

Extract the server ZIP next to `forge-1.16.4-35.1.37.jar`. Start it with `java -jar server-launch.jar nogui` using Java 8.

## Building

Run `./gradlew :forge:1.16.4:build` from the repository root. Both ZIPs are in `forge/1.16.4/build/distributions`.
