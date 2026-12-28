#!/usr/bin/env bash
# Dùng: ./tvopt.sh <IP:PORT> scan|apply|restore
set -u
DEV="${1:?Thiếu IP:PORT}"; MODE="${2:-scan}"
DIR="$(cd "$(dirname "$0")" && pwd)"
STATE="$DIR/changed-${DEV//[:.]/_}.txt"
PROTECTED='^(android|com\.android\.(systemui|tv\.settings|settings)|com\.google\.android\.(gms|gsf|tvlauncher|apps\.tv\.launcherx|marvin\.talkback)|com\.xuanphong2026\.tvailauncher)$'
sh_() { adb -s "$DEV" shell "$@" </dev/null | tr -d '\r'; }
has() { sh_ pm list packages "$2" | grep -qx "package:$1"; }

adb connect "$DEV" >/dev/null
adb -s "$DEV" get-state >/dev/null 2>&1 || { echo "Không kết nối được $DEV"; exit 1; }
echo "$(sh_ getprop ro.product.brand) $(sh_ getprop ro.product.model), Android $(sh_ getprop ro.build.version.release)"

if [ "$MODE" = restore ]; then
  [ -f "$STATE" ] || { echo "Chưa có gì để khôi phục"; exit 0; }
  failed=0
  while read -r how pkg; do
    if [ "$how" = disabled ]; then sh_ pm enable "$pkg"; else sh_ pm unsuspend --user 0 "$pkg"; fi || failed=1
    echo "Khôi phục $pkg"
  done < "$STATE"
  [ "$failed" = 0 ] && mv "$STATE" "$STATE.done"
  exit "$failed"
fi

while read -r pkg; do
  case "$pkg" in ''|'#'*) continue;; esac
  [[ "$pkg" =~ ^[A-Za-z0-9_.]+$ ]] || continue
  [[ "$pkg" =~ $PROTECTED ]] && { echo "BỎ QUA (được bảo vệ): $pkg"; continue; }
  has "$pkg" -e || continue
  if [ "$MODE" != apply ]; then echo "Sẽ tắt: $pkg"; continue; fi
  sh_ pm disable-user --user 0 "$pkg" >/dev/null 2>&1
  if has "$pkg" -d; then echo "disabled $pkg" >> "$STATE"; echo "Đã tắt $pkg"
  elif sh_ pm suspend --user 0 "$pkg" 2>/dev/null | grep -q 'suspended state: true'; then
    echo "suspended $pkg" >> "$STATE"; echo "Đã treo $pkg"
  else echo "TV từ chối: $pkg"; fi
done < <(tr -d '\r' < "$DIR/bloat_list.txt")
