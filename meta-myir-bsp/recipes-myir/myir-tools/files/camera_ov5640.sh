#!/bin/bash
# MYD-JX8MP OV5640. Run ./camera_ov5640.sh 0 or ./camera_ov5640.sh 1.

_cam_init() {
    if [[ $# != 1 || ! $1 =~ ^[01]$ ]]; then
        echo 'Usage: ./camera_ov5640.sh 0|1' >&2
        return 2
    fi
    local graph
    graph=$(media-ctl -d /dev/media0 -p) || return 1
    CAM_SENSOR=$(awk '/^- entity [0-9]+: ov5640 / {print $4, $5; exit}' <<< "$graph")
    CAM_CSI=$1
    CAM_RX=csis-32e40000.csi
    if [[ $CAM_CSI == 1 ]]; then CAM_RX=csis-32e50000.csi; fi
    if [[ -z $CAM_SENSOR || $graph != *" $CAM_RX ("* ||
          $graph != *"$CAM_CSI/0 -> 3/0 [ACTIVE]"* ]]; then
        echo "OV5640 not active on CSI$CAM_CSI. Check the cable and myd-jx8mp-csi$CAM_CSI-ov5640.dtb." >&2
        return 1
    fi
    CAM_VIDEO=$(media-ctl -d /dev/media0 -e mxc_isi.0.capture) || return 1
    [[ -c $CAM_VIDEO ]] || return 1
    printf '%s | CSI%s | %s\n' "$CAM_SENSOR" "$CAM_CSI" "$CAM_VIDEO"
    echo 'OV5640view 640x480 (Ctrl+C to stop) | OV5640photo 640x480 (JPEG) | exit'
    echo 'Sizes: 640x480 1280x720 1920x1080'
}

_ov5640_size() {
    local IFS=x
    local size="$*"
    size=${size,,}
    case "$size" in
        640x480|1280x720|1920x1080) echo "${size/x/ }" ;;
        *) echo "Usage: ${FUNCNAME[1]} 640x480 | 1280x720 | 1920x1080" >&2; return 2 ;;
    esac
}

_ov5640_set() {
    local fmt="[fmt:UYVY8_1X16/${1}x$2 field:none]" pads
    # Both ISI branches share the active crossbar input, even when only video0 is used.
    pads="\"$CAM_SENSOR\":0 $fmt,\"$CAM_RX\":0 $fmt,\"crossbar\":$CAM_CSI $fmt"
    pads+=",\"mxc_isi.0\":0 $fmt,\"mxc_isi.1\":0 $fmt"
    media-ctl -d /dev/media0 -V "$pads" || return 1
    v4l2-ctl -d "$CAM_VIDEO" -v "width=$1,height=$2,pixelformat=YUYV" || return 1
    local info
    info=$(LC_ALL=C v4l2-ctl -d "$CAM_VIDEO" -V) || return 1
    if [[ $info != *"'YUYV'"* || ! $info =~ Width/Height[[:space:]]*:[[:space:]]*($1)/($2)([[:space:]]|$) ]]; then
        echo 'Capture size mismatch. Check media-ctl -p.' >&2
        return 1
    fi
}

OV5640view() {
    local w h
    read -r w h < <(_ov5640_size "$@") || return 2
    _ov5640_set "$w" "$h" || return 1
    XDG_RUNTIME_DIR=${XDG_RUNTIME_DIR:-/run/user/0} WAYLAND_DISPLAY=${WAYLAND_DISPLAY:-wayland-0} \
    gst-launch-1.0 -q -e v4l2src device="$CAM_VIDEO" io-mode=mmap ! \
        "video/x-raw,format=YUY2,width=$w,height=$h,framerate=30/1" ! \
        fpsdisplaysink text-overlay=true fps-update-interval=500 sync=false \
        video-sink="imxvideoconvert_g2d composition-meta-enable=true ! waylandsink window-width=$w window-height=$h"
}

OV5640photo() (
    set -o pipefail
    local w h out
    read -r w h < <(_ov5640_size "$@") || return 2
    _ov5640_set "$w" "$h" || return 1
    out=$(mktemp "./photo_csi${CAM_CSI}_${w}x${h}_$(date +%Y%m%d_%H%M%S)_XXXXXX.jpg") || return 1
    trap 'rm -f -- "$out"' EXIT
    # Let exposure and white balance settle before encoding one frame.
    timeout 10 v4l2-ctl -d "$CAM_VIDEO" --stream-mmap=4 --stream-skip=30 --stream-count=1 --stream-to=- |
        gst-launch-1.0 -q fdsrc ! rawvideoparse format=yuy2 width="$w" height="$h" ! \
        jpegenc quality=95 ! filesink location="$out" || return 1
    [[ -s $out ]] || { echo 'Empty JPEG' >&2; return 1; }
    trap - EXIT
    echo "Saved $PWD/${out#./}"
)

if [[ ${BASH_SOURCE[0]} != "$0" ]]; then
    _cam_init "$@"
    return $?
fi
_cam_init "$@" || exit $?
export CAM_CSI CAM_RX CAM_SENSOR CAM_VIDEO
export -f _ov5640_size _ov5640_set OV5640view OV5640photo
export PS1='\u@\h:\w\$ '
exec /bin/bash --noprofile --norc
