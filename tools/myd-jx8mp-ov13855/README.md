# MYD-JX8MP OV13855 ISP bench configuration

The bench setup uses Linux `6.18.37-2.1.0-g427fc6a730b7` with
`myd-jx8mp-ov13855-isp.dtb`, NXP `isp-imx` 4.2.2.26.3 and
`isp-vvcam` revision `e6453233e67f5d2f180d6ec277158dd54fa67a25`.
The Linux source commit `4692dbc5e` contains the same board DTS as the
tested revision. The layer already adds the DTB in commit `363ba159af`.

`module/` contains the out-of-tree OV13855 kernel module sources.
Build against the configured target kernel with the matching cross
toolchain using `make -C "$KERNEL_BUILD" M="$PWD/module" modules`.
`isp/OV13855.c` contains the userspace ISI driver source for
`ov13855.drv`. It uses the NXP ISP SDK headers and the pinned
`isp-vvcam` header at `vvcam/common/vvsensor.h`.

The board test loaded the matching OV13855 and VVCAM modules and ran
`/opt/imx8-isp/bin/isp_media_server CAMERA0` from
`/run/jx8mp-ov13855-isp`, with `ov13855.drv`, `Sensor0_Entry.cfg`, the
IQ XML and its `dewarp_config/` file in that directory. The files here
are a bench snapshot. Packaging and boot-time service integration are
still pending.

With the ISP server and Weston running, the tested preview command is

```sh
XDG_RUNTIME_DIR=/run/user/0 WAYLAND_DISPLAY=wayland-0 \
  gst-launch-1.0 -e -v v4l2src device=/dev/video2 \
  ! 'video/x-raw,format=NV12,width=2112,height=1568,framerate=60/1,pixel-aspect-ratio=1/1' \
  ! fpsdisplaysink text-overlay=false fps-update-interval=2000 \
    video-sink='waylandsink fullscreen=true force-aspect-ratio=true' sync=false
```

The ISP delivers the native binned frame size. Weston fits the image
to the HDMI output while preserving its aspect ratio. A short board
test measured 59.9 fps with zero sink drops.

The IQ is derived from the MYD-JS8MPQ tuning. Five covered-lens RAW10
frames gave a median of 64 on all four Bayer channels. Enabling BLS
at 64 reduced dark-frame RGB from 91/39/55 to 4/0/0. Fixed white
balance uses red 2.04, green 1.00 and blue 1.44. The AE target of 55
and the adjusted gamma curve reduced clipped luma pixels from 10.6%
to 7.2% in the direct-lamp test, with a one-code decrease in frame
median luma. Some lamp pixels still clip. The HDMI monitor also
appeared warm on a separate neutral gray test.
