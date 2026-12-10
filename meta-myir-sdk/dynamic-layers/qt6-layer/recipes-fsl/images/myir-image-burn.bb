SUMMARY = "MYD-JX8MP SD image for automatic eMMC factory provisioning"
LICENSE = "MIT"
COMPATIBLE_MACHINE = "^myd-jx8mp$"

inherit core-image

IMAGE_FEATURES += "allow-empty-password empty-root-password"
IMAGE_INSTALL += "myir-fac-burn"
IMAGE_INSTALL:remove = "udev-extraconf"
WKS_FILE = "${SOC_DEFAULT_WKS_FILE}"
