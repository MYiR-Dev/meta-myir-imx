FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

SRC_URI:append:myd-jx8mp = " \
    file://10-no-osc.conf \
    file://81-serial-term.sh \
"

S:myd-jx8mp = "${UNPACKDIR}"

do_install:append:myd-jx8mp() {
    install -Dm 0644 ${S}/10-no-osc.conf \
        ${D}${sysconfdir}/systemd/system/serial-getty@ttymxc1.service.d/10-no-osc.conf
    install -Dm 0644 ${S}/81-serial-term.sh \
        ${D}${sysconfdir}/profile.d/81-serial-term.sh
}
