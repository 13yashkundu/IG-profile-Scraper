package com.example.scraper

import android.content.Context
import android.os.Environment
import android.widget.Toast
import androidx.core.net.toUri
import android.app.DownloadManager

object MediaDownloader {
    fun download(
        context : Context,
        url : String?,
        isVideo : Boolean,
        username : String?){

        if (url.isNullOrBlank()){
            Toast.makeText(context, "Media Url is not valid", Toast.LENGTH_SHORT).show()
            return
        }

        val cleanedUsername = username?.trim()?.ifBlank { "instagram User"} ?: "instagram user"
        val mediaType = if (isVideo) ".mp4" else ".jpeg"
        val mime = if (isVideo) "video/mp4" else "image/jpeg"
        val location = Environment.DIRECTORY_DOWNLOADS
        val fileName = "SCRAPED_${cleanedUsername}_${System.currentTimeMillis()}$mediaType"

        val request = DownloadManager.Request(url.toUri())
            .setTitle(fileName)
            .setMimeType(mime)
            .addRequestHeader("USer-Agent",
                "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
            )
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)
            .setDestinationInExternalPublicDir(location, "Scraped/$fileName")

        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        downloadManager.enqueue(request)
        Toast.makeText(context, "Downloading...", Toast.LENGTH_SHORT).show()
    }
}