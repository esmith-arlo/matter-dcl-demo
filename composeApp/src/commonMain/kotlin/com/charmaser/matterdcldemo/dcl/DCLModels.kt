package com.charmaser.matterdcldemo.dcl

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data models for the Matter Distributed Compliance Ledger (DCL) API
 * Based on https://on.dcl.csa-iot.org/dcl/
 */

// === Vendor Info Models ===

@Serializable
data class VendorInfoResponse(
    @SerialName("vendorInfo") val vendorInfo: VendorInfo? = null
)

@Serializable
data class VendorInfo(
    @SerialName("vendorID") val vendorId: Int,
    @SerialName("vendorName") val vendorName: String = "",
    @SerialName("companyLegalName") val companyLegalName: String = "",
    @SerialName("companyPreferredName") val companyPreferredName: String = "",
    @SerialName("vendorLandingPageURL") val vendorLandingPageUrl: String = "",
    @SerialName("creator") val creator: String = "",
    @SerialName("schemaVersion") val schemaVersion: Int = 0
)

// === Model Info Models ===

@Serializable
data class ModelInfoResponse(
    @SerialName("model") val model: ModelInfo? = null
)

@Serializable
data class ModelInfo(
    @SerialName("vid") val vendorId: Int,
    @SerialName("pid") val productId: Int,
    @SerialName("deviceTypeId") val deviceTypeId: Int = 0,
    @SerialName("productName") val productName: String = "",
    @SerialName("productLabel") val productLabel: String = "",
    @SerialName("partNumber") val partNumber: String = "",
    @SerialName("commissioningCustomFlow") val commissioningCustomFlow: Int = 0,
    @SerialName("commissioningCustomFlowUrl") val commissioningCustomFlowUrl: String = "",
    @SerialName("commissioningModeInitialStepsHint") val commissioningModeInitialStepsHint: Int = 0,
    @SerialName("commissioningModeInitialStepsInstruction") val commissioningModeInitialStepsInstruction: String = "",
    @SerialName("commissioningModeSecondaryStepsHint") val commissioningModeSecondaryStepsHint: Int = 0,
    @SerialName("commissioningModeSecondaryStepsInstruction") val commissioningModeSecondaryStepsInstruction: String = "",
    @SerialName("userManualUrl") val userManualUrl: String = "",
    @SerialName("supportUrl") val supportUrl: String = "",
    @SerialName("productUrl") val productUrl: String = "",
    @SerialName("lsfUrl") val lsfUrl: String = "",
    @SerialName("lsfRevision") val lsfRevision: Int = 0,
    @SerialName("creator") val creator: String = "",
    @SerialName("schemaVersion") val schemaVersion: Int = 0,
    @SerialName("managedAclExtensionRequestFlowUrl") val managedAclExtensionRequestFlowUrl: String = "",
    @SerialName("enhancedSetupFlowOptions") val enhancedSetupFlowOptions: Int = 0,
    @SerialName("enhancedSetupFlowTCUrl") val enhancedSetupFlowTCUrl: String = "",
    @SerialName("enhancedSetupFlowTCRevision") val enhancedSetupFlowTCRevision: Int = 0,
    @SerialName("enhancedSetupFlowTCDigest") val enhancedSetupFlowTCDigest: String = "",
    @SerialName("enhancedSetupFlowTCFileSize") val enhancedSetupFlowTCFileSize: Int = 0,
    @SerialName("maintenanceUrl") val maintenanceUrl: String = ""
)

// === Model Versions Models ===

@Serializable
data class ModelVersionsResponse(
    @SerialName("modelVersions") val modelVersions: ModelVersions? = null
)

@Serializable
data class ModelVersions(
    @SerialName("vid") val vendorId: Int,
    @SerialName("pid") val productId: Int,
    @SerialName("softwareVersions") val softwareVersions: List<Int> = emptyList()
)

// === Software Version Models ===

@Serializable
data class ModelVersionResponse(
    @SerialName("modelVersion") val modelVersion: ModelVersion? = null
)

@Serializable
data class ModelVersion(
    @SerialName("vid") val vendorId: Int,
    @SerialName("pid") val productId: Int,
    @SerialName("softwareVersion") val softwareVersion: Int,
    @SerialName("softwareVersionString") val softwareVersionString: String = "",
    @SerialName("cdVersionNumber") val cdVersionNumber: Int = 0,
    @SerialName("firmwareInformation") val firmwareInformation: String = "",
    @SerialName("softwareVersionValid") val softwareVersionValid: Boolean = true,
    @SerialName("otaUrl") val otaUrl: String = "",
    @SerialName("otaFileSize") val otaFileSize: Long = 0,
    @SerialName("otaChecksum") val otaChecksum: String = "",
    @SerialName("otaChecksumType") val otaChecksumType: Int = 0,
    @SerialName("minApplicableSoftwareVersion") val minApplicableSoftwareVersion: Int = 0,
    @SerialName("maxApplicableSoftwareVersion") val maxApplicableSoftwareVersion: Int = 0,
    @SerialName("releaseNotesUrl") val releaseNotesUrl: String = "",
    @SerialName("creator") val creator: String = "",
    @SerialName("schemaVersion") val schemaVersion: Int = 0
)

// === Compliance Info Models ===

@Serializable
data class ComplianceInfoResponse(
    @SerialName("complianceInfo") val complianceInfo: ComplianceInfo? = null
)

@Serializable
data class ComplianceInfo(
    @SerialName("vid") val vendorId: Int,
    @SerialName("pid") val productId: Int,
    @SerialName("softwareVersion") val softwareVersion: Int,
    @SerialName("certificationType") val certificationType: String = "",
    @SerialName("date") val date: String = "",
    @SerialName("reason") val reason: String = "",
    @SerialName("owner") val owner: String = "",
    @SerialName("history") val history: List<ComplianceHistoryItem> = emptyList(),
    @SerialName("CDCertificateId") val cdCertificateId: String = "",
    @SerialName("certificationRoute") val certificationRoute: String = "",
    @SerialName("programType") val programType: String = "",
    @SerialName("programTypeVersion") val programTypeVersion: String = "",
    @SerialName("compliantPlatformUsed") val compliantPlatformUsed: String = "",
    @SerialName("compliantPlatformVersion") val compliantPlatformVersion: String = "",
    @SerialName("transport") val transport: String = "",
    @SerialName("familyId") val familyId: String = "",
    @SerialName("supportedClusters") val supportedClusters: String = "",
    @SerialName("OSVersion") val osVersion: String = "",
    @SerialName("parentChild") val parentChild: String = "",
    @SerialName("certificationIdOfSoftwareComponent") val certificationIdOfSoftwareComponent: String = "",
    @SerialName("schemaVersion") val schemaVersion: Int = 0,
    @SerialName("cDCertificationStatus") val cdCertificationStatus: Int = 0
)

@Serializable
data class ComplianceHistoryItem(
    @SerialName("softwareVersionCertificationStatus") val softwareVersionCertificationStatus: Int = 0,
    @SerialName("date") val date: String = "",
    @SerialName("reason") val reason: String = "",
    @SerialName("CDCertificateId") val cdCertificateId: String = "",
    @SerialName("schemaVersion") val schemaVersion: Int = 0
)

// === Certified Model Response (for listing all certified models) ===

@Serializable
data class CertifiedModelResponse(
    @SerialName("certifiedModel") val certifiedModel: CertifiedModel? = null
)

@Serializable
data class CertifiedModel(
    @SerialName("vid") val vendorId: Int,
    @SerialName("pid") val productId: Int,
    @SerialName("softwareVersion") val softwareVersion: Int,
    @SerialName("certificationType") val certificationType: String = "",
    @SerialName("value") val value: Boolean = false
)

// === Device Type Models ===

@Serializable
data class DeviceTypeResponse(
    @SerialName("deviceType") val deviceType: DeviceType? = null
)

@Serializable
data class DeviceType(
    @SerialName("deviceTypeId") val deviceTypeId: Int,
    @SerialName("label") val label: String = ""
)

// === Aggregated Device Info (for UI display) ===

data class MatterDeviceInfo(
    val vendorId: Int,
    val productId: Int,
    val vendorInfo: VendorInfo? = null,
    val modelInfo: ModelInfo? = null,
    val modelVersions: ModelVersions? = null,
    val softwareVersions: List<ModelVersion> = emptyList(),
    val complianceInfoList: List<ComplianceInfo> = emptyList(),
    val isCertified: Boolean = false,
    val errors: List<String> = emptyList()
) {
    val vendorName: String get() = vendorInfo?.vendorName ?: "Unknown Vendor"
    val productName: String get() = modelInfo?.productName ?: "Unknown Product"
    val deviceTypeName: String get() = getDeviceTypeName(modelInfo?.deviceTypeId ?: 0)
    
    companion object {
        // Common Matter device type IDs
        private val deviceTypeNames = mapOf(
            0x0000 to "Unknown",
            0x000A to "Door Lock",
            0x000B to "Door Lock Controller",
            0x000E to "Aggregator",
            0x000F to "On/Off Light",
            0x0010 to "Dimmable Light",
            0x0011 to "Color Temperature Light",
            0x0012 to "Extended Color Light",
            0x0013 to "On/Off Plug-in Unit",
            0x0014 to "Dimmable Plug-in Unit",
            0x0015 to "Pump",
            0x0016 to "Pump Controller",
            0x0022 to "Root Node",
            0x0023 to "Power Source",
            0x0024 to "OTA Requestor",
            0x0025 to "OTA Provider",
            0x0027 to "Bridged Node",
            0x0028 to "Electrical Sensor",
            0x0029 to "Device Energy Management",
            0x0100 to "On/Off Light Switch",
            0x0101 to "Dimmer Switch",
            0x0103 to "Color Dimmer Switch",
            0x0104 to "Control Bridge",
            0x0105 to "Pump Controller",
            0x0106 to "Generic Switch",
            0x0107 to "Contact Sensor",
            0x0200 to "Window Covering",
            0x0201 to "Window Covering Controller",
            0x0202 to "Heating/Cooling Unit",
            0x0203 to "Thermostat",
            0x0204 to "Fan",
            0x0300 to "Basic Video Player",
            0x0302 to "Casting Video Player",
            0x0304 to "Speaker",
            0x0305 to "Content App",
            0x0306 to "Casting Video Client",
            0x0307 to "Video Remote Control",
            0x0500 to "Mode Select",
            0x0510 to "Air Quality Sensor",
            0x0840 to "Network Infrastructure Manager",
            0x0850 to "Thread Border Router",
            0x0F01 to "Refrigerator",
            0x0F02 to "Temperature Controlled Cabinet",
            0x0071 to "Room Air Conditioner",
            0x0072 to "Laundry Washer",
            0x0073 to "Laundry Dryer",
            0x0074 to "Dishwasher",
            0x0075 to "Smoke CO Alarm",
            0x0076 to "Air Purifier",
            0x0079 to "Robotic Vacuum Cleaner",
            0x007A to "Cook Surface",
            0x007B to "Cooktop",
            0x007C to "Microwave Oven",
            0x007D to "Extractor Hood",
            0x007E to "Oven",
            0x0790 to "Water Valve",
            0x0791 to "Water Freeze Detector",
            0x0792 to "Water Leak Detector",
            0x0793 to "Rain Sensor",
            0x0800 to "EVSE"
        )
        
        fun getDeviceTypeName(deviceTypeId: Int): String {
            return deviceTypeNames[deviceTypeId] ?: "Device Type: 0x${deviceTypeId.toString(16).uppercase()}"
        }
    }
}

// Certification status enumeration
enum class CertificationStatus(val value: Int) {
    PROVISIONAL(0),
    CERTIFIED(1),
    REVOKED(2);
    
    companion object {
        fun fromValue(value: Int): CertificationStatus? = entries.find { it.value == value }
    }
}
