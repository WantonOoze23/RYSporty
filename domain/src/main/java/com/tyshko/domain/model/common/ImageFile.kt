package com.tyshko.domain.model.common

/** Raw image bytes; reading from android.net.Uri happens in :app/:data. */
class ImageFile(
    val fileName: String,
    val mimeType: String,
    val bytes: ByteArray
) {
    val sizeBytes: Int get() = bytes.size
}
