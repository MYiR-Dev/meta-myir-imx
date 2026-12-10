SUMMARY = "MYD-JX8MP eMMC provisioning tool and product image payload"
LICENSE = "MIT & GPL-2.0-only"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302 \
                    file://${COMMON_LICENSE_DIR}/GPL-2.0-only;md5=801f80980d171dd6425610833a22dbe6"
COMPATIBLE_MACHINE = "^myd-jx8mp$"
PACKAGE_ARCH = "${MACHINE_ARCH}"

inherit systemd

SRC_URI = "file://${BURN_SCRIPT} file://fac-burn-emmc.service"
S = "${UNPACKDIR}"

BURN_SCRIPT = "${@'burn_emmc_myd-jx8mp_dual_crypt.sh' if d.getVar('MYD_JX8MP_CAAM_DMCRYPT') == '1' else ('burn_emmc_myd-jx8mp_dual.sh' if d.getVar('OTA_SUPPORT') == '1' else 'burn_emmc_myd-jx8mp.sh')}"
do_install[depends] += "myir-image-emmc:do_image_complete imx-boot:do_deploy"

python do_install() {
    import pathlib
    import shutil
    from oe.bootfiles import get_boot_files

    dest = pathlib.Path(d.getVar('D'))
    deploy = pathlib.Path(d.getVar('DEPLOY_DIR_IMAGE'))
    payload = dest / d.getVar('ROOT_HOME').lstrip('/') / 'mfgimage'
    bootdir = payload / 'kernel_dtb'
    bootdir.mkdir(parents=True)

    for src, dst in get_boot_files(str(deploy), d.getVar('IMAGE_BOOT_FILES')):
        relative = pathlib.PurePosixPath(dst)
        if relative.is_absolute() or '..' in relative.parts:
            bb.fatal('Invalid factory boot destination: %s' % dst)
        target = bootdir / relative
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(deploy / src, target)

    if not (bootdir / d.getVar('KERNEL_IMAGETYPE')).is_file():
        bb.fatal('Factory boot payload is missing its kernel')

    rootfs = 'myir-image-emmc-%s.rootfs.ext4' % d.getVar('MACHINE')
    shutil.copyfile(deploy / rootfs, payload / 'rootfs-full.ext4')
    shutil.copyfile(deploy / 'imx-boot', payload / 'imx-boot')

    checksums = ['%s  %s\n' % (bb.utils.sha256_file(str(path)), path.relative_to(payload))
                 for path in sorted(payload.rglob('*')) if path.is_file()]
    (payload / 'SHA256SUMS').write_text(''.join(checksums))

    sbindir = dest / d.getVar('sbindir').lstrip('/')
    sbindir.mkdir(parents=True)
    source = pathlib.Path(d.getVar('UNPACKDIR'))
    script = (source / d.getVar('BURN_SCRIPT')).read_text()
    target = sbindir / 'myir-burn-emmc'
    target.write_text(script.replace('@ROOT_HOME@', d.getVar('ROOT_HOME'))
                            .replace('@ENCDATA_SIZE_MIB@', d.getVar('MYD_JX8MP_CAAM_DMCRYPT_DATA_SIZE_MIB') or '1024'))
    target.chmod(0o755)

    unitdir = dest / d.getVar('systemd_system_unitdir').lstrip('/')
    unitdir.mkdir(parents=True, exist_ok=True)
    unit = (source / 'fac-burn-emmc.service').read_text()
    (unitdir / 'fac-burn-emmc.service').write_text(unit.replace('@SBINDIR@', d.getVar('sbindir')))
}

SYSTEMD_SERVICE:${PN} = "fac-burn-emmc.service"
SYSTEMD_AUTO_ENABLE:${PN} = "enable"

PACKAGES =+ "${PN}-rootfs"
FILES:${PN}-rootfs = "${ROOT_HOME}/mfgimage/rootfs-full.ext4"
# The product filesystem is an image payload with its own package QA.
INSANE_SKIP:${PN}-rootfs += "buildpaths"
FILES:${PN} += "${ROOT_HOME}/mfgimage"

RDEPENDS:${PN} = " \
    ${PN}-rootfs (= ${EXTENDPKGV}) \
    coreutils grep mmc-utils dosfstools \
    e2fsprogs-e2fsck e2fsprogs-resize2fs e2fsprogs-tune2fs \
    util-linux-blockdev util-linux-findmnt util-linux-flock util-linux-lsblk \
    util-linux-mount util-linux-partx util-linux-sfdisk util-linux-umount udev \
"
RDEPENDS:${PN}:append = "${@bb.utils.contains('MYD_JX8MP_CAAM_DMCRYPT', '1', ' util-linux-blkdiscard', '', d)}"
