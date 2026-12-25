$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

$sdk = "$env:LOCALAPPDATA\Android\Sdk"
$androidJar = "$sdk\platforms\android-35\android.jar"
$bt = "$sdk\build-tools\35.0.0"
$jdk = "C:\Program Files\Java\jdk-23\bin"

$aapt2     = "$bt\aapt2.exe"
$d8        = "$bt\d8.bat"
$zipalign  = "$bt\zipalign.exe"
$apksigner = "$bt\apksigner.bat"
$javac     = "$jdk\javac.exe"
$keytool   = "$jdk\keytool.exe"

$build = "$root\build"
if (Test-Path $build) { Remove-Item -Recurse -Force $build }
New-Item -ItemType Directory -Force -Path "$build\compiled", "$build\gen", "$build\classes", "$build\dex", "$build\apk_stage\assets\www" | Out-Null

Write-Host "[1/6] Compiling resources with aapt2..."
& $aapt2 compile --dir "$root\android\res" -o "$build\compiled\res.zip"
if ($LASTEXITCODE -ne 0) { throw "aapt2 compile failed" }

Write-Host "[2/6] Linking APK skeleton with aapt2..."
& $aapt2 link `
  -I $androidJar `
  --manifest "$root\android\AndroidManifest.xml" `
  --java "$build\gen" `
  -o "$build\unsigned_no_dex.apk" `
  "$build\compiled\res.zip"
if ($LASTEXITCODE -ne 0) { throw "aapt2 link failed" }

Write-Host "[3/6] Compiling Java sources..."
$javaFiles = @(
  (Get-ChildItem -Recurse -Filter "*.java" "$root\android\src").FullName
  (Get-ChildItem -Recurse -Filter "*.java" "$build\gen").FullName
)
& $javac --release 11 -classpath $androidJar -d "$build\classes" $javaFiles
if ($LASTEXITCODE -ne 0) { throw "javac failed" }

Write-Host "[4/6] Converting bytecode to DEX with d8..."
$classFiles = (Get-ChildItem -Recurse -Filter "*.class" "$build\classes").FullName
$env:JAVA_HOME = "C:\Program Files\Java\jdk-23"
$env:PATH = "$jdk;$env:PATH"
& $d8 --lib $androidJar --min-api 26 --output "$build\dex" $classFiles
if ($LASTEXITCODE -ne 0) { throw "d8 failed" }

Write-Host "[5/6] Packaging classes.dex + www/ game assets into APK..."
Copy-Item "$build\unsigned_no_dex.apk" "$build\work.apk" -Force
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::Open("$build\work.apk", [System.IO.Compression.ZipArchiveMode]::Update)

# Add classes.dex
[System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, "$build\dex\classes.dex", "classes.dex", [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null

# Add all www/ assets (use forward slashes for Android AssetManager!)
$wwwRoot = (Resolve-Path "$root\www").Path
$files = Get-ChildItem -Path $wwwRoot -Recurse -File
foreach ($f in $files) {
  $rel = $f.FullName.Substring($wwwRoot.Length + 1).Replace('\', '/')
  if ($rel -match '\.(bat|sh)$' -or $rel -eq '.gitignore' -or $rel -eq '.nojekyll' -or $rel -eq 'vercel.json') { continue }
  $entryName = "assets/www/$rel"
  $level = if ($rel -match '\.(glb|jpg|jpeg|png|webp)$') { [System.IO.Compression.CompressionLevel]::NoCompression } else { [System.IO.Compression.CompressionLevel]::Optimal }
  [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $f.FullName, $entryName, $level) | Out-Null
}
$zip.Dispose()

Write-Host "[6/6] Aligning & signing pokekiller.apk..."
& $zipalign -f -p 4 "$build\work.apk" "$build\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw "zipalign failed" }

$keystore = "$root\pokekiller_debug.keystore"
if (-not (Test-Path $keystore)) {
  & $keytool -genkeypair -v `
    -keystore $keystore `
    -alias pokekiller `
    -keyalg RSA -keysize 2048 -validity 10000 `
    -storepass pokekiller -keypass pokekiller `
    -dname "CN=POKEKILLER,O=POKEKILLER,C=US" | Out-Null
}

$outApk = "$root\pokekiller.apk"
& $apksigner sign `
  --ks $keystore `
  --ks-key-alias pokekiller `
  --ks-pass pass:pokekiller `
  --key-pass pass:pokekiller `
  --out $outApk `
  "$build\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw "apksigner failed" }

Write-Host ""
Write-Host "VERIFYING APK SIGNATURE..."
& $apksigner verify --print-certs $outApk
$mb = [math]::Round((Get-Item $outApk).Length / 1MB, 2)
Write-Host ""
Write-Host "SUCCESS! Built $outApk ($mb MB)"
