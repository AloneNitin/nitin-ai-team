package com.scanpro.app.utils
import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
object OcrHelper { suspend fun recognize(context:Context,uri:Uri):String=suspendCancellableCoroutine{c->try{TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).process(InputImage.fromFilePath(context,uri)).addOnSuccessListener{if(c.isActive)c.resume(it.text)}.addOnFailureListener{if(c.isActive)c.resumeWithException(it)}}catch(e:Exception){if(c.isActive)c.resumeWithException(e)}} }