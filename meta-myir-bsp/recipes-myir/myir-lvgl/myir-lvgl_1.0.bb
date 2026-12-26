SUMMARY = "MEasyLVGL demonstration"
LICENSE = "CLOSED"

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI = "gitsm://github.com/MYiR-Dev/MEasyLVGL.git;protocol=https;branch=release_v9.3 \
           file://0001-Fix-LVGL-exit-black-screen-and-portrait-DSI-layout.patch \
"
SRCREV = "c8a7754b26c8df76c8e16eeb15411d5bf00dffe5"
S = "${UNPACKDIR}/${BP}"

inherit cmake pkgconfig

DEPENDS = "wayland wayland-native wayland-protocols libxkbcommon libdrm libevdev python3-pcpp-native"

do_install() {
    install -Dm 0755 ${B}/bin/myir_lvgl ${D}${bindir}/myir_lvgl
    install -d ${D}${datadir}/myir/lv_demos
    for directory in slides assets; do
        if [ -d ${S}/lv_demos/src/high_res/$directory ]; then
            cp -R --no-preserve=ownership ${S}/lv_demos/src/high_res/$directory ${D}${datadir}/myir/lv_demos/
        fi
    done
}

FILES:${PN} += "${datadir}/myir/lv_demos"
