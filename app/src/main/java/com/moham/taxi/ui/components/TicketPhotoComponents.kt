package com.moham.taxi.ui.components

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.moham.taxi.utils.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Caché LRU en memoria para miniaturas de tickets.
 * Evita releer del disco y decodificar continuamente durante el scroll en LazyColumn.
 * Capacidad máxima de 100 miniaturas (~6 MB de RAM máx.).
 */
object TicketThumbnailCache {
    private val cache = object : LruCache<String, ImageBitmap>(100) {}

    fun get(key: String): ImageBitmap? = cache.get(key)
    fun put(key: String, bitmap: ImageBitmap) {
        cache.put(key, bitmap)
    }
    fun remove(key: String): ImageBitmap? = cache.remove(key)
    fun clear() {
        cache.evictAll()
    }
}

@Composable
fun TicketPhotoThumbnail(
    photoPath: String?,
    modifier: Modifier = Modifier.size(48.dp),
    onClick: () -> Unit
) {
    if (photoPath.isNullOrBlank()) return

    val context = LocalContext.current
    var bitmap by remember(photoPath) {
        mutableStateOf(TicketThumbnailCache.get(photoPath))
    }

    LaunchedEffect(photoPath) {
        if (bitmap == null) {
            withContext(Dispatchers.IO) {
                val file = ImageUtils.getTicketPhotoFile(context, photoPath)
                if (file != null && file.exists()) {
                    val decoded = ImageUtils.decodeSampledBitmap(file.absolutePath, targetSize = 144)
                    if (decoded != null) {
                        val imageBitmap = decoded.asImageBitmap()
                        TicketThumbnailCache.put(photoPath, imageBitmap)
                        bitmap = imageBitmap
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = "Ticket Photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Default.Image,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun TicketPhotoDialog(
    photoPath: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var bitmap by remember(photoPath) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }

    LaunchedEffect(photoPath) {
        withContext(Dispatchers.IO) {
            val file = ImageUtils.getTicketPhotoFile(context, photoPath)
            if (file != null && file.exists()) {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, bounds)
                val options = BitmapFactory.Options().apply {
                    inSampleSize = if (bounds.outWidth > 0 && bounds.outHeight > 0) {
                        ImageUtils.calculateInSampleSize(bounds.outWidth, bounds.outHeight, 1600)
                    } else {
                        1
                    }
                }
                val decoded = BitmapFactory.decodeFile(file.absolutePath, options)
                if (decoded != null) {
                    bitmap = decoded.asImageBitmap()
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = true)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.9f))
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap!!,
                    contentDescription = "Full Ticket Photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(64.dp)
                    )
                }
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.5f), shape = RoundedCornerShape(50))
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun InlineTicketPhoto(
    photoPath: String?,
    modifier: Modifier = Modifier
) {
    if (photoPath.isNullOrBlank()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.05f)),
            contentAlignment = Alignment.Center
        ) {
            Text("Sin ticket adjunto", color = Color.White.copy(alpha = 0.5f))
        }
        return
    }

    val context = LocalContext.current
    var bitmap by remember(photoPath) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }

    LaunchedEffect(photoPath) {
        withContext(Dispatchers.IO) {
            val file = ImageUtils.getTicketPhotoFile(context, photoPath)
            if (file != null && file.exists()) {
                val decoded = ImageUtils.decodeSampledBitmap(file.absolutePath, targetSize = 512)
                    ?: BitmapFactory.decodeFile(file.absolutePath)
                if (decoded != null) {
                    bitmap = decoded.asImageBitmap()
                }
            }
        }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap!!,
            contentDescription = "Ticket Photo",
            contentScale = ContentScale.FillWidth,
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
        )
    } else {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.05f)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color.White.copy(alpha = 0.5f))
        }
    }
}
