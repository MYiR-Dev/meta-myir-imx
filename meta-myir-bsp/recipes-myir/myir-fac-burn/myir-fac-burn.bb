SUMMARY = "MYD-JX8MP eMMC provisioning tool and product image payload"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"
COMPATIBLE_MACHINE = "^myd-jx8mp$"
PACKAGE_ARCH = "${MACHINE_ARCH}"

SRC_URI = "file://myir-burn-emmc"
S = "${UNPACKDIR}"

MYIR_FACTORY_LAYOUT = "${@bb.utils.contains('OTA_SUPPORT', '1', 'ab', 'single', d)}"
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
    script = pathlib.Path(d.getVar('UNPACKDIR')) / 'myir-burn-emmc'
    target = sbindir / script.name
    target.write_text(script.read_text().replace('@LAYOUT@', d.getVar('MYIR_FACTORY_LAYOUT'))
                                       .replace('@ROOT_HOME@', d.getVar('ROOT_HOME')))
    target.chmod(0o755)
}

FILES:${PN} += "${ROOT_HOME}/mfgimage"

RDEPENDS:${PN} = " \
    coreutils grep mmc-utils dosfstools \
    e2fsprogs-e2fsck e2fsprogs-resize2fs e2fsprogs-tune2fs \
    util-linux-blockdev util-linux-findmnt util-linux-flock util-linux-lsblk \
    util-linux-mount util-linux-sfdisk util-linux-umount udev \
"
