package com.charmaser.matterdcldemo.scanner

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Platform-specific QR code scanner interface
 */

data class QRScanResult(
    val rawValue: String,
    val isMatterCode: Boolean = false
)

/**
 * Expect declaration for platform-specific QR scanner composable
 */
@Composable
expect fun QRScannerView(
    modifier: Modifier = Modifier,
    onQRCodeScanned: (String) -> Unit,
    onError: (String) -> Unit
)

/**
 * Expect declaration for checking camera permission
 */
expect fun hasCameraPermission(): Boolean

/**
 * Expect declaration for requesting camera permission
 */
@Composable
expect fun RequestCameraPermission(
    onPermissionResult: (Boolean) -> Unit
)
