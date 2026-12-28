SUMMARY = "MYIR audio and camera diagnostic scripts"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/GPL-2.0-only;md5=801f80980d171dd6425610833a22dbe6"

SRC_URI = " \
    file://myir_audio_play \
    file://myir_audio_arecord \
    file://camera_cam006 \
    file://camera_gmsl \
    file://camera_ov13855.sh \
    file://camera_ov5640.sh \
"
S = "${UNPACKDIR}"

RDEPENDS:${PN} = "alsa-utils-aplay bash gstreamer1.0-plugins-base-apps python3-core"

do_install() {
    install -d ${D}${sysconfdir}/myir_test
    install -m 0755 \
        ${S}/myir_audio_play \
        ${S}/myir_audio_arecord \
        ${S}/camera_cam006 \
        ${S}/camera_gmsl \
        ${S}/camera_ov13855.sh \
        ${S}/camera_ov5640.sh \
        ${D}${sysconfdir}/myir_test/
}
