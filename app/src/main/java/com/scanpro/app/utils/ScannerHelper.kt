package com.scanpro.app.utils

import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions

object ScannerHelper {
 fun options(format:String = "PDF") = GmsDocumentScannerOptions.Builder()
  .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
  .setGalleryImportAllowed(true)
  .setPageLimit(50)
  .setResultFormats(if (format.equals("JPEG", ignoreCase = true)) GmsDocumentScannerOptions.RESULT_FORMAT_JPEG else GmsDocumentScannerOptions.RESULT_FORMAT_PDF)
  .build()
}
