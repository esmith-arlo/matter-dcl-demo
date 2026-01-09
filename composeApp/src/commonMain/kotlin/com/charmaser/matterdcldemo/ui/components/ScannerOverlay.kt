package com.charmaser.matterdcldemo.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.charmaser.matterdcldemo.ui.theme.AppColors

@Composable
fun ScannerOverlay(
    modifier: Modifier = Modifier,
    scanAreaSize: Dp = 280.dp,
    cornerLength: Dp = 40.dp,
    cornerStroke: Dp = 4.dp
) {
    // Animated scan line
    val infiniteTransition = rememberInfiniteTransition(label = "scanLine")
    val scanLineProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLineProgress"
    )
    
    // Pulsing corner animation
    val cornerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cornerAlpha"
    )
    
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Dark overlay with cutout
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scanAreaSizePx = scanAreaSize.toPx()
            val centerX = size.width / 2
            val centerY = size.height / 2
            val left = centerX - scanAreaSizePx / 2
            val top = centerY - scanAreaSizePx / 2
            
            // Draw semi-transparent overlay
            drawRect(
                color = Color.Black.copy(alpha = 0.7f),
                size = size
            )
            
            // Cut out the scan area with rounded corners
            drawRoundRect(
                color = Color.Transparent,
                topLeft = Offset(left, top),
                size = Size(scanAreaSizePx, scanAreaSizePx),
                cornerRadius = CornerRadius(24.dp.toPx()),
                blendMode = BlendMode.Clear
            )
        }
        
        // Scan frame with animated corners
        Canvas(
            modifier = Modifier.size(scanAreaSize)
        ) {
            val cornerLengthPx = cornerLength.toPx()
            val strokeWidth = cornerStroke.toPx()
            val cornerRadius = 24.dp.toPx()
            
            val frameColor = AppColors.scannerFrame.copy(alpha = cornerAlpha)
            
            // Top-left corner
            drawCorner(
                color = frameColor,
                startX = 0f,
                startY = cornerRadius,
                cornerLength = cornerLengthPx,
                strokeWidth = strokeWidth,
                cornerRadius = cornerRadius,
                isTopLeft = true
            )
            
            // Top-right corner
            drawCorner(
                color = frameColor,
                startX = size.width,
                startY = cornerRadius,
                cornerLength = cornerLengthPx,
                strokeWidth = strokeWidth,
                cornerRadius = cornerRadius,
                isTopRight = true
            )
            
            // Bottom-left corner
            drawCorner(
                color = frameColor,
                startX = 0f,
                startY = size.height - cornerRadius,
                cornerLength = cornerLengthPx,
                strokeWidth = strokeWidth,
                cornerRadius = cornerRadius,
                isBottomLeft = true
            )
            
            // Bottom-right corner
            drawCorner(
                color = frameColor,
                startX = size.width,
                startY = size.height - cornerRadius,
                cornerLength = cornerLengthPx,
                strokeWidth = strokeWidth,
                cornerRadius = cornerRadius,
                isBottomRight = true
            )
            
            // Animated scan line
            val scanLineY = cornerRadius + (size.height - 2 * cornerRadius) * scanLineProgress
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        AppColors.matterTeal.copy(alpha = 0.8f),
                        AppColors.matterTeal,
                        AppColors.matterTeal.copy(alpha = 0.8f),
                        Color.Transparent
                    )
                ),
                start = Offset(cornerRadius, scanLineY),
                end = Offset(size.width - cornerRadius, scanLineY),
                strokeWidth = 3.dp.toPx()
            )
        }
        
        // Instructions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 120.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.Black.copy(alpha = 0.6f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Scan Matter Device QR Code",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Position the QR code within the frame",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        
        // Matter logo/text at top
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 80.dp),
            shape = RoundedCornerShape(8.dp),
            color = AppColors.matterTeal.copy(alpha = 0.15f)
        ) {
            Text(
                text = "⚡ MATTER DCL SCANNER",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                color = AppColors.matterTeal,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCorner(
    color: Color,
    startX: Float,
    startY: Float,
    cornerLength: Float,
    strokeWidth: Float,
    cornerRadius: Float,
    isTopLeft: Boolean = false,
    isTopRight: Boolean = false,
    isBottomLeft: Boolean = false,
    isBottomRight: Boolean = false
) {
    val path = Path()
    
    when {
        isTopLeft -> {
            path.moveTo(startX, startY + cornerLength - cornerRadius)
            path.lineTo(startX, startY)
            path.arcTo(
                rect = Rect(startX, startY - cornerRadius, startX + 2 * cornerRadius, startY + cornerRadius),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
            path.lineTo(startX + cornerLength, 0f)
        }
        isTopRight -> {
            path.moveTo(startX - cornerLength, 0f)
            path.lineTo(startX - cornerRadius, 0f)
            path.arcTo(
                rect = Rect(startX - 2 * cornerRadius, startY - cornerRadius, startX, startY + cornerRadius),
                startAngleDegrees = 270f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
            path.lineTo(startX, startY + cornerLength - cornerRadius)
        }
        isBottomLeft -> {
            path.moveTo(startX, startY - cornerLength + cornerRadius)
            path.lineTo(startX, startY)
            path.arcTo(
                rect = Rect(startX, startY - cornerRadius, startX + 2 * cornerRadius, startY + cornerRadius),
                startAngleDegrees = 180f,
                sweepAngleDegrees = -90f,
                forceMoveTo = false
            )
            path.lineTo(startX + cornerLength, size.height)
        }
        isBottomRight -> {
            path.moveTo(startX - cornerLength, size.height)
            path.lineTo(startX - cornerRadius, size.height)
            path.arcTo(
                rect = Rect(startX - 2 * cornerRadius, startY - cornerRadius, startX, startY + cornerRadius),
                startAngleDegrees = 90f,
                sweepAngleDegrees = -90f,
                forceMoveTo = false
            )
            path.lineTo(startX, startY - cornerLength + cornerRadius)
        }
    }
    
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    )
}
