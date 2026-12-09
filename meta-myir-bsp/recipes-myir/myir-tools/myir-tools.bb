SUMMARY = "MYIR audio playback and capture diagnostics"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/GPL-2.0-only;md5=801f80980d171dd6425610833a22dbe6"

SRC_URI = "file://myir_audio_play file://myir_audio_arecord"
S = "${UNPACKDIR}"

RDEPENDS:${PN} = "alsa-utils-aplay gstreamer1.0-plugins-base-apps"

do_install() {
    install -d ${D}${sysconfdir}/myir_test
    install -m 0755 ${S}/myir_audio_play ${S}/myir_audio_arecord ${D}${sysconfdir}/myir_test/
}
