package com.charmaser.matterdcldemo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.charmaser.matterdcldemo.dcl.DCLApiClient
import com.charmaser.matterdcldemo.dcl.MatterDeviceInfo
import com.charmaser.matterdcldemo.matter.MatterQRCodeParser
import com.charmaser.matterdcldemo.matter.MatterSetupPayload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ScanState {
    data object Idle : ScanState()
    data object Scanning : ScanState()
    data class Parsed(val payload: MatterSetupPayload) : ScanState()
    data object LoadingDeviceInfo : ScanState()
    data class DeviceInfoLoaded(
        val payload: MatterSetupPayload,
        val deviceInfo: MatterDeviceInfo
    ) : ScanState()
    data class Error(val message: String) : ScanState()
}

class MatterScannerViewModel : ViewModel() {
    
    private val dclClient = DCLApiClient()
    
    private val _scanState = MutableStateFlow<ScanState>(ScanState.Idle)
    val scanState: StateFlow<ScanState> = _scanState.asStateFlow()
    
    private val _scanHistory = MutableStateFlow<List<MatterSetupPayload>>(emptyList())
    val scanHistory: StateFlow<List<MatterSetupPayload>> = _scanHistory.asStateFlow()
    
    fun startScanning() {
        _scanState.value = ScanState.Scanning
    }
    
    fun stopScanning() {
        _scanState.value = ScanState.Idle
    }
    
    fun onQRCodeScanned(qrCode: String) {
        viewModelScope.launch {
            // First check if it's a Matter QR code
            if (!MatterQRCodeParser.isMatterQRCode(qrCode)) {
                _scanState.value = ScanState.Error("Not a Matter QR code. Expected format: MT:...")
                return@launch
            }
            
            // Parse the QR code
            val payload = MatterQRCodeParser.parse(qrCode)
            if (payload == null) {
                _scanState.value = ScanState.Error("Failed to parse Matter QR code")
                return@launch
            }
            
            // Update state to show parsed info
            _scanState.value = ScanState.Parsed(payload)
            
            // Add to history
            _scanHistory.value = listOf(payload) + _scanHistory.value.take(9)
            
            // Fetch device info from DCL
            _scanState.value = ScanState.LoadingDeviceInfo
            
            try {
                val deviceInfo = dclClient.getFullDeviceInfo(payload.vendorId, payload.productId)
                _scanState.value = ScanState.DeviceInfoLoaded(payload, deviceInfo)
            } catch (e: Exception) {
                _scanState.value = ScanState.Error("Failed to fetch device info: ${e.message}")
            }
        }
    }
    
    fun clearError() {
        _scanState.value = ScanState.Idle
    }
    
    fun resetToScanning() {
        _scanState.value = ScanState.Scanning
    }
    
    fun lookupDevice(vendorId: Int, productId: Int) {
        viewModelScope.launch {
            _scanState.value = ScanState.LoadingDeviceInfo
            try {
                val deviceInfo = dclClient.getFullDeviceInfo(vendorId, productId)
                // Create a minimal payload for display
                val payload = MatterSetupPayload(
                    version = 0,
                    vendorId = vendorId,
                    productId = productId,
                    commissioningFlow = com.charmaser.matterdcldemo.matter.CommissioningFlow.STANDARD,
                    rendezvousFlags = emptySet(),
                    discriminator = 0,
                    setupPinCode = 0,
                    rawCode = "Manual Lookup"
                )
                _scanState.value = ScanState.DeviceInfoLoaded(payload, deviceInfo)
            } catch (e: Exception) {
                _scanState.value = ScanState.Error("Failed to fetch device info: ${e.message}")
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        dclClient.close()
    }
}
