#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PACKAGE_NAME="org.open.desktop"
# Legacy application id from before the org.opendesk -> org.open.desktop rename.
LEGACY_PACKAGE_NAME="org.opendesk.mobile"
DEVICE_SERIAL="${ANDROID_SERIAL:-}"

log() {
    printf '[uninstall] %s\n' "$1"
}

usage() {
    cat <<USAGE
Usage: ./scripts/uninstall.sh [options]

Removes OpenDesktop (and the legacy pre-rename package, if present) from an
Android device connected to macOS. This deletes the app along with its data,
settings and launcher registration on the device.

Options:
  --device SERIAL   Uninstall from a specific device (or set ANDROID_SERIAL)
  -h, --help        Show this help

Before running, enable Developer options and USB debugging on the Android
device, connect it by USB, and approve the macOS computer's debugging prompt.
USAGE
}

die() {
    printf 'error: %s\n' "$1" >&2
    exit 1
}

find_adb() {
    if command -v adb >/dev/null 2>&1; then
        command -v adb
        return
    fi

    local candidates=()
    if [[ -n "${ANDROID_HOME:-}" ]]; then
        candidates+=("$ANDROID_HOME/platform-tools/adb")
    fi
    if [[ -n "${ANDROID_SDK_ROOT:-}" ]]; then
        candidates+=("$ANDROID_SDK_ROOT/platform-tools/adb")
    fi
    if [[ -f "$ROOT_DIR/packages/apps/native/mobile/android/local.properties" ]]; then
        local sdk_dir
        sdk_dir="$(sed -n 's/^sdk\.dir=//p' "$ROOT_DIR/packages/apps/native/mobile/android/local.properties" | tail -n 1)"
        sdk_dir="${sdk_dir/#\~/$HOME}"
        candidates+=("$sdk_dir/platform-tools/adb")
    fi
    candidates+=("$HOME/Library/Android/sdk/platform-tools/adb")

    local candidate
    for candidate in "${candidates[@]}"; do
        if [[ -x "$candidate" ]]; then
            printf '%s\n' "$candidate"
            return
        fi
    done

    return 1
}

package_installed() {
    # Exit 0 when the package exists on the device.
    local packages
    packages="$("$ADB" -s "$DEVICE_SERIAL" shell pm list packages "$1" 2>/dev/null)"
    grep -qx "package:$1" <<<"$packages"
}

uninstall_package() {
    local pkg="$1"
    log "checking for installation of $pkg"
    if ! package_installed "$pkg"; then
        log "$pkg is not installed — nothing to remove"
        return 0
    fi
    log "uninstalling $pkg (removes app data and settings)"
    "$ADB" -s "$DEVICE_SERIAL" uninstall "$pkg" >/dev/null
    log "$pkg uninstalled"
}

while [[ $# -gt 0 ]]; do
    case "$1" in
        --device)
            shift
            [[ $# -gt 0 ]] || die "--device requires a serial"
            DEVICE_SERIAL="$1"
            ;;
        --device=*)
            DEVICE_SERIAL="${1#--device=}"
            ;;
        -h|--help)
            usage
            exit 0
            ;;
        *)
            usage >&2
            die "unknown option: $1"
            ;;
    esac
    shift
done

ADB="$(find_adb)" || die "adb was not found. Install Android SDK Platform Tools or add adb to PATH."

log "adb: $ADB"
"$ADB" start-server >/dev/null 2>&1 || true
DEVICES_OUTPUT="$("$ADB" devices)"
AUTHORIZED_COUNT="$(printf '%s\n' "$DEVICES_OUTPUT" | awk 'NR > 1 && $2 == "device" { count++ } END { print count + 0 }')"
UNAUTHORIZED_COUNT="$(printf '%s\n' "$DEVICES_OUTPUT" | awk 'NR > 1 && $2 == "unauthorized" { count++ } END { print count + 0 }')"
OFFLINE_COUNT="$(printf '%s\n' "$DEVICES_OUTPUT" | awk 'NR > 1 && $2 == "offline" { count++ } END { print count + 0 }')"
log "devices: $AUTHORIZED_COUNT authorized, $UNAUTHORIZED_COUNT unauthorized, $OFFLINE_COUNT offline"

if [[ -n "$DEVICE_SERIAL" ]]; then
    DEVICE_STATE="$(printf '%s\n' "$DEVICES_OUTPUT" | awk -v serial="$DEVICE_SERIAL" '$1 == serial { print $2; exit }')"
    [[ -n "$DEVICE_STATE" ]] || die "device $DEVICE_SERIAL was not found. Run '$ADB devices' to list connected devices."
    [[ "$DEVICE_STATE" == "device" ]] || die "device $DEVICE_SERIAL is $DEVICE_STATE. Check the device screen and reconnect it if necessary."
elif [[ "$AUTHORIZED_COUNT" -eq 0 ]]; then
    if [[ "$UNAUTHORIZED_COUNT" -gt 0 ]]; then
        die "an Android device is connected but unauthorized. Unlock it, accept the USB debugging prompt, then rerun this script."
    fi
    if [[ "$OFFLINE_COUNT" -gt 0 ]]; then
        die "an Android device is connected but offline. Reconnect it or revoke and re-enable USB debugging, then rerun this script."
    fi
    die "no authorized Android device found. Connect one with USB debugging enabled and approve the debugging prompt."
elif [[ "$AUTHORIZED_COUNT" -gt 1 ]]; then
    printf '%s\n' "$DEVICES_OUTPUT" >&2
    die "multiple devices are connected. Rerun with --device SERIAL or set ANDROID_SERIAL."
else
    DEVICE_SERIAL="$(printf '%s\n' "$DEVICES_OUTPUT" | awk 'NR > 1 && $2 == "device" { print $1; exit }')"
fi
log "target device: $DEVICE_SERIAL"

uninstall_package "$PACKAGE_NAME"
uninstall_package "$LEGACY_PACKAGE_NAME"

log "done."
