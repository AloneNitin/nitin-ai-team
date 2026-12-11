package com.scanpro.app.utils
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
object ScannerHelper { fun options()=GmsDocumentScannerOptions.Builder().setGalleryImportAllowed(true).setPageLimit(50).setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_PDF,GmsDocumentScannerOptions.RESULT_FORMAT_JPEG).setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL).build() }