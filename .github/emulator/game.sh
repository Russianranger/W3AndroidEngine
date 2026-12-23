#!/bin/bash
# Plays a made-up map with the APK on an emulator, with a virtual gamepad that has the ids of the AYN Thor's. Pictures of
# the screen go to the log as base64, as the log is all that is kept.
PKG=com.etheller.warsmash.android.controller
CLASSES=com.etheller.warsmash.android
OUT=$(mktemp -d)

trap '' PIPE
shot() {
	adb get-state > /dev/null 2>&1 || { echo "THE EMULATOR IS GONE at $1"; exit 0; }
	adb exec-out screencap -p > "$OUT/$1.png"
	python3 -c "import sys; from PIL import Image; i = Image.open(sys.argv[1]).convert('RGB'); i.resize((1200, 1200 * i.height // i.width)).save(sys.argv[2], quality=70)" "$OUT/$1.png" "$OUT/$1.jpg"
	echo "SHOT-BEGIN $1"
	base64 -w 4000 "$OUT/$1.jpg"
	echo "SHOT-END $1"
}
screen() { adb shell dumpsys activity activities | grep -m1 -E 'topResumedActivity|mResumedActivity'; }
pad() { echo "{\"id\":1,\"command\":\"inject\",\"events\":[$1,0,0,0]}" >&3; sleep "${2:-0.25}"; }
press() { pad "1,$1,1" 0.1; pad "1,$1,0" "${2:-0.6}"; }
hat() { pad "3,$1,$2" 0.1; pad "3,$1,0" "${3:-0.6}"; }
lean() { pad "3,$1,$2" "$3"; pad "3,$1,0" "${4:-0.4}"; }
both() { pad "3,2,$1,3,5,$2" "$3"; pad "3,2,0,3,5,0" 0.4; }

python3 -m pip install --quiet --break-system-packages pillow
adb root; sleep 3; adb wait-for-device
adb shell settings put secure immersive_mode_confirmations confirmed
adb install -r "$1"
adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE allow
adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS
adb pull /system/fonts/Roboto-Regular.ttf "$OUT/font.ttf" > /dev/null
python3 .github/emulator/data/data.py "$OUT/data" "$PWD" "$OUT/font.ttf"
adb logcat -c

adb shell am start -W -n $PKG/$CLASSES.DataFolderActivity > /dev/null; sleep 5
adb shell am force-stop $PKG
FOLDER=/data/media/0/Android/data/$PKG/files
adb push "$OUT/data" /data/local/tmp/ > /dev/null
adb shell "cp -r /data/local/tmp/data $FOLDER/ && chown -R \$(stat -c %u:%g $FOLDER) $FOLDER/data && restorecon -RF $FOLDER/data"
adb shell am start -W -n $PKG/$CLASSES.DataFolderActivity > /dev/null; sleep 6; screen
adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
AT=$(adb shell cat /sdcard/ui.xml | python3 -c "
import re, sys
for node in re.findall(r'<node [^>]*>', sys.stdin.read()):
    if 'text=\"Continue\"' in node:
        a = [int(n) for n in re.search(r'bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"', node).groups()]
        print((a[0] + a[2]) // 2, (a[1] + a[3]) // 2); break")
echo "Continue at $AT"; adb shell input tap $AT; sleep 6; screen
adb shell am force-stop $PKG; sleep 1

exec 3> >(adb shell uinput - > "$OUT/uinput.txt" 2>&1)
axis() { echo "{\"code\":$1,\"info\":{\"value\":0,\"minimum\":$2,\"maximum\":$3,\"fuzz\":0,\"flat\":0,\"resolution\":0}}"; }
echo "{\"id\":1,\"command\":\"register\",\"name\":\"Thor stand-in\",\"vid\":8224,\"pid\":273,\"bus\":\"usb\",\"configuration\":[{\"type\":100,\"data\":[1,3]},{\"type\":101,\"data\":[304,305,307,308,310,311,312,313,314,315,317,318]},{\"type\":103,\"data\":[0,1,2,5,9,10,16,17]}],\"abs_info\":[$(axis 0 -32768 32767),$(axis 1 -32768 32767),$(axis 2 -32768 32767),$(axis 5 -32768 32767),$(axis 9 0 1023),$(axis 10 0 1023),$(axis 16 -1 1),$(axis 17 -1 1)]}" >&3
sleep 3

adb shell "am start -W -n $PKG/$CLASSES.DataFolderActivity --es loadfile 'Maps\\Test\\Test.w3x'"
for i in 1 2 3 4 5 6; do sleep 8; screen; adb logcat -d | grep -q "game screen shown\|map start" && break; done
sleep 12; shot 01-start
both 9000 0 0.3; shot 02-pointer
hat 16 -1; hat 16 -1 2; shot 03-hero
pad "1,311,1" 0.6; shot 04-card-marks; pad "1,311,0" 0.4
pad "1,310,1,1,311,1" 0.6; shot 05-item-marks; pad "1,310,0,1,311,0" 0.4
pad "1,310,1" 0.3; pad "3,16,-1" 0.8; pad "3,16,0" 0.4; shot 06-group-marks; pad "1,310,0" 0.4
both -20000 12000 0.35
pad "3,9,1023" 0.2; both 32767 20000 0.45; shot 07-box; pad "3,9,0" 0.6; shot 08-boxed
both -9000 -30000 0.3; press 304 0.4; shot 09-attack-move
pad "1,311,1" 0.3; hat 16 -1; pad "1,311,0" 0.4; shot 10-move-waits; press 305; shot 11-cancelled
press 315 0.05; shot 12-menu; press 315 0.05; press 315 0.05; press 315 0.6; shot 13-menu-twice-more
press 315 0.6; press 314; shot 14-quests; press 305
lean 0 32767 0.8; shot 15-camera-right
adb shell input tap 1200 400; sleep 1; shot 16-finger
press 304; shot 17-pointer-back
screen
cat "$OUT/uinput.txt"
exec 3>&-
echo "LOGCAT"
adb logcat -d -v brief | grep -E "AndroidRuntime|FATAL|Warsmash|$PKG|System.err|System.out" | grep -v "Launcher art\|AccessibilityNodeInfoDumper\|Calling main entry\|Using default boot\|Leaving lock\|Shutting down VM\|RuntimeInit" | cut -c1-300 | tail -150
adb shell pidof $PKG && echo "STILL RUNNING"
