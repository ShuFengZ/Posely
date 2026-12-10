package com.example.posely.ui.compare

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.posely.data.Pose
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max

/**
 * 成片与参考图的对比查看：左半是参考姿势，右半是成片，中间可左右拖动。
 */
@Composable
fun CompareScreen(
    pose: Pose,
    photoUri: Uri,
    onBack: () -> Unit,
    onDone: () -> Unit,
) {
    var fraction by remember { mutableFloatStateOf(0.5f) }
    val captured = rememberBitmap(photoUri)

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        captured?.let {
            Image(
                bitmap = it,
                contentDescription = "成片",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val fullWidth = maxWidth

            // 参考图按左半部分裁剪，内部仍保持整幅宽度，形成「擦除」对比效果
            Box(
                Modifier
                    .fillMaxHeight()
                    .width(fullWidth * fraction)
                    .clipToBounds()
            ) {
                Image(
                    painter = painterResource(pose.imageRes),
                    contentDescription = "参考姿势",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .requiredWidth(fullWidth)
                        .fillMaxHeight(),
                )
            }

            // 分割线 + 手柄
            Canvas(
                Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            fraction = (change.position.x / size.width).coerceIn(0.03f, 0.97f)
                        }
                    }
            ) {
                val x = size.width * fraction
                drawLine(
                    color = Color.White.copy(alpha = 0.92f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 2.dp.toPx(),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.92f),
                    radius = 17.dp.toPx(),
                    center = Offset(x, size.height / 2f),
                )
                drawCircle(
                    color = Color(0xFF10201F),
                    radius = 7.dp.toPx(),
                    center = Offset(x, size.height / 2f),
                )
            }

            // 两侧标签
            SideLabel(text = "参考", modifier = Modifier.align(Alignment.TopStart))
            SideLabel(text = "我的", modifier = Modifier.align(Alignment.TopEnd))
        }

        Row(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(Color(0x66000000))
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                BackChevron()
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = pose.title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "左右拖动分割线对比",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 11.sp,
                )
            }
        }

        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White)
                    .clickable(onClick = onDone)
                    .padding(horizontal = 30.dp, vertical = 11.dp)
            ) {
                Text(
                    text = "再拍一张",
                    color = Color(0xFF10201F),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "已保存到相册 · Pictures/Posely",
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 11.sp,
            )
        }
    }
}

@Composable
private fun SideLabel(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .statusBarsPadding()
            .padding(top = 62.dp, start = 16.dp, end = 16.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0x66000000))
            .padding(horizontal = 11.dp, vertical = 5.dp)
    ) {
        Text(text = text, color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
    }
}

@Composable
private fun BackChevron() {
    Canvas(Modifier.size(18.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.66f, size.height * 0.2f)
            lineTo(size.width * 0.34f, size.height * 0.5f)
            lineTo(size.width * 0.66f, size.height * 0.8f)
        }
        drawPath(
            path = path,
            color = Color.White,
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
private fun rememberBitmap(uri: Uri): ImageBitmap? {
    val context = LocalContext.current
    return produceState<ImageBitmap?>(initialValue = null, uri) {
        value = withContext(Dispatchers.IO) {
            runCatching { decodeSampled(context, uri, maxDimension = 2048)?.asImageBitmap() }
                .getOrNull()
        }
    }.value
}

/** 按目标边长降采样解码，避免整张大图进内存导致 OOM。 */
private fun decodeSampled(context: Context, uri: Uri, maxDimension: Int): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, bounds)
    }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sampleSize = 1
    while (max(bounds.outWidth, bounds.outHeight) / sampleSize > maxDimension) {
        sampleSize *= 2
    }

    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val decoded = context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, options)
    } ?: return null

    // CameraX 只把方向写进 EXIF，BitmapFactory 不会自动应用，必须手动旋转
    val degrees = readExifRotation(context, uri)
    if (degrees == 0f) return decoded

    val matrix = Matrix().apply { postRotate(degrees) }
    return Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        .also { if (it !== decoded) decoded.recycle() }
}

private fun readExifRotation(context: Context, uri: Uri): Float =
    runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val orientation = ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
    }.getOrDefault(0f)
