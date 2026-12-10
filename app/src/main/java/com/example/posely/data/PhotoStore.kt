package com.example.posely.data

import android.content.ContentValues
import android.net.Uri
import android.provider.MediaStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 成片落到系统相册 Pictures/Posely。
 *
 * minSdk = 29，走 MediaStore 分区存储，不需要 WRITE_EXTERNAL_STORAGE 权限。
 */
object PhotoStore {

    private const val ALBUM_PATH = "Pictures/Posely"

    val collection: Uri
        get() = MediaStore.Images.Media.EXTERNAL_CONTENT_URI

    /** 生成一条待写入的媒体库记录（CameraX 会据此插入并回填 Uri）。 */
    fun newEntryValues(): ContentValues {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "Posely_$stamp.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, ALBUM_PATH)
        }
    }
}
