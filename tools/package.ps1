param([string]$ApkRoot="app/build/outputs/apk")
$ErrorActionPreference="Stop"
$sdk=if($env:ANDROID_HOME){$env:ANDROID_HOME}else{"$env:LOCALAPPDATA/Android/sdk"}
$bt="$sdk/build-tools/35.0.0"
foreach($variant in 'debug','release'){
 $dir="deliverables/android/$variant"
 New-Item -Type Directory -Force $dir |Out-Null
 $apk=if($variant -eq 'debug'){'app-debug.apk'}else{'app-release-unsigned.apk'}
 $inputPath="$ApkRoot/$variant/$apk"
 & "$bt/aapt.exe" dump badging $inputPath |Out-File "$dir/badging.txt" -Encoding utf8
 if($LASTEXITCODE -ne 0){throw "Cannot read $variant manifest"}
 & "$bt/zipalign.exe" -c 4 $inputPath
 if($LASTEXITCODE -ne 0){throw "APK alignment failed"}
 if($variant -eq 'debug'){
   & "$bt/apksigner.bat" verify --verbose $inputPath |Out-File "$dir/signature.txt" -Encoding utf8
   if($LASTEXITCODE -ne 0){throw "Debug signature verification failed"}
 }
 Copy-Item $inputPath $dir
 Get-FileHash "$dir/$apk" -Algorithm SHA256 |Format-List
}
python tools/verify.py
if($LASTEXITCODE -ne 0){throw "Asset verification failed"}
