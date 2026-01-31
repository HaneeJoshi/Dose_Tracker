package com.hanee.medicinereminder.utils

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File

fun uriToMultipart(context: Context, uri: Uri): MultipartBody.Part {
    val inputStream = context.contentResolver.openInputStream(uri)

    val file = File(context.cacheDir, "upload_${System.currentTimeMillis()}")
    file.outputStream().use { output ->
        inputStream?.copyTo(output)
    }

    val requestBody = RequestBody.create(
        "*/*".toMediaTypeOrNull(),
        file
    )

    return MultipartBody.Part.createFormData(
        "file",
        file.name,
        requestBody
    )
}
