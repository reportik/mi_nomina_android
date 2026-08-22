package com.iteknia.minomina.custom

import io.reactivex.Observable
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.OutputStream
import java.net.HttpURLConnection
import java.util.concurrent.TimeUnit

class FileDownloader(okHttpClient: OkHttpClient) {

    companion object {
        private const val BUFFER_LENGTH_BYTES = 1024 * 8
        private const val HTTP_TIMEOUT = 30
    }

    private var okHttpClient: OkHttpClient

    init {
        val okHttpBuilder = okHttpClient.newBuilder()
            .connectTimeout(HTTP_TIMEOUT.toLong(), TimeUnit.SECONDS)
            .readTimeout(HTTP_TIMEOUT.toLong(), TimeUnit.SECONDS)
        this.okHttpClient = okHttpBuilder.build()
    }

    fun download(url: String, file: File, bearerToken: String? = null): Observable<Int> {
        return download(url, bearerToken) { file.outputStream() }
    }

    fun download(
        url: String,
        bearerToken: String? = null,
        outputStreamProvider: () -> OutputStream
    ): Observable<Int> {
        return Observable.create<Int> { emitter ->
            val requestBuilder = Request.Builder().url(url)
            if (!bearerToken.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $bearerToken")
            }
            val request = requestBuilder.build()
            val response = okHttpClient.newCall(request).execute()
            val body = response.body
            val responseCode = response.code
            if (responseCode >= HttpURLConnection.HTTP_OK &&
                responseCode < HttpURLConnection.HTTP_MULT_CHOICE &&
                body != null) {
                val length = body.contentLength()
                body.byteStream().use { input ->
                    outputStreamProvider().use { fileOut ->
                        var bytesCopied = 0
                        val buffer = ByteArray(BUFFER_LENGTH_BYTES)
                        var bytes = input.read(buffer)
                        while (bytes >= 0) {
                            fileOut.write(buffer, 0, bytes)
                            bytesCopied += bytes
                            bytes = input.read(buffer)
                            if (length > 0) {
                                emitter.onNext(((bytesCopied * 100) / length).toInt())
                            }
                        }
                        fileOut.flush()
                    }
                }
                emitter.onComplete()
            } else {
                val errorBody = try {
                    body?.string()?.take(300)
                } catch (e: Exception) {
                    null
                }
                throw IllegalArgumentException(
                    "Error HTTP $responseCode al descargar PDF: $url" +
                        if (!errorBody.isNullOrBlank()) " | $errorBody" else ""
                )
            }
        }
    }
}
