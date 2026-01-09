package com.charmaser.matterdcldemo.dcl

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

/**
 * Client for the Matter Distributed Compliance Ledger (DCL) REST API
 * API Documentation: https://zigbee-alliance.github.io/distributed-compliance-ledger/#/
 * Base URL: https://on.dcl.csa-iot.org/dcl/
 */
class DCLApiClient {
    
    companion object {
        private const val BASE_URL = "https://on.dcl.csa-iot.org/dcl"
    }
    
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }
    
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(this@DCLApiClient.json)
        }
    }
    
    /**
     * Get vendor information by Vendor ID
     * GET /dcl/vendorinfo/vendors/{vid}
     */
    suspend fun getVendorInfo(vendorId: Int): Result<VendorInfo> {
        return try {
            val response: VendorInfoResponse = client.get("$BASE_URL/vendorinfo/vendors/$vendorId").body()
            response.vendorInfo?.let { Result.success(it) } 
                ?: Result.failure(Exception("Vendor not found"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get model information by Vendor ID and Product ID
     * GET /dcl/model/models/{vid}/{pid}
     */
    suspend fun getModelInfo(vendorId: Int, productId: Int): Result<ModelInfo> {
        return try {
            val response: ModelInfoResponse = client.get("$BASE_URL/model/models/$vendorId/$productId").body()
            response.model?.let { Result.success(it) }
                ?: Result.failure(Exception("Model not found"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get model versions by Vendor ID and Product ID
     * GET /dcl/model/versions/{vid}/{pid}
     */
    suspend fun getModelVersions(vendorId: Int, productId: Int): Result<ModelVersions> {
        return try {
            val response: ModelVersionsResponse = client.get("$BASE_URL/model/versions/$vendorId/$productId").body()
            response.modelVersions?.let { Result.success(it) }
                ?: Result.failure(Exception("Model versions not found"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get specific software version details
     * GET /dcl/model/versions/{vid}/{pid}/{softwareVersion}
     */
    suspend fun getModelVersion(vendorId: Int, productId: Int, softwareVersion: Int): Result<ModelVersion> {
        return try {
            val response: ModelVersionResponse = client.get("$BASE_URL/model/versions/$vendorId/$productId/$softwareVersion").body()
            response.modelVersion?.let { Result.success(it) }
                ?: Result.failure(Exception("Software version not found"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get compliance information
     * GET /dcl/compliance/compliance-info/{vid}/{pid}/{softwareVersion}/{certificationType}
     */
    suspend fun getComplianceInfo(
        vendorId: Int, 
        productId: Int, 
        softwareVersion: Int, 
        certificationType: String = "matter"
    ): Result<ComplianceInfo> {
        return try {
            val response: ComplianceInfoResponse = client.get(
                "$BASE_URL/compliance/compliance-info/$vendorId/$productId/$softwareVersion/$certificationType"
            ).body()
            response.complianceInfo?.let { Result.success(it) }
                ?: Result.failure(Exception("Compliance info not found"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Check if a device is certified
     * GET /dcl/compliance/certified-models/{vid}/{pid}/{softwareVersion}/{certificationType}
     */
    suspend fun isCertified(
        vendorId: Int,
        productId: Int,
        softwareVersion: Int,
        certificationType: String = "matter"
    ): Result<Boolean> {
        return try {
            val response: CertifiedModelResponse = client.get(
                "$BASE_URL/compliance/certified-models/$vendorId/$productId/$softwareVersion/$certificationType"
            ).body()
            Result.success(response.certifiedModel?.value ?: false)
        } catch (e: Exception) {
            Result.success(false) // Not found means not certified
        }
    }
    
    /**
     * Fetch all available information about a Matter device
     */
    suspend fun getFullDeviceInfo(vendorId: Int, productId: Int): MatterDeviceInfo {
        val errors = mutableListOf<String>()
        
        // Fetch vendor info
        val vendorInfo = getVendorInfo(vendorId).getOrElse { 
            errors.add("Vendor info: ${it.message}")
            null 
        }
        
        // Fetch model info
        val modelInfo = getModelInfo(vendorId, productId).getOrElse { 
            errors.add("Model info: ${it.message}")
            null 
        }
        
        // Fetch model versions
        val modelVersions = getModelVersions(vendorId, productId).getOrElse { 
            errors.add("Model versions: ${it.message}")
            null 
        }
        
        // Fetch details for each software version
        val softwareVersionDetails = mutableListOf<ModelVersion>()
        val complianceInfoList = mutableListOf<ComplianceInfo>()
        var isCertified = false
        
        modelVersions?.softwareVersions?.forEach { version ->
            getModelVersion(vendorId, productId, version).getOrNull()?.let {
                softwareVersionDetails.add(it)
            }
            
            // Check compliance for each version
            getComplianceInfo(vendorId, productId, version).getOrNull()?.let {
                complianceInfoList.add(it)
                if (it.cdCertificationStatus == CertificationStatus.CERTIFIED.value) {
                    isCertified = true
                }
            }
            
            // Also check zigbee certification type
            getComplianceInfo(vendorId, productId, version, "zigbee").getOrNull()?.let {
                complianceInfoList.add(it)
            }
        }
        
        return MatterDeviceInfo(
            vendorId = vendorId,
            productId = productId,
            vendorInfo = vendorInfo,
            modelInfo = modelInfo,
            modelVersions = modelVersions,
            softwareVersions = softwareVersionDetails,
            complianceInfoList = complianceInfoList,
            isCertified = isCertified,
            errors = errors
        )
    }
    
    fun close() {
        client.close()
    }
}
