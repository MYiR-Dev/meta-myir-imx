#!/bin/bash
# MYD-JX8MP, CSI0, myd-jx8mp-csi0-ov13855-isp.dtb
# Run ./camera_ov13855.sh, then OV13855view or OV13855photo.

_ov13855_start_isp() {
    local dir=/etc/myir_test/ov13855
    local driver="$dir/ov13855.ko"
    if [[ ! -r /sys/bus/i2c/devices/1-0036/name ]] ||
       [[ $(< /sys/bus/i2c/devices/1-0036/name) != ov13855 ]]; then
        echo 'Check CSI0 and myd-jx8mp-csi0-ov13855-isp.dtb.' >&2
        return 1
    fi
    # Leave a running ISP alone, including one started outside this script.
    if pidof isp_media_server >/dev/null; then
        return 0
    fi
    if [[ $EUID != 0 || ! -r $driver || ! -r $dir/Sensor0_Entry.cfg ]]; then
        echo "Initialization needs root and the OV13855 test files in $dir." >&2
        return 1
    fi
    if [[ $(modinfo -F vermagic "$driver") != "$(uname -r) "* ]]; then
        echo "Driver does not match the running kernel. Check $driver." >&2
        return 1
    fi
    if [[ ! -d /sys/module/ov13855 ]]; then
        insmod "$driver" || return 1
    fi
    modprobe vvcam-video || return 1
    systemd-run --unit=ov13855-preview --collect --working-directory="$dir" \
        --setenv=LD_LIBRARY_PATH=/usr/lib:/opt/imx8-isp/bin \
        /opt/imx8-isp/bin/isp_media_server CAMERA0 || return 1
    sleep 2
    systemctl is-active --quiet ov13855-preview || {
        echo 'Check journalctl -u ov13855-preview -n 30' >&2
        return 1
    }
}

_ov13855_init() {
    if [[ $# -gt 1 || ( $# == 1 && $1 != 0 && $1 != --init ) ]]; then
        echo 'Usage: camera_ov13855.sh [0|--init] (CSI0 only)' >&2
        return 2
    fi
    local node sensor='' video=''
    if [[ ${1-} == --init ]]; then
        _ov13855_start_isp || return 1
    fi
    for node in /sys/class/video4linux/v4l-subdev* /sys/class/video4linux/video*; do
        [[ -r $node/name ]] || continue
        case "$(< "$node/name")" in
            'ov13855 1-0036') sensor="ov13855 1-0036" ;;
            viv_v4l20) video="/dev/${node##*/}" ;;
        esac
    done
    if [[ -z $sensor || ! -c $video ]] || ! pidof isp_media_server >/dev/null; then
        return 1
    fi
    OV13855_VIDEO=$video
    printf '%s | CSI0 | %s | ISP NV12 60 fps\n' "$sensor" "$video"
    echo 'OV13855view 640x480 (Ctrl+C to stop) | OV13855photo 640x480 (JPEG) | exit'
    echo 'Sizes: 640x480 1280x720 1920x1080'
}

_ov13855_size() {
    local IFS=x
    local size="$*"
    size=${size,,}
    case "$size" in
        640x480|1280x720|1920x1080) echo "${size/x/ }" ;;
        *) echo "Usage: ${FUNCNAME[1]} 640x480 | 1280x720 | 1920x1080" >&2; return 2 ;;
    esac
}

OV13855view() {
    local w h io=mmap
    read -r w h < <(_ov13855_size "$@") || return 2
    if [[ $w == 1920 ]]; then io=dmabuf; fi
    XDG_RUNTIME_DIR=${XDG_RUNTIME_DIR:-/run/user/0} WAYLAND_DISPLAY=${WAYLAND_DISPLAY:-wayland-0} \
    gst-launch-1.0 -q -e v4l2src device="$OV13855_VIDEO" io-mode="$io" ! \
        "video/x-raw,format=NV12,width=$w,height=$h,framerate=60/1" ! \
        fpsdisplaysink text-overlay=true fps-update-interval=500 sync=false \
        video-sink="imxvideoconvert_g2d composition-meta-enable=true ! waylandsink window-width=$w window-height=$h"
}

OV13855photo() (
    set -o pipefail
    local w h out
    read -r w h < <(_ov13855_size "$@") || return 2
    out=$(mktemp "./photo_ov13855_${w}x${h}_$(date +%Y%m%d_%H%M%S)_XXXXXX.jpg") || return 1
    trap 'rm -f -- "$out"' EXIT
    timeout 12 v4l2-ctl -d "$OV13855_VIDEO" \
        --set-fmt-video="width=$w,height=$h,pixelformat=NV12" \
        --stream-mmap=5 --stream-skip=60 --stream-count=1 --stream-to=- |
        gst-launch-1.0 -q fdsrc ! rawvideoparse format=nv12 width="$w" height="$h" ! \
        jpegenc quality=95 ! filesink location="$out" || return 1
    [[ -s $out ]] || { echo 'Empty JPEG' >&2; return 1; }
    trap - EXIT
    echo "Saved $PWD/${out#./}"
)

if [[ ${BASH_SOURCE[0]} != "$0" ]]; then
    _ov13855_init "$@"
    return $?
fi
_ov13855_init "$@" || exit $?
export OV13855_VIDEO
export -f _ov13855_size OV13855view OV13855photo
export PS1='\u@\h:\w\$ '
exec /bin/bash --noprofile --norc
