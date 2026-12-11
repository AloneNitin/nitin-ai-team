# ScanPro — Native Android Scanner

- Kotlin, Jetpack Compose, Material 3
- Package: `com.scanpro.app`
- Min SDK 24 / Target SDK 34
- ML Kit Document Scanner for document capture, crop, edge detection and PDF/JPEG output
- CameraX + ML Kit Barcode Scanning for QR/barcodes
- Room for local scan metadata
- Android PdfRenderer for PDF preview and pinch zoom
- Android share sheet + FileProvider for PDF sharing
- ML Kit Text Recognition helper for OCR

## Build
Open this repository in Android Studio, use JDK 17, install Android SDK 34, sync Gradle, then run the app or use **Build > Build APK(s)**.

## Current implementation limits
Document capture, PDF saving/history, CameraX barcode scanning, PDF preview/zoom, sharing, file search/sort/rename/delete, and settings UI are wired. OCR helper is present but not yet exposed in the screen flow. Advanced PDF markup/signature editing, image filters on saved scans, persistent DataStore settings, multilingual resource translations, and full custom auto-capture camera UI remain future work.