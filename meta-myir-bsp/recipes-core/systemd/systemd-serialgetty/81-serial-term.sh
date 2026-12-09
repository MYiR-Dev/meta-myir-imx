if [ "${TERM:-}" = "dumb" ] && [ "$(tty 2>/dev/null)" = "/dev/ttymxc1" ]; then
    TERM=vt220
    export TERM
fi
