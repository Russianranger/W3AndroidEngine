#!/bin/bash
# Starts the APK on an emulator with placeholder data and walks its launcher with a virtual gamepad that has the ids of
# the AYN Thor's. Pictures of the screen go to the log as base64, as the log is all that is kept.
PKG=com.etheller.warsmash.android.controller
CLASSES=com.etheller.warsmash.android
OUT=$(mktemp -d)

shot() {
	adb exec-out screencap -p > "$OUT/$1.png"
	python3 -c "import sys; from PIL import Image; i = Image.open(sys.argv[1]).convert('RGB'); i.resize((1000, 1000 * i.height // i.width)).save(sys.argv[2], quality=60)" "$OUT/$1.png" "$OUT/$1.jpg"
	echo "SHOT-BEGIN $1"
	base64 -w 4000 "$OUT/$1.jpg"
	echo "SHOT-END $1"
}
screen() { adb shell dumpsys activity activities | grep -m1 -E 'topResumedActivity|mResumedActivity'; }
pad() { echo "{\"id\":1,\"command\":\"inject\",\"events\":[$1,0,0,0]}" >&3; sleep "${2:-0.25}"; }
press() { pad "1,$1,1" 0.12; pad "1,$1,0" "${2:-0.8}"; }
hat() { pad "3,$1,$2" 0.12; pad "3,$1,0" "${3:-0.6}"; }
lean() { pad "3,$1,$2" "$3"; pad "3,$1,0" 0.4; }
tap() {
	adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
	adb shell cat /sdcard/ui.xml > "$OUT/ui.xml"
	local at
	at=$(python3 - "$1" "$OUT/ui.xml" <<'PY'
import re, sys
text = open(sys.argv[2], encoding='utf-8').read()
for node in re.findall(r'<node [^>]*>', text):
    if re.search(r'(text|content-desc)="%s"' % re.escape(sys.argv[1]), node):
        a = [int(n) for n in re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', node).groups()]
        print((a[0] + a[2]) // 2, (a[1] + a[3]) // 2)
        break
PY
)
	echo "TAP $1 at $at"
	[ -n "$at" ] || grep -oE '(text|content-desc)="[^"]+"' "$OUT/ui.xml" | sort -u | head -40
	[ -n "$at" ] && adb shell input tap $at
	sleep 2
}

python3 -m pip install --quiet --break-system-packages pillow
adb root; sleep 3; adb wait-for-device
adb shell settings put secure immersive_mode_confirmations confirmed
adb install -r "$1"
adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE allow
adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS
adb logcat -c

DATA=$OUT/data
mkdir -p "$DATA/UI/MiniMap" "$DATA/Units/Human/Footman" "$DATA/Scripts" "$DATA/Maps/Placeholder"
echo 'WESTRING_EMPTY=""' > "$DATA/UI/WorldEditGameStrings.txt"
printf 'ID;PWXL;N;E\r\nB;X1;Y1;D0\r\nC;X1;Y1;K"unitID"\r\nE\r\n' > "$DATA/Units/UnitData.slk"
printf '[Main]\r\nSkins=Human\r\n[Default]\r\n' > "$DATA/UI/war3skins.txt"
printf '[Misc]\r\n' > "$DATA/UI/MiscData.txt"
printf '\r\n' | tee "$DATA/Units/CommandFunc.txt" "$DATA/Units/CommandStrings.txt" "$DATA/Scripts/common.j" "$DATA/Scripts/Blizzard.j" > /dev/null
echo placeholder | tee "$DATA/Units/Human/Footman/Footman.mdx" "$DATA/UI/MiniMap/minimap-gold-entangled.blp" "$DATA/UI/MiniMap/minimap-gold-haunted.blp" "$DATA/Maps/Placeholder/(2)Nothing.w3x" > /dev/null

adb shell am start -W -n $PKG/$CLASSES.DataFolderActivity; sleep 6; screen; shot first-start
adb shell am force-stop $PKG
FOLDER=/data/media/0/Android/data/$PKG/files
adb push "$DATA" /data/local/tmp/ > /dev/null
adb shell "cp -r /data/local/tmp/data $FOLDER/ && chown -R \$(stat -c %u:%g $FOLDER) $FOLDER/data && restorecon -RF $FOLDER/data; ls -laZ $FOLDER $FOLDER/data"
adb shell am start -W -n $PKG/$CLASSES.DataFolderActivity; sleep 8; screen; shot with-data
tap Continue; sleep 8; screen; shot launcher

exec 3> >(adb shell uinput - > "$OUT/uinput.txt" 2>&1)
axis() { echo "{\"code\":$1,\"info\":{\"value\":0,\"minimum\":$2,\"maximum\":$3,\"fuzz\":0,\"flat\":0,\"resolution\":0}}"; }
echo "{\"id\":1,\"command\":\"register\",\"name\":\"Thor stand-in\",\"vid\":8224,\"pid\":273,\"bus\":\"usb\",\"configuration\":[{\"type\":100,\"data\":[1,3]},{\"type\":101,\"data\":[304,305,307,308,310,311,312,313,314,315,317,318]},{\"type\":103,\"data\":[0,1,2,5,9,10,16,17]}],\"abs_info\":[$(axis 0 -32768 32767),$(axis 1 -32768 32767),$(axis 2 -32768 32767),$(axis 5 -32768 32767),$(axis 9 0 1023),$(axis 10 0 1023),$(axis 16 -1 1),$(axis 17 -1 1)]}" >&3
sleep 4
cat "$OUT/uinput.txt"
adb shell dumpsys input | grep -A12 "Thor stand-in" | head -40

INI=/data/media/0/Android/data/$PKG/files/warsmash.ini
stored() { echo "STORED"; adb shell cat $INI | tr -d '\r' | sed -n '/^\[Gamepad\]/,/^\[/p'; }
seen() { adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1; adb shell cat /sdcard/ui.xml | grep -qE "(text|content-desc)=\"$1\""; }
seek() { for _ in $(seq 30); do seen "$1" && return; lean 1 "$2" 0.12; done; echo "NOT SEEN $1"; }
lean 2 32767 0.3
hat 17 1; hat 17 1; hat 17 1; press 304 2; press 305 2
tap Options; tap Controls
hat 16 1; hat 17 1; hat 17 1; hat 17 1
press 304 1.5; hat 17 1; press 304 2; stored
seek "Restore defaults" 32767; shot 1-end-of-the-buttons
tap "Swap A with B and X with Y"; stored
seek "Restore defaults" 32767; tap "Restore defaults"; stored; shot 2-after-restore
seek "Play with a controller" -32768; tap "Play with a controller"; stored; shot 3-off
lean 2 -32768 0.5; hat 17 1; shot 4-pad-does-nothing-of-ours
tap "Play with a controller"; stored; lean 2 -32768 0.5; shot 5-on-again
echo "SHARED"; adb shell "ls -laR /data/media/0/WC3-Android | head -40"
adb shell am force-stop $PKG; sleep 1; adb shell am start -W -n $PKG/$CLASSES.DataFolderActivity; sleep 8; screen; shot 6-second-start
cat "$OUT/uinput.txt"
exec 3>&-
echo "LOGCAT"
adb logcat -d -v brief | grep -E "AndroidRuntime|FATAL|Warsmash|$PKG" | grep -v "Launcher art" | tail -80
adb shell pidof $PKG && echo "STILL RUNNING"
