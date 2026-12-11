package com.scanpro.app.utils
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
object ImageFilterHelper {
 fun grayscale(source:Bitmap):Bitmap {val out=Bitmap.createBitmap(source.width,source.height,Bitmap.Config.ARGB_8888);val paint=Paint().apply{colorFilter=ColorMatrixColorFilter(ColorMatrix().apply{setSaturation(0f)})};Canvas(out).drawBitmap(source,0f,0f,paint);return out}
 fun blackAndWhite(source:Bitmap,threshold:Int=160):Bitmap {val out=grayscale(source);for(y in 0 until out.height)for(x in 0 until out.width){val v=if(Color.red(out.getPixel(x,y))>=threshold)255 else 0;out.setPixel(x,y,Color.rgb(v,v,v))};return out}
}