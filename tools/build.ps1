param([switch]$DebugBuild)
$ErrorActionPreference = 'Stop'

$ProjectRoot = Split-Path -Parent $PSScriptRoot
$Jdk = 'D:\AndroidDev\jdk\jdk-17.0.21.1+2'
$Sdk = 'D:\AndroidDev\sdk'
$BuildTools = Join-Path $Sdk 'build-tools\34.0.0'
$AndroidJar = Join-Path $Sdk 'platforms\android-34\android.jar'
$Javac = Join-Path $Jdk 'bin\javac.exe'
$Jar = Join-Path $Jdk 'bin\jar.exe'
$Keytool = Join-Path $Jdk 'bin\keytool.exe'
$aapt2 = Join-Path $BuildTools 'aapt2.exe'
$d8 = Join-Path $BuildTools 'd8.bat'
$zipalign = Join-Path $BuildTools 'zipalign.exe'
$apksigner = Join-Path $BuildTools 'apksigner.bat'

$env:JAVA_HOME = $Jdk
$env:Path = (Join-Path $Jdk 'bin') + ';' + $env:Path

$App = Join-Path $ProjectRoot 'app\src\main'
$Manifest = Join-Path $App 'AndroidManifest.xml'
$Res = Join-Path $App 'res'
$Assets = Join-Path $App 'assets'
$JavaDir = Join-Path $App 'java\com\mitelove\valefor\butler'
$Build = Join-Path $ProjectRoot 'build'
$Gen = Join-Path $Build 'gen'
$Classes = Join-Path $Build 'classes'
$DexDir = Join-Path $Build 'dex'
$Keystore = Join-Path $PSScriptRoot 'valefor-butler.keystore'
$BaseApk = Join-Path $Build 'base.apk'
$AlignedApk = Join-Path $Build 'aligned.apk'
if ($DebugBuild) {
    $VersionName = '0.11.2-debug'
    $VersionCode = '56'
} else {
    $VersionName = '0.11.2'
    $VersionCode = '56'
}
$OutApk = Join-Path $ProjectRoot ("ValeforButler-{0}.apk" -f $VersionName)

function Run-Step {
    param([string]$Name, [scriptblock]$Cmd)
    Write-Output "==> $Name"
    $oldPref = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    & $Cmd 2>&1 | ForEach-Object { Write-Output $_ }
    $code = $LASTEXITCODE
    $ErrorActionPreference = $oldPref
    if ($code -ne 0) { throw "Step failed: $Name (exit $code)" }
}

if (-not $DebugBuild) {
    $ManifestText = Get-Content -LiteralPath $Manifest -Raw
    if ($ManifestText -notmatch ('android:versionName="' + [regex]::Escape($VersionName) + '"')) {
        throw "AndroidManifest.xml 的 versionName 未同步为 $VersionName"
    }
    if ($ManifestText -notmatch ('android:versionCode="' + [regex]::Escape($VersionCode) + '"')) {
        throw "AndroidManifest.xml 的 versionCode 未同步为 $VersionCode"
    }
}

if (Test-Path $Build) {
    Get-ChildItem $Build -Force | Remove-Item -Recurse -Force
}
New-Item -ItemType Directory -Force -Path $Build, $Gen, $Classes, $DexDir | Out-Null

Run-Step 'aapt2 compile resources' {
    & $aapt2 compile --dir $Res -o (Join-Path $Build 'res.zip')
}

Run-Step 'aapt2 link' {
    $LinkArgs = @('link', '-o', $BaseApk, '-I', $AndroidJar, '--manifest', $Manifest,
        '-R', (Join-Path $Build 'res.zip'), '-A', $Assets, '--java', $Gen,
        '--min-sdk-version', '24', '--target-sdk-version', '34',
        '--version-code', $VersionCode, '--version-name', $VersionName, '--auto-add-overlay')
    if ($DebugBuild) { $LinkArgs += @('--debug-mode', '--replace-version') }
    & $aapt2 @LinkArgs
}

$RJava = Join-Path $Gen 'com\mitelove\valefor\butler\R.java'
Run-Step 'javac' {
    $JavaSrcs = Get-ChildItem -LiteralPath $JavaDir -Filter '*.java' | ForEach-Object { $_.FullName }
    & $Javac -nowarn -encoding UTF-8 -source 8 -target 8 -bootclasspath $AndroidJar -classpath $AndroidJar -d $Classes $RJava $JavaSrcs
}

$ClassesJar = Join-Path $Build 'classes.jar'
Run-Step 'package classes.jar' {
    & $Jar cf $ClassesJar -C $Classes .
}

Run-Step 'd8 dex' {
    & $d8 --lib $AndroidJar --min-api 24 --output $DexDir $ClassesJar
}

Run-Step 'add classes.dex' {
    & $Jar uf $BaseApk -C $DexDir classes.dex
}

if (-not (Test-Path $Keystore)) {
    Run-Step 'generate keystore' {
        & $Keytool -genkeypair -keystore $Keystore -alias valefor -keyalg RSA -keysize 2048 -validity 10000 -storepass android -keypass android -dname 'CN=Valefor Butler,OU=Dev,O=Mite,L=Bozhou,ST=Anhui,C=CN'
    }
}

Run-Step 'zipalign' {
    & $zipalign -f -p 4 $BaseApk $AlignedApk
}

Run-Step 'apksigner sign' {
    & $apksigner sign --ks $Keystore --ks-pass pass:android --key-pass pass:android --out $OutApk $AlignedApk
}

Run-Step 'apksigner verify' {
    & $apksigner verify --verbose --print-certs $OutApk
}

$fi = Get-Item $OutApk
Write-Output ("OK -> {0} ({1} bytes)" -f $fi.FullName, $fi.Length)




