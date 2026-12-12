package com.scanpro.app.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.Text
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
  require(file.exists() && file.isFile) { "Document file not found." }
  val recognizer=if(language=="हिन्दी") TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build()) else TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
  try {
   return if(file.extension.equals("pdf",true)) {
    extractPdf(file,recognizer)
   } else {
    extractImage(file,recognizer)
   }
  } finally {
   recognizer.close()
  }
 }

 private suspend fun extractPdf(file:File,recognizer:TextRecognizer):String {
  val descriptor=ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY)
  val renderer=PdfRenderer(descriptor)
  try {
   val output=StringBuilder()
   for(index in 0 until renderer.pageCount) {
    val page=renderer.openPage(index)
    val scale=minOf(3f,1800f/maxOf(page.width,page.height).toFloat())
    val bitmap=Bitmap.createBitmap((page.width*scale).toInt().coerceAtLeast(1),(page.height*scale).toInt().coerceAtLeast(1),Bitmap.Config.ARGB_8888)
    try {
     page.render(bitmap,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
     val result=recognizer.process(InputImage.fromBitmap(bitmap,0)).awaitResult()
     output.append("Page ").append(index+1).append("\n").append(result.text).append("\n\n")
    } finally { bitmap.recycle(); page.close() }
   }
   return output.toString().trim().ifBlank { "No readable text was found in this PDF." }
  } finally {
   renderer.close()
   descriptor.close()
  }
 }

 private suspend fun extractImage(file:File,recognizer:TextRecognizer):String {
  val bounds=BitmapFactory.Options().apply { inJustDecodeBounds=true }
  BitmapFactory.decodeFile(file.absolutePath,bounds)
  require(bounds.outWidth>0 && bounds.outHeight>0) { "This image could not be decoded." }
  var sample=1
  while(bounds.outWidth/sample>2200 || bounds.outHeight/sample>2200) sample*=2
  val bitmap=BitmapFactory.decodeFile(file.absolutePath,BitmapFactory.Options().apply {
   inSampleSize=sample
   inPreferredConfig=Bitmap.Config.ARGB_8888
  }) ?: error("This image could not be decoded.")
  try {
   val result=recognizer.process(InputImage.fromBitmap(bitmap,0)).awaitResult()
   return result.text.trim().ifBlank { "No readable text was found in this image." }
  } finally {
   bitmap.recycle()
  }
 }

 private suspend fun com.google.android.gms.tasks.Task<Text>.awaitResult() =
  suspendCancellableCoroutine<Text> { continuation ->
   addOnSuccessListener { if(continuation.isActive) continuation.resume(it) }
   addOnFailureListener { if(continuation.isActive) continuation.resumeWithException(it) }
   addOnCanceledListener { continuation.cancel() }
  }
}
