package com.karan.gallery.data

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore

 data class GalleryPhoto(val id: Long, val uri: android.net.Uri, val name: String, val mimeType: String?)

class MediaStoreRepository(private val context: Context) {
    fun loadImages(): List<GalleryPhoto> {
        val result = mutableListOf<GalleryPhoto>()
        val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.MIME_TYPE
        )
        val sort = "${MediaStore.Images.Media.DATE_ADDED} DESC"
        context.contentResolver.query(collection, projection, null, null, sort)?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                result += GalleryPhoto(
                    id = id,
                    uri = ContentUris.withAppendedId(collection, id),
                    name = cursor.getString(nameColumn) ?: "Image",
                    mimeType = cursor.getString(mimeColumn)
                )
            }
        }
        return result
    }
}
