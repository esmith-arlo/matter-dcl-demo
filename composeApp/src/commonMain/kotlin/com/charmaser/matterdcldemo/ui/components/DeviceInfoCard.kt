package com.charmaser.matterdcldemo.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.charmaser.matterdcldemo.dcl.MatterDeviceInfo
import com.charmaser.matterdcldemo.matter.MatterSetupPayload
import com.charmaser.matterdcldemo.ui.theme.AppColors

@Composable
fun DeviceInfoDisplay(
    payload: MatterSetupPayload,
    deviceInfo: MatterDeviceInfo?,
    isLoading: Boolean,
    onScanAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header with certification badge
        DeviceHeader(
            vendorName = deviceInfo?.vendorName ?: "Loading...",
            productName = deviceInfo?.productName ?: "Loading...",
            isCertified = deviceInfo?.isCertified ?: false,
            deviceType = deviceInfo?.deviceTypeName ?: ""
        )
        
        // QR Code Info Card
        QRCodeInfoCard(payload = payload)
        
        if (isLoading) {
            LoadingCard()
        } else if (deviceInfo != null) {
            // Vendor Information
            deviceInfo.vendorInfo?.let { vendor ->
                InfoCard(
                    title = "🏢 Vendor Information",
                    items = listOfNotNull(
                        "Vendor Name" to vendor.vendorName.takeIf { it.isNotEmpty() },
                        "Legal Name" to vendor.companyLegalName.takeIf { it.isNotEmpty() },
                        "Preferred Name" to vendor.companyPreferredName.takeIf { it.isNotEmpty() },
                        "Vendor ID" to "0x${vendor.vendorId.toString(16).uppercase().padStart(4, '0')} (${vendor.vendorId})",
                        "Website" to vendor.vendorLandingPageUrl.takeIf { it.isNotEmpty() }
                    ).toMap()
                )
            }
            
            // Model Information
            deviceInfo.modelInfo?.let { model ->
                InfoCard(
                    title = "📱 Product Information",
                    items = listOfNotNull(
                        "Product Name" to model.productName.takeIf { it.isNotEmpty() },
                        "Product Label" to model.productLabel.takeIf { it.isNotEmpty() },
                        "Part Number" to model.partNumber.takeIf { it.isNotEmpty() },
                        "Device Type" to deviceInfo.deviceTypeName,
                        "Product URL" to model.productUrl.takeIf { it.isNotEmpty() },
                        "Support URL" to model.supportUrl.takeIf { it.isNotEmpty() },
                        "User Manual" to model.userManualUrl.takeIf { it.isNotEmpty() }
                    ).toMap()
                )
            }
            
            // Software Versions
            if (deviceInfo.softwareVersions.isNotEmpty()) {
                InfoCard(
                    title = "🔧 Software Versions",
                    items = deviceInfo.softwareVersions.associate { version ->
                        "v${version.softwareVersionString.ifEmpty { version.softwareVersion.toString() }}" to 
                            buildString {
                                append("Version: ${version.softwareVersion}")
                                if (version.otaUrl.isNotEmpty()) append(" • OTA Available")
                                if (version.releaseNotesUrl.isNotEmpty()) append(" • Release Notes")
                            }
                    }
                )
            }
            
            // Compliance Information
            if (deviceInfo.complianceInfoList.isNotEmpty()) {
                ComplianceCard(complianceList = deviceInfo.complianceInfoList)
            }
            
            // Errors (if any)
            if (deviceInfo.errors.isNotEmpty()) {
                ErrorCard(errors = deviceInfo.errors)
            }
        }
        
        // Scan Again Button
        Button(
            onClick = onScanAgain,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.matterTeal
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                "Scan Another Device",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun DeviceHeader(
    vendorName: String,
    productName: String,
    isCertified: Boolean,
    deviceType: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            AppColors.matterTeal.copy(alpha = 0.15f),
                            AppColors.matterBlue.copy(alpha = 0.1f)
                        )
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = productName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "by $vendorName",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    // Certification Badge
                    CertificationBadge(isCertified = isCertified)
                }
                
                if (deviceType.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AppColors.matterBlue.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = deviceType,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = AppColors.matterBlue
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CertificationBadge(isCertified: Boolean) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isCertified) AppColors.success.copy(alpha = 0.15f) 
                else AppColors.warning.copy(alpha = 0.15f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isCertified) AppColors.success else AppColors.warning)
            )
            Text(
                text = if (isCertified) "Certified" else "Uncertified",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isCertified) AppColors.success else AppColors.warning
            )
        }
    }
}

@Composable
private fun QRCodeInfoCard(payload: MatterSetupPayload) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "📷 QR Code Data",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            // Raw QR code in monospace
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = payload.rawCode,
                    modifier = Modifier.padding(12.dp),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Parsed fields
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoChip(
                    label = "Vendor ID",
                    value = payload.vendorIdHex,
                    modifier = Modifier.weight(1f)
                )
                InfoChip(
                    label = "Product ID",
                    value = payload.productIdHex,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoChip(
                    label = "Discriminator",
                    value = payload.discriminator.toString(),
                    modifier = Modifier.weight(1f)
                )
                InfoChip(
                    label = "Version",
                    value = "v${payload.version}",
                    modifier = Modifier.weight(1f)
                )
            }
            
            // Commissioning flow
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Commissioning",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = payload.commissioningFlow.name.replace("_", " "),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    if (payload.rendezvousFlags.isNotEmpty()) {
                        Text(
                            text = "Methods: ${payload.rendezvousFlags.joinToString(", ") { it.name }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun InfoCard(
    title: String,
    items: Map<String, String?>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            items.forEach { (key, value) ->
                if (value != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = key,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(0.4f)
                        )
                        Text(
                            text = value,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(0.6f)
                        )
                    }
                    if (key != items.keys.last()) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComplianceCard(
    complianceList: List<com.charmaser.matterdcldemo.dcl.ComplianceInfo>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "✅ Compliance & Certification",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            complianceList.forEach { compliance ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = AppColors.success.copy(alpha = 0.1f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        AppColors.success.copy(alpha = 0.3f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = compliance.certificationType.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.success
                            )
                            Text(
                                text = "SW v${compliance.softwareVersion}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (compliance.cdCertificateId.isNotEmpty()) {
                            Text(
                                text = "Certificate: ${compliance.cdCertificateId}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        if (compliance.date.isNotEmpty()) {
                            Text(
                                text = "Date: ${compliance.date}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (compliance.programType.isNotEmpty()) {
                            Text(
                                text = "Program: ${compliance.programType}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(
                    color = AppColors.matterTeal
                )
                Text(
                    text = "Querying Matter DCL...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ErrorCard(errors: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = AppColors.warning.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "⚠️ Some information unavailable",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.warning
            )
            errors.forEach { error ->
                Text(
                    text = "• $error",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
