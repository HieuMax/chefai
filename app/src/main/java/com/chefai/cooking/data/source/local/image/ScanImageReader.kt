package com.chefai.cooking.data.source.local.image

import android.content.Context
import android.graphics.Bitmap
import coil3.ImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.chefai.cooking.domain.model.common.AppErrorKind
import com.chefai.cooking.domain.model.common.AppException
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject

/**
 * Prepares a photo for upload: downsampled to [MAX_SIZE_PX] and re-encoded as JPEG, which keeps the
 * upload small and drops metadata such as location. Coil handles sampling, rotation and formats.
 */
class ScanImageReader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val imageLoader: ImageLoader,
) {
    suspend fun readJpeg(uri: String): ByteArray {
        val request = ImageRequest.Builder(context)
            .data(uri)
            .size(MAX_SIZE_PX)
            .allowHardware(false)
            .build()
        val image = (imageLoader.execute(request) as? SuccessResult)?.image
            ?: throw AppException(AppErrorKind.INVALID_INPUT)
        return withContext(Dispatchers.Default) {
            ByteArrayOutputStream().use { output ->
                image.toBitmap().compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
                output.toByteArray()
            }
        }
    }

    private companion object {
        const val MAX_SIZE_PX = 1280
        const val JPEG_QUALITY = 85
    }
}
