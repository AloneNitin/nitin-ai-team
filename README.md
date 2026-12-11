# ScanPro — Native Android Scanner

Kotlin / Jetpack Compose / Material 3. Package: `com.scanpro.app`. Min SDK 24, target SDK 34.

### Included modules
- ML Kit Document Scanner launch flow, including its Google-provided document edge detection, crop, rotation, enhancement and PDF/JPEG export UI.
- PDF import into private app storage and Room scan-history metadata.
- CameraX live QR/barcode scanning using ML Kit, with vibration feedback.
- PDF preview using Android PdfRenderer with pinch zoom.
- File search, sorting, rename, delete and Android share sheet.
- ML Kit OCR helper, PDF generation helper and grayscale / B&W image processing helpers.
- DataStore settings repository, settings screen, Compose home/files/settings navigation.

### Build
Open in Android Studio with JDK 17 and Android SDK 34. Sync Gradle, then Run or choose Build > Build APK(s). CI workflow runs `gradle assembleDebug`.

### Not yet complete
The OCR helper and image filters are reusable code modules but not yet exposed in a user workflow. DataStore settings repository exists but the settings screen currently keeps edits in screen state rather than persisting them. Advanced in-PDF signature/text/highlight annotation, JPG save flow, true custom auto-capture/stability detection, and translated resource strings are not yet finished.