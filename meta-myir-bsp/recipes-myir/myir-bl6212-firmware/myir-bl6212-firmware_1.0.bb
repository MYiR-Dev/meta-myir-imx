SUMMARY = "BL6212 Wi-Fi and Bluetooth firmware for MYD-JX8MP"
LICENSE = "CLOSED"

COMPATIBLE_MACHINE = "^myd-jx8mp$"
PACKAGE_ARCH = "${MACHINE_ARCH}"

SRC_URI = " \
    file://fw_bcm43438a1.bin \
    file://bcm43438a1.hcd \
"
S = "${UNPACKDIR}"

do_install() {
    install -d ${D}${nonarch_base_libdir}/firmware/brcm
    install -m 0644 ${S}/fw_bcm43438a1.bin \
        ${D}${nonarch_base_libdir}/firmware/brcm/brcmfmac43430-sdio.myir,myd-jx8mp.bin
    ln -sf brcmfmac43430-sdio.myir,myd-jx8mp.bin \
        ${D}${nonarch_base_libdir}/firmware/brcm/brcmfmac43430-sdio.AP6212.bin
    ln -sf brcmfmac43430-sdio.AP6212.txt \
        ${D}${nonarch_base_libdir}/firmware/brcm/brcmfmac43430-sdio.myir,myd-jx8mp.txt
    install -m 0644 ${S}/bcm43438a1.hcd \
        ${D}${nonarch_base_libdir}/firmware/brcm/BCM43430A1.myir,myd-jx8mp.hcd

    install -d ${D}${sysconfdir}/modprobe.d
    echo "options brcmfmac feature_disable=0x2000" \
        > ${D}${sysconfdir}/modprobe.d/brcmfmac.conf
    chmod 0644 ${D}${sysconfdir}/modprobe.d/brcmfmac.conf
}

FILES:${PN} = " \
    ${nonarch_base_libdir}/firmware/brcm/ \
    ${sysconfdir}/modprobe.d/brcmfmac.conf \
"
