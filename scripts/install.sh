#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ANDROID_DIR="$ROOT_DIR/packages/apps/native/mobile/android"
APK_PATH="$ANDROID_DIR/app/build/outputs/apk/debug/app-debug.apk"
PACKAGE_NAME="org.open.desktop"
# Legacy application id from before the org.opendesk -> org.open.desktop rename.
LEGACY_PACKAGE_NAME="org.opendesk.mobile"
BUILD_APK=1
LAUNCH_APP=0
DEVICE_SERIAL="${ANDROID_SERIAL:-}"

log() {
    printf '[install] %s\n' "$1"
}

usage() {
    cat <<USAGE
Usage: ./scripts/install.sh [options]

Builds the debug APK and installs it on an Android device connected to macOS.
Any existing OpenDesktop installation is uninstalled first, so every install
starts from a clean state (app data, settings and launcher registration are
reset).

Options:
  --device SERIAL   Install to a specific device (or set ANDROID_SERIAL)
  --no-build        Use the existing debug APK without rebuilding
  --launch          Launch OpenDesktop after installation
  --keep-data       Skip the uninstall step (equivalent to adb install -r)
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
    if [[ -f "$ANDROID_DIR/local.properties" ]]; then
        local sdk_dir
        sdk_dir="$(sed -n 's/^sdk\.dir=//p' "$ANDROID_DIR/local.properties" | tail -n 1)"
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
    log "checking for existing installation of $pkg"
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
        --no-build)
            BUILD_APK=0
            ;;
        --launch)
            LAUNCH_APP=1
            ;;
        --keep-data)
            UNINSTALL_FIRST=0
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

UNINSTALL_FIRST="${UNINSTALL_FIRST:-1}"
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

if [[ $BUILD_APK -eq 1 ]]; then
    log "building debug APK"
    (cd "$ANDROID_DIR" && ./gradlew :app:assembleDebug)
    log "build finished"
fi

[[ -f "$APK_PATH" ]] || die "APK not found at $APK_PATH. Run without --no-build."
APK_SIZE="$(du -h "$APK_PATH" | cut -f1 | tr -d ' ')"
log "APK: $APK_PATH ($APK_SIZE)"

if [[ $UNINSTALL_FIRST -eq 1 ]]; then
    uninstall_package "$LEGACY_PACKAGE_NAME"
    uninstall_package "$PACKAGE_NAME"
else
    log "keeping existing app data (--keep-data)"
fi

log "installing APK on $DEVICE_SERIAL"
if [[ $UNINSTALL_FIRST -eq 1 ]]; then
    INSTALL_FLAGS=""
else
    INSTALL_FLAGS="-r"
fi
"$ADB" -s "$DEVICE_SERIAL" install $INSTALL_FLAGS "$APK_PATH"
log "APK installed"

if [[ $LAUNCH_APP -eq 1 ]]; then
    log "launching OpenDesktop"
    "$ADB" -s "$DEVICE_SERIAL" shell am start -n "$PACKAGE_NAME/.MainActivity" >/dev/null
    log "launch intent sent"
fi

log "done. Press Home on the device and select OpenDesktop if Android asks which home app to use."
