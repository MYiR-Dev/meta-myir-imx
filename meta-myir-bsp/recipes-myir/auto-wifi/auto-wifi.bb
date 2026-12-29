SUMMARY = "Auto wifi ap and sta"
DESCRIPTION = "Script to connect wifi sta and ap for MYIR boards"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://COPYING;md5=1c3a7fb45253c11c74434676d84fe7dd"

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI = " \
    file://ifup_wifi_ap \
    file://ifup_wifi_sta \
    file://ifup_wifi_forward \
    file://myir_hostapd.conf \
    file://myir_udhcpd.conf \
    file://COPYING \
"

S = "${UNPACKDIR}"

PACKAGE_ARCH = "${MACHINE_ARCH}"

do_install() {
    install -d ${D}${bindir}
    install -d ${D}${sysconfdir}

    install -m 0755 ${S}/ifup_wifi_ap ${D}${bindir}/
    install -m 0755 ${S}/ifup_wifi_sta ${D}${bindir}/
    install -m 0755 ${S}/ifup_wifi_forward ${D}${bindir}/

    install -m 0644 ${S}/myir_hostapd.conf ${D}${sysconfdir}/
    install -m 0644 ${S}/myir_udhcpd.conf ${D}${sysconfdir}/
}

FILES:${PN} += " \
    ${bindir}/ifup_wifi_ap \
    ${bindir}/ifup_wifi_sta \
    ${bindir}/ifup_wifi_forward \
    ${sysconfdir}/myir_hostapd.conf \
    ${sysconfdir}/myir_udhcpd.conf \
"
