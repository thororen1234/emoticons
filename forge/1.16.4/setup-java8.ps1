param(
    [Parameter(Mandatory)] [string] $Directory,
    [switch] $Server
)

$ErrorActionPreference = 'Stop'
$root = (Resolve-Path -LiteralPath $Directory).Path
$forge = '1.16.4-forge-35.1.37'
$path = 'cpw/mods/modlauncher/8.1.3/modlauncher-8.1.3.jar'
$url = "https://maven.minecraftforge.net/$path"

if ($Server) {
    $jar = Join-Path $root 'forge-1.16.4-35.1.37.jar'
    if (!(Test-Path -LiteralPath $jar -PathType Leaf)) { throw "Missing $jar" }
    $launcher = Join-Path $root "libraries/$path"
    $hash = '4E0D846F75FFD0DD5042C9B1AA86B8FCC758ACD27A004C259D26AEBC100FFDF2'
    if (!(Test-Path -LiteralPath $launcher)) {
        $temp = [IO.Path]::GetTempFileName()
        try {
            Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $temp
            if ((Get-FileHash $temp).Hash -ne $hash) { throw 'ModLauncher download checksum mismatch' }
            New-Item -ItemType Directory -Force (Split-Path $launcher) | Out-Null
            [IO.File]::Copy($temp, $launcher)
        } finally {
            Remove-Item -LiteralPath $temp
        }
    }
    if ((Get-FileHash $launcher).Hash -ne $hash) { throw "Unexpected file at $launcher" }
    Write-Output 'Run this from the server directory with Java 8'
    Write-Output "java -cp `"libraries/$path;forge-1.16.4-35.1.37.jar`" net.minecraftforge.server.ServerMain nogui"
    return
}

$profile = Get-Content -LiteralPath "$root/versions/$forge/$forge.json" -Raw | ConvertFrom-Json
$library = @($profile.libraries | Where-Object { $_.name -eq 'cpw.mods:modlauncher:8.0.9' })
if ($profile.id -ne $forge -or $library.Count -ne 1) { throw "Expected an unmodified $forge profile" }
$profile.id = "$forge-ml813"
$library[0].name = 'cpw.mods:modlauncher:8.1.3'
$library[0].downloads.artifact = @{
    path = $path
    url = $url
    sha1 = '6d0bfd78e025a87d43985e30907aa9ecbc51b2d6'
    size = 126747
}
$folder = Join-Path $root "versions/$($profile.id)"
New-Item -ItemType Directory -Path $folder | Out-Null
[IO.File]::WriteAllText("$folder/$($profile.id).json", ($profile | ConvertTo-Json -Depth 30))
Write-Output "Select $($profile.id) in the Minecraft Launcher and use Java 8."
