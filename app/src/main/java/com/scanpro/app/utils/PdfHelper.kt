package com.scanpro.app.utils
import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream
object PdfHelper {
 fun createPdf(context:Context,images:List<Bitmap>,name:String):File {
  require(images.isNotEmpty()){"At least one page is required"}
  val pdf=PdfDocument()
  images.forEachIndexed{index,bitmap->
   val info=PdfDocument.PageInfo.Builder(bitmap.width.coerceAtLeast(1),bitmap.height.coerceAtLeast(1),index+1).create()
   val page=pdf.startPage(info);page.canvas.drawBitmap(bitmap,0f,0f,null);pdf.finishPage(page)
  }
  val target=File(context.filesDir,name.removeSuffix(".pdf")+".pdf")
  FileOutputStream(target).use{pdf.writeTo(it)};pdf.close();return target
 }
}