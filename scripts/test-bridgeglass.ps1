param(
 [string]$JavaHome=$env:JAVA_HOME,
 [string]$RuntimeJavaHome=$JavaHome,
 [string]$Jar='build/libs/BridgeTap-1.11.1-OneClient.jar',
 [Parameter(Mandatory=$true)][string]$Minecraft,
 [string]$Natives='build/menu-gl-natives',
 [switch]$SkipGpu
)
$ErrorActionPreference='Stop'
$root=Split-Path -Parent $PSScriptRoot
$artifact=if([IO.Path]::IsPathRooted($Jar)){$Jar}else{Join-Path $root $Jar}
$deps=(Get-Content (Join-Path $root 'build/classpath.txt') -Raw).Trim()
$forge=(Get-Content (Join-Path $root 'build/forge/launch-classpath.txt') -Raw).Trim()
$gson=Get-ChildItem (Join-Path $root 'build/gradle-bootstrap/libraries/com/google/code/gson') -Recurse -Filter '*.jar' | Select-Object -First 1 -ExpandProperty FullName
$work=Join-Path $root ('build/bridgeglass-qa-'+[guid]::NewGuid().ToString('N'))
$classes=Join-Path $work 'classes'
New-Item -ItemType Directory -Force $classes | Out-Null
$sources=@('tests/TestIslands.java','tests/BridgeGlassRegression.java','tests/ui/UiPreview.java','tests/ui/OverlaySourcePreview.java','tests/ui/BlockPagesPreview.java','tests/ui/WorkspaceLayoutRegression.java','tests/OverlaySelectionRegression.java','tests/ui/ReplayBrowserPreview.java','tests/ui/MenuBarPreview.java','tests/ui/BridgeGlassOpenGLSmoke.java','tests/ui/BridgeGlassVisualPreview.java') | ForEach-Object {Join-Path $root $_}
& "$JavaHome/bin/javac.exe" --release 8 -proc:none -encoding UTF-8 -cp "$artifact;$deps;$forge;$gson" -d $classes $sources
if($LASTEXITCODE){throw 'BridgeGlass test compilation failed'}
$tests=@('BridgeGlassRegression','ReplayBrowserPreview','MenuBarPreview','OverlaySourcePreview','BlockPagesPreview','WorkspaceLayoutRegression','com.bridger.momentum.OverlaySelectionRegression')
if(-not $SkipGpu){$tests+=@('com.bridger.momentum.BridgeGlassOpenGLSmoke','com.bridger.momentum.BridgeGlassVisualPreview')}
$nativePath=if([IO.Path]::IsPathRooted($Natives)){$Natives}else{Join-Path $root $Natives}
if(-not $SkipGpu -and -not(Test-Path -LiteralPath $nativePath)){throw 'Pass -Natives with existing Minecraft LWJGL 2 native libraries, or use -SkipGpu.'}
$minecraftJar=(Resolve-Path -LiteralPath $Minecraft).Path
foreach($test in $tests){
 $dir=Join-Path $work $test
 New-Item -ItemType Directory -Force $dir | Out-Null
 Push-Location $dir
 try{
  & "$RuntimeJavaHome/bin/java.exe" '-Djava.awt.headless=true' "-Dorg.lwjgl.librarypath=$nativePath" "-Djava.library.path=$nativePath" -cp "$classes;$artifact;$deps;$forge;$gson" $test $minecraftJar
  if($LASTEXITCODE){throw "BridgeGlass check failed: $test"}
 }finally{Pop-Location}
}
Write-Output "BridgeGlass checks and native GPU previews: $work"
