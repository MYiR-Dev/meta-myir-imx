SUMMARY = "MEasy HMI Qt6 demonstration"
LICENSE = "CLOSED"

SRC_URI = "gitsm://github.com/MYiR-Dev/mxapp.git;protocol=https;branch=MXAPP2-QT6-IMX9X \
           file://msyh.ttc \
           file://myir.mp4 \
           file://song.mp3 \
	   file://song.wav \
           file://myir.png \
           file://myir.bmp \
           file://myir.jpg \
"
SRCREV = "3da3aa1f8b108019ccacdcaecaae403de18173a5"

S = "${UNPACKDIR}/${BP}"

inherit_defer ${@bb.utils.contains('BBFILE_COLLECTIONS', 'qt6-layer', 'qt6-cmake', '', d)}

python () {
    if 'qt6-layer' not in d.getVar('BBFILE_COLLECTIONS').split():
        raise bb.parse.SkipRecipe("myir-hmi requires meta-qt6")
}

DEPENDS = "\
    qtbase \
    qtdeclarative \
    qtdeclarative-native \
    qtmultimedia \
    qttools-native \
    qtvirtualkeyboard \
"

EXTRA_OECMAKE = "-DCMAKE_BUILD_TYPE=Release"
EXTRA_OECMAKE += "-DENABLE_PLAYER=ON"

RDEPENDS:${PN} = "qtbase-plugins qtdeclarative-qmlplugins qtmultimedia-qmlplugins qtvirtualkeyboard-qmlplugins"

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${B}/mxapp2 ${D}${bindir}

    install -d ${D}${datadir}/fonts/ttf
    install -m 0644 ${UNPACKDIR}/msyh.ttc ${D}${datadir}/fonts/ttf/

    install -d ${D}${datadir}/myir/Video
    install -m 0644 ${UNPACKDIR}/myir.mp4 ${D}${datadir}/myir/Video/

    install -d ${D}${datadir}/myir/Music
    install -m 0644 ${UNPACKDIR}/song.mp3 ${D}${datadir}/myir/Music/
    install -m 0644 ${UNPACKDIR}/song.wav ${D}${datadir}/myir/Music/

    install -d ${D}${datadir}/myir/Capture
    install -m 0644 ${UNPACKDIR}/myir.png ${D}${datadir}/myir/Capture/
    install -m 0644 ${UNPACKDIR}/myir.bmp ${D}${datadir}/myir/Capture/
    install -m 0644 ${UNPACKDIR}/myir.jpg ${D}${datadir}/myir/Capture/
}

FILES:${PN} += "\
    ${bindir}/mxapp2 \
    ${datadir}/fonts/ttf/msyh.ttc \
    ${datadir}/myir/Video/myir.mp4 \
    ${datadir}/myir/Music/song.mp3 \
    ${datadir}/myir/Music/song.wav \
    ${datadir}/myir/Capture/myir.png \
    ${datadir}/myir/Capture/myir.bmp \
    ${datadir}/myir/Capture/myir.jpg \
"

