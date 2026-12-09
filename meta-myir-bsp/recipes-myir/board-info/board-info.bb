SUMMARY = "MYIR board hardware and release information"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

PACKAGE_ARCH = "${MACHINE_ARCH}"

MYIR_OTA_HWREV ?= "1.0"
MYIR_RELEASE_VERSION ?= ""
MYIR_INSTALLED_VERSION = "${@d.getVar('MYIR_RELEASE_VERSION') or d.getVar('DISTRO_VERSION')}"

do_install() {
    install -d ${D}${sysconfdir}
    printf '%s %s\n' "${MACHINE}" "${MYIR_OTA_HWREV}" > ${D}${sysconfdir}/hwrevision
    printf 'rootfs %s\n' "${MYIR_INSTALLED_VERSION}" > ${D}${sysconfdir}/sw-versions
}
