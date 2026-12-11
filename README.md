# ScanPro Android

Native Android project in Kotlin with Jetpack Compose and Material 3. Package: `com.scanpro.app`.

The current first milestone wires Google ML Kit Document Scanner to the app and saves returned PDFs into app-private storage with Room metadata. CameraX QR/barcode scanning, full PDF annotations, persisted settings, OCR workflows, and the final iPhone-style camera interface remain to be implemented and device-tested.

Build: `gradle assembleDebug` with JDK 17 and Android SDK 34.