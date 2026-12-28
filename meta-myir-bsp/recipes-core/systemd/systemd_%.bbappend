FILESEXTRAPATHS:prepend := "${THISDIR}/${BPN}:"

SRC_URI += "file://0001-units-systemd-udevd-Set-PrivateMounts-to-no.patch"

PACKAGECONFIG:remove = "osc-context"

WATCHDOG_RUNTIME_SEC ??= "30"

do_install:append() {
    if [ -f "${D}${sysconfdir}/systemd/system.conf" ]; then
        sed -i -e "s/^#RuntimeWatchdogSec=.*/RuntimeWatchdogSec=${WATCHDOG_RUNTIME_SEC}/" \
            "${D}${sysconfdir}/systemd/system.conf"
    fi
}
