# Matter DCL Scanner

A Kotlin Multiplatform (KMP) app that scans Matter device QR codes and queries the [Matter Distributed Compliance Ledger (DCL)](https://zigbee-alliance.github.io/distributed-compliance-ledger/#/) to display comprehensive device information.

## Features

- 📷 **QR Code Scanning** - Scan Matter device QR codes using device camera
- 🔍 **DCL Integration** - Automatic lookup of device information from the Matter DCL
- 📱 **Cross-Platform** - Runs on both Android and iOS
- ⌨️ **Manual Entry** - Optionally enter Vendor ID and Product ID manually
- 🎨 **Modern UI** - Beautiful Material 3 design with Matter-inspired theming

## What Information is Retrieved?

When you scan a Matter QR code, the app extracts:

### From the QR Code (Setup Payload):
- Vendor ID (VID)
- Product ID (PID)
- Discriminator
- Setup PIN Code
- Commissioning Flow
- Rendezvous Flags (BLE, Wi-Fi, On-Network)

### From the DCL API:
- **Vendor Information**: Company name, legal name, website
- **Product Information**: Product name, label, part number, device type
- **Software Versions**: All registered firmware versions with OTA URLs
- **Compliance/Certification**: Matter certification status, certificate IDs, dates

## Matter QR Code Format

Matter QR codes use the format `MT:<base38-encoded-payload>` and contain commissioning information per the Matter specification.

Example: `MT:Y3.13OTB00KA0648G00`

## DCL API

This app queries the Matter DCL REST API at:
```
https://on.dcl.csa-iot.org/dcl/
```

### Endpoints Used:
- `/vendorinfo/vendors/{vid}` - Vendor information
- `/model/models/{vid}/{pid}` - Model/product information  
- `/model/versions/{vid}/{pid}` - Software version list
- `/model/versions/{vid}/{pid}/{version}` - Software version details
- `/compliance/compliance-info/{vid}/{pid}/{version}/{certType}` - Certification info

## Project Structure

```
composeApp/
├── src/
│   ├── commonMain/kotlin/com/charmaser/matterdcldemo/
│   │   ├── App.kt                    # Main app UI
│   │   ├── dcl/
│   │   │   ├── DCLApiClient.kt       # HTTP client for DCL API
│   │   │   └── DCLModels.kt          # Data models for API responses
│   │   ├── matter/
│   │   │   └── MatterQRCodeParser.kt # Base38 decoder & payload parser
│   │   ├── scanner/
│   │   │   └── QRScanner.kt          # Platform expect declarations
│   │   ├── ui/
│   │   │   ├── components/           # UI components
│   │   │   └── theme/                # App theming
│   │   └── viewmodel/
│   │       └── MatterScannerViewModel.kt
│   ├── androidMain/                   # Android-specific code
│   │   └── scanner/QRScanner.android.kt  # CameraX + ML Kit
│   └── iosMain/                       # iOS-specific code
│       └── scanner/QRScanner.ios.kt   # AVFoundation
└── build.gradle.kts
```

## Dependencies

### Common
- **Ktor** - HTTP client for API calls
- **Kotlinx Serialization** - JSON parsing
- **Compose Multiplatform** - UI framework
- **Lifecycle ViewModel** - State management

### Android
- **CameraX** - Camera preview and capture
- **ML Kit Barcode Scanning** - QR code detection

### iOS
- **AVFoundation** - Camera and barcode scanning

## Building

### Android
```bash
./gradlew :composeApp:assembleDebug
```

### iOS
Open `iosApp/iosApp.xcodeproj` in Xcode and build, or:
```bash
./gradlew :composeApp:iosSimulatorArm64MainBinaries
```

## Running

### Android
```bash
./gradlew :composeApp:installDebug
```

### iOS
Run from Xcode on a simulator or device.

## Permissions

### Android
- `CAMERA` - Required for QR code scanning
- `INTERNET` - Required for DCL API calls

### iOS
- Camera Usage - Required for QR code scanning (configured in Info.plist)

## References

- [Matter Specification](https://csa-iot.org/all-solutions/matter/)
- [Distributed Compliance Ledger](https://zigbee-alliance.github.io/distributed-compliance-ledger/#/)
- [DCL API Documentation](https://on.dcl.csa-iot.org/dcl/)
- [Matter QR Code Format](https://github.com/project-chip/connectedhomeip/blob/master/docs/guides/esp32/setup_payload.md)

## License

MIT License
