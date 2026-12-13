package com.dot.gallery.feature_node.presentation.exif

// Translate the metadata reader's standard labels at the UI boundary. Keep raw
// names, numeric values and maker-specific tags intact for inspection and keys.
internal fun metadataDirectoryDisplayName(name: String): String = when (name) {
    "Exif IFD0" -> "EXIF 主图像"
    "Exif SubIFD" -> "EXIF 拍摄信息"
    "Exif Thumbnail" -> "EXIF 缩略图"
    "GPS" -> "GPS 位置信息"
    "ICC Profile" -> "ICC 色彩配置"
    "File" -> "文件"
    "File Type" -> "文件类型"
    else -> name
}

private val commonMetadataTagLabels = mapOf(
    "Date/Time Original" to "原始拍摄时间",
    "Date/Time Digitized" to "数字化时间",
    "Date/Time" to "修改时间",
    "Make" to "制造商",
    "Model" to "型号",
    "Software" to "软件",
    "Artist" to "作者",
    "Copyright" to "版权",
    "Image Width" to "图像宽度",
    "Image Height" to "图像高度",
    "Orientation" to "方向",
    "X Resolution" to "水平分辨率",
    "Y Resolution" to "垂直分辨率",
    "Resolution Unit" to "分辨率单位",
    "Compression Type" to "压缩类型",
    "Color Space" to "色彩空间",
    "Exposure Time" to "曝光时间",
    "Exposure Program" to "曝光程序",
    "Exposure Bias Value" to "曝光补偿",
    "F-Number" to "光圈值",
    "ISO Speed Ratings" to "ISO 感光度",
    "ISO Speed" to "ISO 感光度",
    "Focal Length" to "焦距",
    "Focal Length 35" to "35 毫米等效焦距",
    "Metering Mode" to "测光模式",
    "Flash" to "闪光灯",
    "White Balance" to "白平衡",
    "Lens Model" to "镜头型号",
    "Lens Make" to "镜头制造商",
    "GPS Latitude" to "GPS 纬度",
    "GPS Longitude" to "GPS 经度",
    "GPS Altitude" to "GPS 海拔",
    "File Name" to "文件名",
    "File Size" to "文件大小",
    "File Modified Date" to "文件修改时间",
    "Detected File Type Name" to "检测到的文件类型",
    "Detected MIME Type" to "检测到的 MIME 类型",
)

internal fun metadataTagDisplayName(name: String): String = commonMetadataTagLabels[name] ?: name
