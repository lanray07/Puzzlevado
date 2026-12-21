param([string]$Serial="emulator-5580",[string]$Locales="en-GB",[switch]$SkipInstall)
$ErrorActionPreference='Stop'
if($Serial -notmatch '^emulator-[0-9]+$'){throw 'Use an isolated emulator'}
$adb="$env:LOCALAPPDATA/Android/sdk/platform-tools/adb.exe"
function Invoke-TabletAdb {
 & $adb -s $Serial @args
 if($LASTEXITCODE -ne 0){throw 'ADB command failed'}
}
if((Invoke-TabletAdb emu avd name)[0] -ne 'Puzzlevado'){throw 'Expected disposable Puzzlevado AVD'}
if(!$SkipInstall){
 Invoke-TabletAdb install -r app/build/outputs/apk/debug/app-debug.apk
 Invoke-TabletAdb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
}
Invoke-TabletAdb shell settings put system accelerometer_rotation 0
Invoke-TabletAdb shell settings put system user_rotation 1
Invoke-TabletAdb shell input keyevent 82
Invoke-TabletAdb shell wm size 800x1280
Invoke-TabletAdb shell wm density 160
Invoke-TabletAdb shell am instrument -w -e locales $Locales com.puzzlevado.game.test/androidx.test.runner.AndroidJUnitRunner |Tee-Object -FilePath "deliverables/android/build-logs/tablet-$($Locales.Split(',')[0]).log"
python tools/pull.py $Serial
