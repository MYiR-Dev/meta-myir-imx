SUMMARY = "MYIR display and touch diagnostics"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://70-ilitek-usb-power.rules file://check-touch-mapping"
S = "${UNPACKDIR}"

RDEPENDS:${PN} = "udev"

do_install() {
    install -Dm 0644 ${S}/70-ilitek-usb-power.rules ${D}${nonarch_base_libdir}/udev/rules.d/70-ilitek-usb-power.rules
    install -Dm 0755 ${S}/check-touch-mapping ${D}${bindir}/check-touch-mapping
}
