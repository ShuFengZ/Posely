package com.example.posely.ui.camera

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 参考图叠加层的交互状态。
 *
 * 由相机页持有，便于顶部栏的「展开 / 收起」按钮与手势共享同一份状态。
 */
class ReferenceUiState {
    var scale by mutableFloatStateOf(1f)
    var offset by mutableStateOf(Offset.Zero)
    var docked by mutableStateOf(false)

    /** 自增即请求「展开到全屏」，由叠加层自己播放动画。 */
    var expandSignal by mutableIntStateOf(0)

    /** 自增即请求「收起到左下角」。 */
    var dockSignal by mutableIntStateOf(0)

    fun requestExpand() {
        docked = false
        expandSignal++
    }

    fun requestDock() {
        docked = true
        dockSignal++
    }
}

/** 收起后占图片原始尺寸的比例。 */
private const val DOCK_SCALE = 0.30f

/** 低于这个缩放比例，松手即自动吸附到左下角。 */
private const val DOCK_TRIGGER_SCALE = 0.48f

@Composable
fun ReferenceOverlay(
    painter: Painter,
    alpha: Float,
    state: ReferenceUiState,
    dockBottomInset: Dp,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var settleJob by remember { mutableStateOf<Job?>(null) }

    val intrinsic = painter.intrinsicSize
    val imageAspect = if (intrinsic.height > 0f) intrinsic.width / intrinsic.height else 0.72f

    /** 图片在 Fit 模式下实际占用的像素尺寸，与下方布局算法保持一致。 */
    fun contentSizePx(): Pair<Float, Float> {
        val w = containerSize.width.toFloat()
        val h = containerSize.height.toFloat()
        if (w <= 0f || h <= 0f) return 0f to 0f
        val containerAspect = w / h
        return if (imageAspect > containerAspect) {
            w to (w / imageAspect)
        } else {
            (h * imageAspect) to h
        }
    }

    fun dockTarget(): Pair<Float, Offset> {
        val w = containerSize.width.toFloat()
        val h = containerSize.height.toFloat()
        if (w <= 0f || h <= 0f) return DOCK_SCALE to Offset.Zero

        val (contentW, contentH) = contentSizePx()
        val margin = with(density) { 14.dp.toPx() }
        val bottom = with(density) { dockBottomInset.toPx() }
        val thumbW = contentW * DOCK_SCALE
        val thumbH = contentH * DOCK_SCALE
        val centerX = margin + thumbW / 2f
        val centerY = h - bottom - margin - thumbH / 2f
        // offset 是相对容器中心的位移
        return DOCK_SCALE to Offset(centerX - w / 2f, centerY - h / 2f)
    }

    suspend fun animateTo(targetScale: Float, targetOffset: Offset) {
        val startScale = state.scale
        val startOffset = state.offset
        animate(0f, 1f, animationSpec = tween(240, easing = FastOutSlowInEasing)) { t, _ ->
            state.scale = startScale + (targetScale - startScale) * t
            state.offset = lerp(startOffset, targetOffset, t)
        }
    }

    LaunchedEffect(state.expandSignal) {
        if (state.expandSignal == 0) return@LaunchedEffect
        settleJob?.cancel()
        animateTo(1f, Offset.Zero)
    }

    LaunchedEffect(state.dockSignal) {
        if (state.dockSignal == 0) return@LaunchedEffect
        settleJob?.cancel()
        val (targetScale, targetOffset) = dockTarget()
        animateTo(targetScale, targetOffset)
    }

    Box(
        modifier
            .fillMaxSize()
            .onSizeChanged { containerSize = it }
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // 让图片盒子本身等于图片实际显示尺寸，这样圆角和阴影才能贴合内容
            val containerAspect = maxWidth.value / maxHeight.value
            val boxWidth: Dp
            val boxHeight: Dp
            if (imageAspect > containerAspect) {
                boxWidth = maxWidth
                boxHeight = maxWidth / imageAspect
            } else {
                boxHeight = maxHeight
                boxWidth = maxHeight * imageAspect
            }

            Image(
                painter = painter,
                contentDescription = "参考姿势",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(boxWidth, boxHeight)
                    .graphicsLayer {
                        scaleX = state.scale
                        scaleY = state.scale
                        translationX = state.offset.x
                        translationY = state.offset.y
                        this.alpha = alpha
                        if (state.docked) {
                            shape = RoundedCornerShape(12.dp)
                            clip = true
                            shadowElevation = with(density) { 12.dp.toPx() }
                        }
                    }
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            state.docked = false
                            state.scale = (state.scale * zoom).coerceIn(0.20f, 2.4f)
                            state.offset += pan

                            settleJob?.cancel()
                            settleJob = scope.launch {
                                delay(200)
                                val (targetScale, targetOffset) = dockTarget()
                                val nearBottomLeft =
                                    state.offset.x < -containerSize.width * 0.12f &&
                                        state.offset.y > containerSize.height * 0.14f
                                if (state.scale < DOCK_TRIGGER_SCALE || nearBottomLeft) {
                                    state.docked = true
                                    animateTo(targetScale, targetOffset)
                                }
                            }
                        }
                    }
            )
        }
    }
}
