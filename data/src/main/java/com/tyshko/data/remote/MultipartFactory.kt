package com.tyshko.data.remote

import com.tyshko.domain.model.common.ImageFile
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

object MultipartFactory {
    fun imagePart(image: ImageFile, fieldName: String = "file"): MultipartBody.Part =
        MultipartBody.Part.createFormData(
            name = fieldName,
            filename = image.fileName,
            body = image.bytes.toRequestBody(image.mimeType.toMediaTypeOrNull())
        )

    fun imageParts(images: List<ImageFile>): List<MultipartBody.Part> =
        images.mapIndexed { index, image -> imagePart(image, fieldName = "photo$index") }
}
