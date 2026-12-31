FILESEXTRAPATHS_prepend := "${THISDIR}/${PN}:"
SRC_URI += " ${@bb.utils.contains('MACHINENAME', 'myd-jx8mx', 'file://0001-FEAT-myd_jx8mx-imx8mq-2GDDR-configure.patch', '', d)}"
EXTRA_OEMAKE_append_mys-8mmx-1g = " CFG_TZDRAM_START=0x7e000000 CFG_DDR_SIZE=0x40000000"

SRC_URI_append_mys-8mmx-1g = " file://0002-FIX-mys-8mmx-1g-optee-address.patch"
