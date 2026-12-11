package com.scanpro.app.utils

import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions

object ScannerHelper {
 fun options(format:String = "PDF") = GmsDocumentScannerOptions.Builder()
  .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
  .setGalleryImportAllowed(true)
  .setPageLimit(50)
  .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_PDF, GmsDocumentScannerOptions.RESULT_FORMAT_JPEG)
  .build()
}
