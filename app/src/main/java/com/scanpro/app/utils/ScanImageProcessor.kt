package com.scanpro.app.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import java.io.File
import java.io.FileOutputStream

object ScanImageProcessor {
 fun applyFilter(file: File, filter: String) {
  if (filter == "Color" || !file.exists()) return
  val source = BitmapFactory.decodeFile(file.absolutePath) ?: return
  val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
  try {
   if (filter == "Grayscale") {
    for (y in 0 until source.height) for (x in 0 until source.width) {
     val pixel = source.getPixel(x, y)
     val gray = (Color.red(pixel) * 0.299 + Color.green(pixel) * 0.587 + Color.blue(pixel) * 0.114).toInt()
     output.setPixel(x, y, Color.argb(Color.alpha(pixel), gray, gray, gray))
    }
   } else if (filter == "B&W") {
    for (y in 0 until source.height) for (x in 0 until source.width) {
     val pixel = source.getPixel(x, y)
     val gray = (Color.red(pixel) * 0.299 + Color.green(pixel) * 0.587 + Color.blue(pixel) * 0.114).toInt()
     val value = if (gray >= 160) 255 else 0
     output.setPixel(x, y, Color.argb(Color.alpha(pixel), value, value, value))
    }
   } else {
    source.copy(Bitmap.Config.ARGB_8888, true).also { it.compress(Bitmap.CompressFormat.JPEG, 94, FileOutputStream(file)); it.recycle() }
    return
   }
   FileOutputStream(file).use { output.compress(Bitmap.CompressFormat.JPEG, 94, it) }
  } finally {
   source.recycle()
   output.recycle()
  }
 }
}
