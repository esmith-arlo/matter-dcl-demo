package com.charmaser.matterdcldemo.matter

/**
 * Matter QR Code Parser
 * 
 * Matter QR codes use the format: MT:<base38-encoded-payload>
 * The payload contains commissioning information including Vendor ID and Product ID.
 * 
 * Based on Matter specification for QR Code setup payloads.
 */

data class MatterSetupPayload(
    val version: Int,
    val vendorId: Int,
    val productId: Int,
    val commissioningFlow: CommissioningFlow,
    val rendezvousFlags: Set<RendezvousFlag>,
    val discriminator: Int,
    val setupPinCode: Long,
    val rawCode: String
) {
    val vendorIdHex: String get() = "0x${vendorId.toString(16).uppercase().padStart(4, '0')}"
    val productIdHex: String get() = "0x${productId.toString(16).uppercase().padStart(4, '0')}"
}

enum class CommissioningFlow(val value: Int) {
    STANDARD(0),
    USER_ACTION_REQUIRED(1),
    CUSTOM(2);
    
    companion object {
        fun fromValue(value: Int): CommissioningFlow = 
            entries.find { it.value == value } ?: STANDARD
    }
}

enum class RendezvousFlag(val bit: Int) {
    NONE(0),
    SOFT_AP(1),
    BLE(2),
    ON_NETWORK(4);
    
    companion object {
        fun fromBitmask(bitmask: Int): Set<RendezvousFlag> {
            return entries.filter { it.bit != 0 && (bitmask and it.bit) != 0 }.toSet()
        }
    }
}

object MatterQRCodeParser {
    
    private const val MATTER_PREFIX = "MT:"
    
    // Base38 character set used by Matter
    private const val BASE38_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-."
    
    // Bit field positions and sizes in the TLV payload
    private const val VERSION_BITS = 3
    private const val VENDOR_ID_BITS = 16
    private const val PRODUCT_ID_BITS = 16
    private const val COMMISSIONING_FLOW_BITS = 2
    private const val RENDEZVOUS_FLAGS_BITS = 8
    private const val DISCRIMINATOR_BITS = 12
    private const val SETUP_PIN_CODE_BITS = 27
    
    /**
     * Parse a Matter QR code string into a MatterSetupPayload
     * @param qrCode The QR code content (e.g., "MT:Y3.13OTB00KA0648G00")
     * @return MatterSetupPayload if parsing succeeds, null otherwise
     */
    fun parse(qrCode: String): MatterSetupPayload? {
        val trimmed = qrCode.trim().uppercase()
        
        if (!trimmed.startsWith(MATTER_PREFIX)) {
            return null
        }
        
        val base38Data = trimmed.substring(MATTER_PREFIX.length)
        
        return try {
            val bytes = decodeBase38(base38Data)
            parsePayload(bytes, qrCode)
        } catch (e: Exception) {
            println("Error parsing Matter QR code: ${e.message}")
            null
        }
    }
    
    /**
     * Check if a string looks like a Matter QR code
     */
    fun isMatterQRCode(code: String): Boolean {
        return code.trim().uppercase().startsWith(MATTER_PREFIX)
    }
    
    private fun decodeBase38(encoded: String): ByteArray {
        val result = mutableListOf<Byte>()
        var i = 0
        
        while (i < encoded.length) {
            // Process characters in groups to decode base38
            val remaining = encoded.length - i
            
            when {
                remaining >= 5 -> {
                    // 5 characters = 3 bytes
                    val value = decodeBase38Chunk(encoded.substring(i, i + 5), 5)
                    result.add((value and 0xFF).toByte())
                    result.add(((value shr 8) and 0xFF).toByte())
                    result.add(((value shr 16) and 0xFF).toByte())
                    i += 5
                }
                remaining >= 3 -> {
                    // 3 characters = 2 bytes
                    val value = decodeBase38Chunk(encoded.substring(i, i + 3), 3)
                    result.add((value and 0xFF).toByte())
                    result.add(((value shr 8) and 0xFF).toByte())
                    i += 3
                }
                remaining >= 2 -> {
                    // 2 characters = 1 byte
                    val value = decodeBase38Chunk(encoded.substring(i, i + 2), 2)
                    result.add((value and 0xFF).toByte())
                    i += 2
                }
                else -> {
                    i++
                }
            }
        }
        
        return result.toByteArray()
    }
    
    private fun decodeBase38Chunk(chunk: String, length: Int): Long {
        var value = 0L
        var multiplier = 1L
        
        for (c in chunk) {
            val index = BASE38_CHARS.indexOf(c)
            if (index < 0) {
                throw IllegalArgumentException("Invalid base38 character: $c")
            }
            value += index * multiplier
            multiplier *= 38
        }
        
        return value
    }
    
    private fun parsePayload(bytes: ByteArray, rawCode: String): MatterSetupPayload {
        // Create a bit reader to extract fields
        val reader = BitReader(bytes)
        
        // Extract fields according to Matter spec
        val version = reader.readBits(VERSION_BITS)
        val vendorId = reader.readBits(VENDOR_ID_BITS)
        val productId = reader.readBits(PRODUCT_ID_BITS)
        val commissioningFlow = reader.readBits(COMMISSIONING_FLOW_BITS)
        val rendezvousFlags = reader.readBits(RENDEZVOUS_FLAGS_BITS)
        val discriminator = reader.readBits(DISCRIMINATOR_BITS)
        val setupPinCode = reader.readBitsLong(SETUP_PIN_CODE_BITS)
        
        return MatterSetupPayload(
            version = version,
            vendorId = vendorId,
            productId = productId,
            commissioningFlow = CommissioningFlow.fromValue(commissioningFlow),
            rendezvousFlags = RendezvousFlag.fromBitmask(rendezvousFlags),
            discriminator = discriminator,
            setupPinCode = setupPinCode,
            rawCode = rawCode
        )
    }
    
    /**
     * Helper class to read bits from a byte array
     */
    private class BitReader(private val bytes: ByteArray) {
        private var bitPosition = 0
        
        fun readBits(numBits: Int): Int {
            var result = 0
            for (i in 0 until numBits) {
                val byteIndex = bitPosition / 8
                val bitIndex = bitPosition % 8
                
                if (byteIndex < bytes.size) {
                    val bit = (bytes[byteIndex].toInt() shr bitIndex) and 1
                    result = result or (bit shl i)
                }
                bitPosition++
            }
            return result
        }
        
        fun readBitsLong(numBits: Int): Long {
            var result = 0L
            for (i in 0 until numBits) {
                val byteIndex = bitPosition / 8
                val bitIndex = bitPosition % 8
                
                if (byteIndex < bytes.size) {
                    val bit = ((bytes[byteIndex].toInt() shr bitIndex) and 1).toLong()
                    result = result or (bit shl i)
                }
                bitPosition++
            }
            return result
        }
    }
}
