package com.example.pawhome.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.DataOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Helper terpusat untuk upload gambar ke Cloudinary.
 * Dipakai oleh EditProfileScreen, PetRepository, dan CommunityChatRepository
 * supaya tidak ada duplikasi konfigurasi cloud name / upload preset.
 */
object CloudinaryHelper {
    private const val CLOUD_NAME = "dlqcqkvve"
    private const val UPLOAD_PRESET = "t8rxvx6y"

    /**
     * Upload gambar dari [uri] ke Cloudinary, mengembalikan secure_url jika berhasil,
     * atau null jika gagal.
     *
     * @param filenamePrefix prefix nama file di Cloudinary (misal "chat_", "profile_")
     */
    suspend fun uploadImage(
        uri: Uri,
        context: Context,
        filenamePrefix: String = "image_"
    ): String? = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(uri) ?: return@withContext null

            val url = URL("https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload")
            val conn = url.openConnection() as HttpURLConnection
            val boundary = "Boundary-${UUID.randomUUID()}"
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.doInput = true
            conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")

            val outputStream = DataOutputStream(conn.outputStream)

            // upload_preset field
            outputStream.writeBytes("--$boundary\r\n")
            outputStream.writeBytes("Content-Disposition: form-data; name=\"upload_preset\"\r\n\r\n")
            outputStream.writeBytes("$UPLOAD_PRESET\r\n")

            // file field
            outputStream.writeBytes("--$boundary\r\n")
            outputStream.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"$filenamePrefix${UUID.randomUUID()}.jpg\"\r\n")
            outputStream.writeBytes("Content-Type: image/jpeg\r\n\r\n")
            val buffer = ByteArray(4096)
            var bytesRead: Int
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
            }
            outputStream.writeBytes("\r\n")
            outputStream.writeBytes("--$boundary--\r\n")
            outputStream.flush()
            outputStream.close()
            inputStream.close()

            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                val responseText = conn.inputStream.bufferedReader().use { it.readText() }
                JSONObject(responseText).getString("secure_url")
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
