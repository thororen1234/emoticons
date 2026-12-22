# Forge 1.16.4 on newer Java 8

Forge 35.1.37 ships with ModLauncher 8.0.9. Use ModLauncher 8.1.3 on both the client and server for Java 8u492. The launcher starts before Emoticons loads, so replacing the mod jar alone cannot fix startup.

Run these PowerShell commands from this folder after installing Forge 35.1.37.

## Minecraft Launcher

Close the launcher and run the following command with your Minecraft directory.

```powershell
.\setup-java8.ps1 -Directory "$env:APPDATA\.minecraft"
```

Create an installation using version `1.16.4-forge-35.1.37-ml813` and select Java 8. The script creates a separate version profile and leaves the original intact.

## Dedicated server

Replace the example path with your server directory.

```powershell
.\setup-java8.ps1 -Directory 'C:\MinecraftServer' -Server
```

The script downloads and verifies ModLauncher 8.1.3. Run the printed command from the server directory with Java 8. Keep your usual JVM options before `-cp`.
