package com.scanpro.app.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import java.io.File
import java.io.FileOutputStream

object ScanImageProcessor {
 fun applyFilter(file: File, filter: String) {
  if (filter == "Color" || !file.exists() || !file.isFile) return
  if (filter != "Grayscale" && filter != "B&W") return

  val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
  BitmapFactory.decodeFile(file.absolutePath, bounds)
  require(bounds.outWidth > 0 && bounds.outHeight > 0) { "The scanned image could not be decoded." }

  val source = BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply {
   inPreferredConfig = Bitmap.Config.ARGB_8888
   inMutable = true
  }) ?: error("The scanned image could not be decoded.")

  val temporary = File(file.parentFile, file.name + ".filtering.tmp")
  val backup = File(file.parentFile, file.name + ".filtering.bak")
  try {
   val row = IntArray(source.width)
   for (y in 0 until source.height) {
    source.getPixels(row, 0, source.width, 0, y, source.width, 1)
    for (x in row.indices) {
     val pixel = row[x]
     val gray = (Color.red(pixel) * 0.299 + Color.green(pixel) * 0.587 + Color.blue(pixel) * 0.114).toInt()
     val value = if (filter == "B&W") {
      if (gray >= 160) 255 else 0
     } else gray
     row[x] = Color.argb(Color.alpha(pixel), value, value, value)
    }
    source.setPixels(row, 0, source.width, 0, y, source.width, 1)
   }

   temporary.delete()
   val saved = FileOutputStream(temporary).use { output ->
    val compressed = source.compress(Bitmap.CompressFormat.JPEG, 94, output)
    output.flush()
    compressed
   }
   check(saved && temporary.exists() && temporary.length() > 0L) { "The filtered image could not be saved." }

   backup.delete()
   check(file.renameTo(backup)) { "Could not safely replace the original scan." }
   if (!temporary.renameTo(file)) {
    backup.renameTo(file)
    error("Could not finish saving the filtered scan.")
   }
   backup.delete()
  } finally {
   source.recycle()
   temporary.delete()
   if (backup.exists() && !file.exists()) backup.renameTo(file)
  }
 }
}
