SUMMARY = "MEasy HMI Qt6 demonstration"
LICENSE = "CLOSED"

SRC_URI = "git://github.com/MYiR-Dev/mxapp.git;protocol=https;branch=MXAPP2-QT6-IMX9X \
           file://myir.mp4 file://myir.png file://myir.bmp file://myir.jpg"
SRCREV = "3da3aa1f8b108019ccacdcaecaae403de18173a5"
S = "${UNPACKDIR}/${BP}"

inherit_defer ${@bb.utils.contains('BBFILE_COLLECTIONS', 'qt6-layer', 'qt6-cmake', '', d)}

python () {
    if 'qt6-layer' not in d.getVar('BBFILE_COLLECTIONS').split():
        raise bb.parse.SkipRecipe("myir-hmi requires meta-qt6")
}

DEPENDS = "qtbase qtdeclarative qtdeclarative-native qtmultimedia qttools-native qtvirtualkeyboard"
EXTRA_OECMAKE += "-DENABLE_PLAYER=ON"

RDEPENDS:${PN} = "qtbase-plugins qtdeclarative-qmlplugins qtmultimedia-qmlplugins qtvirtualkeyboard-qmlplugins"

do_install() {
    install -Dm 0755 ${B}/mxapp2 ${D}${bindir}/mxapp2
    install -Dm 0644 ${UNPACKDIR}/myir.mp4 ${D}${datadir}/myir/Video/myir.mp4
    install -d ${D}${datadir}/myir/Capture
    install -m 0644 ${UNPACKDIR}/myir.png ${UNPACKDIR}/myir.bmp ${UNPACKDIR}/myir.jpg ${D}${datadir}/myir/Capture/
}

FILES:${PN} += "${datadir}/myir/Video ${datadir}/myir/Capture"
