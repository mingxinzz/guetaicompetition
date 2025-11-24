package com.example.miaicb

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@SuppressLint("UnrememberedMutableState")
@Composable
fun MapView(onClose: () -> Unit) {
    // 地图的缩放和偏移状态
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    // 地图的原始尺寸（3981x4609）
    val imageWidth = 720f
    val imageHeight = 834f

    // 计算地图的宽高比
    val aspectRatio = imageWidth / imageHeight

    // 限制缩放倍数（默认 1，最大 3）
    val minScale = 1f
    val maxScale = 5f

    // 限制拖动范围
    val maxOffsetX by derivedStateOf {
        // 当缩放倍数大于 1 时，允许拖动超出屏幕范围
        if (scale > 1f) (imageWidth * scale - imageWidth) else 0f
    }
    val maxOffsetY by derivedStateOf {
        // 当缩放倍数大于 1 时，允许拖动超出屏幕范围
        if (scale > 1f) (imageHeight * scale - imageHeight) else 0f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    // 更新缩放倍数，限制在 [minScale, maxScale] 范围内
                    scale = (scale * zoom).coerceIn(minScale, maxScale)

                    // 更新偏移量，限制在 [maxOffsetX, maxOffsetY] 范围内
                    offset = Offset(
                        x = (offset.x + pan.x).coerceIn(-maxOffsetX, maxOffsetX),
                        y = (offset.y + pan.y).coerceIn(-maxOffsetY, maxOffsetY)
                    )
                }
            }
    ) {
        // 地图图片
        Image(
            painter = painterResource(id = R.drawable.map), // 替换为你的地图资源
            contentDescription = "全屏地图",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                ),
            contentScale = ContentScale.Crop
        )

        // 关闭按钮
//        IconButton(
//            modifier = Modifier
//                .align(Alignment.TopEnd)
//                .padding(16.dp),
//            onClick = onClose
//        ) {
//            Icon(
//                painter = painterResource(id = R.drawable.close), // 替换为你的关闭图标
//                contentDescription = "关闭"
//            )
//        }

        // 地点详细信息（点击地图时显示）
        var showDetails by remember { mutableStateOf(false) }
        var selectedLocation by remember { mutableStateOf<Offset?>(null) }

//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .pointerInput(Unit) {
//                    detectTapGestures { tapOffset ->
//                        selectedLocation = tapOffset
//                        showDetails = true
//                    }
//                }
//        ) {
//            if (showDetails && selectedLocation != null) {
//                LocationDetailsCard(
//                    location = selectedLocation!!,
//                    onDismiss = { showDetails = false }
//                )
//            }
//        }
    }
}

@Composable
fun LocationDetailsCard(location: Offset, onDismiss: () -> Unit) {
    Card(
        modifier = Modifier
            .padding(16.dp)
            .offset(location.x.dp, location.y.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("地点详细信息", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text("这里是地点的详细信息，可以显示更多内容。")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onDismiss) {
                Text("关闭")
            }
        }
    }
}