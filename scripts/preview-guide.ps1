param(
 [string]$JavaHome=$env:JAVA_HOME,
 [string]$RuntimeJavaHome=$JavaHome,
 [string]$Jar='build/libs/BridgeTap-1.11.1-OneClient.jar',
 [Parameter(Mandatory=$true)][string]$Minecraft
)
$ErrorActionPreference='Stop'
$gson = Get-ChildItem (Join-Path (Split-Path -Parent $PSScriptRoot) 'build/gradle-bootstrap/libraries/com/google/code/gson') -Recurse -Filter '*.jar' | Select-Object -First 1 -ExpandProperty FullName

$root=Split-Path -Parent $PSScriptRoot
$artifact=(Resolve-Path (Join-Path $root $Jar)).Path
$deps=(Get-Content (Join-Path $root 'build/classpath.txt') -Raw).Trim()
$forge=(Get-Content (Join-Path $root 'build/forge/launch-classpath.txt') -Raw).Trim()
$work=Join-Path $root ('build/guide-preview-'+[guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Force $work | Out-Null
& "$JavaHome/bin/javac.exe" --release 8 -proc:none -encoding UTF-8 -cp "$artifact;$deps;$forge;$gson" -d $work (Join-Path $root 'tests/TestIslands.java') (Join-Path $root 'tests/ui/UiPreview.java') (Join-Path $root 'tests/ui/BridgeGuidePreview.java')
if($LASTEXITCODE){throw 'Guide preview compilation failed'}
$minecraftJar=(Resolve-Path $Minecraft).Path
Push-Location $work
try{
 & "$RuntimeJavaHome/bin/java.exe" '-Djava.awt.headless=true' -cp "$work;$artifact;$deps;$forge;$gson" BridgeGuidePreview $minecraftJar
 if($LASTEXITCODE){throw 'Guide preview checks failed'}
}finally{Pop-Location}
Write-Output "Guide previews: $work"
