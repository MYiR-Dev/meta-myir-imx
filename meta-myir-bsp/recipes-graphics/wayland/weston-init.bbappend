FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

PACKAGECONFIG_USE_G2D:mx943-nxp-bsp   ?= "use-g2d"

update_file() {
    sed -i -e "s,$1,$2," $3
}

insert_line_before() {
    sed -i -e "/$1/i $2" $3
}

insert_line_after() {
    sed -i -e "/$1/a $2" $3
}

do_install:append() {
    if [ ${@bb.utils.filter('DISTRO_FEATURES', 'systemd', d)} ]; then
        # Add weston.log back, used by NXP for testing (avoid duplicate --log)
        if ! grep -q -- "--log=" ${D}${systemd_system_unitdir}/weston.service; then
            update_file "ExecStart=/usr/bin/weston " "ExecStart=/usr/bin/weston --log=\$\{XDG_RUNTIME_DIR\}/weston.log " ${D}${systemd_system_unitdir}/weston.service
        fi
        # Allow Weston to stay alive when booted without HDMI/input attached so hotplug works
        if ! grep -q -- "--continue-without-input" ${D}${systemd_system_unitdir}/weston.service; then
            update_file "ExecStart=/usr/bin/weston " "ExecStart=/usr/bin/weston --continue-without-input " ${D}${systemd_system_unitdir}/weston.service
        fi

        # FIXME: weston should be run as weston, not as root
        update_file "User=weston" "User=root" ${D}${systemd_system_unitdir}/weston.service
        update_file "Group=weston" "Group=root" ${D}${systemd_system_unitdir}/weston.service
        # Decouple Weston from systemd-user-sessions/network.target to speed up graphical boot
        update_file "Requires=systemd-user-sessions.service" "Wants=seatd.service" ${D}${systemd_system_unitdir}/weston.service
        update_file "After=systemd-user-sessions.service" "After=seatd.service" ${D}${systemd_system_unitdir}/weston.service
    fi

    if [ -f ${D}${sysconfdir}/default/weston ]; then
        if ! grep -q "^HOME=" ${D}${sysconfdir}/default/weston; then
            printf "\nHOME=/root/\n" >> ${D}${sysconfdir}/default/weston
        fi
        if ! grep -q "^QT_QPA_PLATFORM=" ${D}${sysconfdir}/default/weston; then
            printf "QT_QPA_PLATFORM=wayland\n" >> ${D}${sysconfdir}/default/weston
        fi
    fi
}

do_install:append:mx6-nxp-bsp() {
    update_file "--no-resizeable" "--no-clients-resize" ${D}${sysconfdir}/xdg/weston/weston.ini
    # Don't start weston if no display hardware is available
    insert_line_after "^\[Unit\]" "ConditionPathExists=/dev/fb0" ${D}${systemd_system_unitdir}/weston.service
}

do_install:append:mx7-nxp-bsp() {
    update_file "--no-resizeable" "--no-clients-resize" ${D}${sysconfdir}/xdg/weston/weston.ini
    # Don't start weston if no display hardware is available
    insert_line_after "^\[Unit\]" "ConditionPathExists=/dev/fb0" ${D}${systemd_system_unitdir}/weston.service
}
