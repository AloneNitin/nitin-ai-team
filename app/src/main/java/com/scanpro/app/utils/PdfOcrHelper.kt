package com.scanpro.app.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object PdfOcrHelper {
 suspend fun extractText(context: Context, path: String, language:String = "English"): String {
  val file=File(path)
  require(file.exists() && file.isFile) { "PDF file not found." }
  val descriptor=ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY)
  val renderer=PdfRenderer(descriptor)
  val recognizer=if(language=="हिन्दी") TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build()) else TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
  try {
   val output=StringBuilder()
   for(index in 0 until renderer.pageCount) {
    val page=renderer.openPage(index)
    val scale=(1600f/page.width).coerceAtMost(3f)
    val bitmap=Bitmap.createBitmap((page.width*scale).toInt().coerceAtLeast(1),(page.height*scale).toInt().coerceAtLeast(1),Bitmap.Config.ARGB_8888)
    try {
     page.render(bitmap,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
     val result=recognizer.process(InputImage.fromBitmap(bitmap,0)).awaitResult()
     output.append("Page ").append(index+1).append("\n").append(result.text).append("\n\n")
    } finally { bitmap.recycle(); page.close() }
   }
   return output.toString().trim().ifBlank { "No readable text was found in this document." }
  } finally {
   recognizer.close()
   renderer.close()
   descriptor.close()
  }
 }
 private suspend fun com.google.android.gms.tasks.Task<com.google.mlkit.vision.text.Text>.awaitResult() =
  suspendCancellableCoroutine<com.google.mlkit.vision.text.Text> { continuation ->
   addOnSuccessListener { if(continuation.isActive) continuation.resume(it) }
   addOnFailureListener { if(continuation.isActive) continuation.resumeWithException(it) }
   addOnCanceledListener { continuation.cancel() }
  }
}
