package com.charmaser.matterdcldemo.scanner

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.interop.UIKitView
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.CValue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCAction
import platform.AVFoundation.*
import platform.CoreGraphics.CGRect
import platform.Foundation.NSNotification
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSSelectorFromString
import platform.QuartzCore.CATransaction
import platform.QuartzCore.kCATransactionDisableActions
import platform.UIKit.UIDevice
import platform.UIKit.UIDeviceOrientation
import platform.UIKit.UIView
import platform.darwin.NSObject
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_async

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
@Composable
actual fun QRScannerView(
    modifier: Modifier,
    onQRCodeScanned: (String) -> Unit,
    onError: (String) -> Unit
) {
    var lastScannedCode by remember { mutableStateOf<String?>(null) }
    
    val scannerDelegate = remember {
        object : NSObject(), AVCaptureMetadataOutputObjectsDelegateProtocol {
            override fun captureOutput(
                output: AVCaptureOutput,
                didOutputMetadataObjects: List<*>,
                fromConnection: AVCaptureConnection
            ) {
                val metadataObject = didOutputMetadataObjects.firstOrNull() as? AVMetadataMachineReadableCodeObject
                val stringValue = metadataObject?.stringValue
                
                if (stringValue != null && stringValue != lastScannedCode) {
                    lastScannedCode = stringValue
                    dispatch_async(dispatch_get_main_queue()) {
                        onQRCodeScanned(stringValue)
                    }
                }
            }
        }
    }
    
    UIKitView(
        modifier = modifier.fillMaxSize(),
        factory = {
            val containerView = UIView()
            
            val captureSession = AVCaptureSession()
            
            val device = AVCaptureDevice.defaultDeviceWithMediaType(AVMediaTypeVideo)
            if (device == null) {
                dispatch_async(dispatch_get_main_queue()) {
                    onError("No camera device available")
                }
                return@UIKitView containerView
            }
            
            val input = try {
                AVCaptureDeviceInput.deviceInputWithDevice(device, null)
            } catch (e: Exception) {
                dispatch_async(dispatch_get_main_queue()) {
                    onError("Cannot access camera: ${e.message}")
                }
                return@UIKitView containerView
            }
            
            if (input != null && captureSession.canAddInput(input)) {
                captureSession.addInput(input)
            }
            
            val metadataOutput = AVCaptureMetadataOutput()
            if (captureSession.canAddOutput(metadataOutput)) {
                captureSession.addOutput(metadataOutput)
                metadataOutput.setMetadataObjectsDelegate(scannerDelegate, dispatch_get_main_queue())
                metadataOutput.metadataObjectTypes = listOf(AVMetadataObjectTypeQRCode)
            }
            
            val previewLayer = AVCaptureVideoPreviewLayer(session = captureSession)
            previewLayer.videoGravity = AVLayerVideoGravityResizeAspectFill
            containerView.layer.addSublayer(previewLayer)
            
            // Store references for cleanup and resizing
            containerView.tag = 1001L
            
            dispatch_async(dispatch_get_main_queue()) {
                captureSession.startRunning()
            }
            
            containerView
        },
        update = { view ->
            // Update preview layer frame when view size changes
            view.layer.sublayers?.filterIsInstance<AVCaptureVideoPreviewLayer>()?.firstOrNull()?.let { layer ->
                CATransaction.begin()
                CATransaction.setValue(true, kCATransactionDisableActions)
                layer.frame = view.bounds
                CATransaction.commit()
            }
        }
    )
}

actual fun hasCameraPermission(): Boolean {
    val status = AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)
    return status == AVAuthorizationStatusAuthorized
}

@Composable
actual fun RequestCameraPermission(
    onPermissionResult: (Boolean) -> Unit
) {
    LaunchedEffect(Unit) {
        val status = AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)
        when (status) {
            AVAuthorizationStatusAuthorized -> {
                onPermissionResult(true)
            }
            AVAuthorizationStatusNotDetermined -> {
                AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { granted ->
                    dispatch_async(dispatch_get_main_queue()) {
                        onPermissionResult(granted)
                    }
                }
            }
            else -> {
                onPermissionResult(false)
            }
        }
    }
}
