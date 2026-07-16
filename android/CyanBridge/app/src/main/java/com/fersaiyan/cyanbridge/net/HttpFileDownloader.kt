package com.fersaiyan.cyanbridge.net

import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

/**
 * Shared helper for streaming an HTTP GET response into a file.
 *
 * Downloads into a sibling `.part` temp file, verifies the byte count against the
 * server-provided `Content-Length` when present, then atomically replaces the
 * destination (falling back to a copy when rename fails).
 */
object HttpFileDownloader {

    private const val DEFAULT_BUFFER_SIZE = 256 * 1024

    /**
     * Downloads [url] into [out].
     *
     * @param onProgress invoked with the running byte count and the server-reported
     *   content length (which may be -1 when unknown).
     * @throws IllegalStateException on HTTP errors, empty bodies, or incomplete downloads.
     */
    fun downloadToFile(
        client: OkHttpClient,
        url: String,
        out: File,
        onProgress: (bytesRead: Long, contentLength: Long) -> Unit = { _, _ -> },
    ) {
        val req = Request.Builder().url(url).build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw IllegalStateException("Failed to download: HTTP ${resp.code} url=$url")
            }
            val body = resp.body ?: throw IllegalStateException("Empty response body: $url")
            val contentLen = body.contentLength() // may be -1 if unknown

            val parent = out.parentFile
                ?: throw IllegalStateException("Invalid output path (no parent): ${out.absolutePath}")
            parent.mkdirs()

            val tmp = File(parent, out.name + ".part")
            if (tmp.exists()) tmp.delete()

            FileOutputStream(tmp).use { fos ->
                val buf = ByteArray(DEFAULT_BUFFER_SIZE)
                var readTotal = 0L
                body.byteStream().use { input ->
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        fos.write(buf, 0, n)
                        readTotal += n
                        onProgress(readTotal, contentLen)
                    }
                }
                fos.flush()

                // If server provided a length, enforce it. This prevents "partial" installs
                // that later fail with missing/corrupt files.
                if (contentLen > 0L && readTotal != contentLen) {
                    runCatching { tmp.delete() }
                    throw IllegalStateException(
                        "Download incomplete: got=${readTotal}B expected=${contentLen}B url=$url",
                    )
                }
            }

            // Replace destination.
            if (out.exists()) out.delete()
            if (!tmp.renameTo(out)) {
                // Fallback copy if rename fails (e.g. across filesystems).
                tmp.copyTo(out, overwrite = true)
                runCatching { tmp.delete() }
            }
        }
    }
}
