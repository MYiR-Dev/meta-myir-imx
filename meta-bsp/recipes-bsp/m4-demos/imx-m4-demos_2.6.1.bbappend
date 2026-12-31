do_install_append_mys-8mmx-1g() {
    fw="$(find "${D}" -type f -name imx8mm_m4_TCM_rpmsg_lite_pingpong_rtos_linux_remote.bin | head -n1)"
    [ -n "$fw" ] || bbfatal "Missing M4 RPMsg firmware"
    old="$(dd if="$fw" bs=1 skip=10057 count=4 2>/dev/null | od -An -tx1 | tr -d " \n")"
    if [ "$old" = "000000b8" ]; then
        printf "\000\000\200\173" | dd of="$fw" bs=1 seek=10057 conv=notrunc status=none
    elif [ "$old" != "0000807b" ]; then
        bbfatal "Unexpected RPMsg base bytes at offset 10057: $old"
    fi
}

do_deploy_append_mys-8mmx-1g() {
    fw="${DEPLOYDIR}/imx8mm_m4_TCM_rpmsg_lite_pingpong_rtos_linux_remote.bin"
    [ -f "$fw" ] || bbfatal "Missing deployed M4 RPMsg firmware"
    old="$(dd if="$fw" bs=1 skip=10057 count=4 2>/dev/null | od -An -tx1 | tr -d " \n")"
    if [ "$old" = "000000b8" ]; then
        printf "\000\000\200\173" | dd of="$fw" bs=1 seek=10057 conv=notrunc status=none
    elif [ "$old" != "0000807b" ]; then
        bbfatal "Unexpected deployed RPMsg base bytes at offset 10057: $old"
    fi
}
