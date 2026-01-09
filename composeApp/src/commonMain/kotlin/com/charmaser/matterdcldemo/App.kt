package com.charmaser.matterdcldemo

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.charmaser.matterdcldemo.scanner.QRScannerView
import com.charmaser.matterdcldemo.scanner.RequestCameraPermission
import com.charmaser.matterdcldemo.ui.components.DeviceInfoDisplay
import com.charmaser.matterdcldemo.ui.components.ScannerOverlay
import com.charmaser.matterdcldemo.ui.theme.AppColors
import com.charmaser.matterdcldemo.ui.theme.MatterDCLTheme
import com.charmaser.matterdcldemo.viewmodel.MatterScannerViewModel
import com.charmaser.matterdcldemo.viewmodel.ScanState
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    MatterDCLTheme {
        val viewModel: MatterScannerViewModel = viewModel { MatterScannerViewModel() }
        val scanState by viewModel.scanState.collectAsState()
        
        var cameraPermissionGranted by remember { mutableStateOf(false) }
        var showManualEntry by remember { mutableStateOf(false) }
        
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (val state = scanState) {
                is ScanState.Idle -> {
                    if (cameraPermissionGranted) {
                        // Ready to scan, show start screen
                        StartScreen(
                            onStartScan = { viewModel.startScanning() },
                            onManualEntry = { showManualEntry = true }
                        )
                    } else {
                        // Request permission
                        RequestCameraPermission { granted ->
                            cameraPermissionGranted = granted
                            if (granted) {
                                viewModel.startScanning()
                            }
                        }
                        PermissionRequestScreen()
                    }
                }
                
                is ScanState.Scanning -> {
                    if (cameraPermissionGranted) {
                        ScannerScreen(
                            onQRCodeScanned = { viewModel.onQRCodeScanned(it) },
                            onError = { /* Handle error */ },
                            onManualEntry = { showManualEntry = true }
                        )
                    }
                }
                
                is ScanState.Parsed -> {
                    DeviceInfoDisplay(
                        payload = state.payload,
                        deviceInfo = null,
                        isLoading = true,
                        onScanAgain = { viewModel.resetToScanning() }
                    )
                }
                
                is ScanState.LoadingDeviceInfo -> {
                    LoadingScreen()
                }
                
                is ScanState.DeviceInfoLoaded -> {
                    DeviceInfoDisplay(
                        payload = state.payload,
                        deviceInfo = state.deviceInfo,
                        isLoading = false,
                        onScanAgain = { viewModel.resetToScanning() }
                    )
                }
                
                is ScanState.Error -> {
                    ErrorScreen(
                        message = state.message,
                        onRetry = { viewModel.resetToScanning() }
                    )
                }
            }
            
            // Manual entry dialog
            if (showManualEntry) {
                ManualEntryDialog(
                    onDismiss = { showManualEntry = false },
                    onLookup = { vid, pid ->
                        showManualEntry = false
                        viewModel.lookupDevice(vid, pid)
                    }
                )
            }
        }
    }
}

@Composable
private fun StartScreen(
    onStartScan: () -> Unit,
    onManualEntry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        AppColors.matterTeal.copy(alpha = 0.1f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            // App icon/logo area
            Surface(
                modifier = Modifier.size(120.dp),
                shape = RoundedCornerShape(32.dp),
                color = AppColors.matterTeal.copy(alpha = 0.15f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "⚡",
                        fontSize = 56.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Matter DCL Scanner",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Text(
                text = "Scan Matter device QR codes to lookup\ndevice information from the DCL",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onStartScan,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.matterTeal
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    "📷 Start Scanning",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            OutlinedButton(
                onClick = onManualEntry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = AppColors.matterTeal
                )
            ) {
                Text(
                    "⌨️ Manual Entry",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // DCL info
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Powered by Matter DCL",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "on.dcl.csa-iot.org",
                        style = MaterialTheme.typography.bodySmall,
                        color = AppColors.matterBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun ScannerScreen(
    onQRCodeScanned: (String) -> Unit,
    onError: (String) -> Unit,
    onManualEntry: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Camera preview
        QRScannerView(
            modifier = Modifier.fillMaxSize(),
            onQRCodeScanned = onQRCodeScanned,
            onError = onError
        )
        
        // Overlay with scan frame
        ScannerOverlay()
        
        // Manual entry button at bottom
        TextButton(
            onClick = onManualEntry,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
        ) {
            Text(
                "Enter VID/PID manually",
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun PermissionRequestScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            CircularProgressIndicator(color = AppColors.matterTeal)
            Text(
                text = "Requesting camera permission...",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Animated loading indicator
            val infiniteTransition = rememberInfiniteTransition(label = "loading")
            val scale by infiniteTransition.animateFloat(
                initialValue = 0.8f,
                targetValue = 1.2f,
                animationSpec = infiniteRepeatable(
                    animation = tween(800, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "scale"
            )
            
            Surface(
                modifier = Modifier.size((80 * scale).dp),
                shape = RoundedCornerShape(24.dp),
                color = AppColors.matterTeal.copy(alpha = 0.15f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "🔍",
                        fontSize = (36 * scale).sp
                    )
                }
            }
            
            Text(
                text = "Querying Matter DCL...",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Text(
                text = "Fetching device information",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ErrorScreen(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Surface(
                modifier = Modifier.size(80.dp),
                shape = RoundedCornerShape(24.dp),
                color = AppColors.error.copy(alpha = 0.15f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "⚠️",
                        fontSize = 36.sp
                    )
                }
            }
            
            Text(
                text = "Oops!",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.matterTeal
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Try Again")
            }
        }
    }
}

@Composable
private fun ManualEntryDialog(
    onDismiss: () -> Unit,
    onLookup: (vendorId: Int, productId: Int) -> Unit
) {
    var vendorIdText by remember { mutableStateOf("") }
    var productIdText by remember { mutableStateOf("") }
    var vendorIdError by remember { mutableStateOf<String?>(null) }
    var productIdError by remember { mutableStateOf<String?>(null) }
    val keyboardController = LocalSoftwareKeyboardController.current
    
    fun parseHexOrDecimal(text: String): Int? {
        val trimmed = text.trim()
        return try {
            when {
                trimmed.startsWith("0x", ignoreCase = true) -> 
                    trimmed.substring(2).toInt(16)
                trimmed.startsWith("0X", ignoreCase = true) -> 
                    trimmed.substring(2).toInt(16)
                else -> trimmed.toInt()
            }
        } catch (e: NumberFormatException) {
            null
        }
    }
    
    fun validate(): Boolean {
        var valid = true
        
        val vid = parseHexOrDecimal(vendorIdText)
        if (vid == null || vid <= 0 || vid > 0xFFFF) {
            vendorIdError = "Enter valid VID (1-65535 or 0x0001-0xFFFF)"
            valid = false
        } else {
            vendorIdError = null
        }
        
        val pid = parseHexOrDecimal(productIdText)
        if (pid == null || pid <= 0 || pid > 0xFFFF) {
            productIdError = "Enter valid PID (1-65535 or 0x0001-0xFFFF)"
            valid = false
        } else {
            productIdError = null
        }
        
        return valid
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Manual Device Lookup",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Enter the Vendor ID and Product ID to lookup device information from the Matter DCL.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                OutlinedTextField(
                    value = vendorIdText,
                    onValueChange = { 
                        vendorIdText = it
                        vendorIdError = null
                    },
                    label = { Text("Vendor ID (VID)") },
                    placeholder = { Text("e.g., 4996 or 0x1384") },
                    isError = vendorIdError != null,
                    supportingText = vendorIdError?.let { { Text(it) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = productIdText,
                    onValueChange = { 
                        productIdText = it
                        productIdError = null
                    },
                    label = { Text("Product ID (PID)") },
                    placeholder = { Text("e.g., 32769 or 0x8001") },
                    isError = productIdError != null,
                    supportingText = productIdError?.let { { Text(it) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboardController?.hide()
                            if (validate()) {
                                onLookup(
                                    parseHexOrDecimal(vendorIdText)!!,
                                    parseHexOrDecimal(productIdText)!!
                                )
                            }
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (validate()) {
                        onLookup(
                            parseHexOrDecimal(vendorIdText)!!,
                            parseHexOrDecimal(productIdText)!!
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.matterTeal
                )
            ) {
                Text("Lookup")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
