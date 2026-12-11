package com.scanpro.app.ui.screens
import android.Manifest
import android.content.pm.PackageManager
import android.os.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
@Composable fun QrScannerScreen(onBack:()->Unit,onResult:(String)->Unit){
 val ctx=LocalContext.current;val owner=LocalLifecycleOwner.current
 var allowed by remember{mutableStateOf(ContextCompat.checkSelfPermission(ctx,Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED)}
 val request=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){allowed=it}
 LaunchedEffect(Unit){if(!allowed)request.launch(Manifest.permission.CAMERA)}
 Box(Modifier.fillMaxSize().background(Color.Black)){
 if(allowed)AndroidView(factory={c->val view=PreviewView(c);val future=ProcessCameraProvider.getInstance(c);future.addListener({val provider=future.get();val preview=Preview.Builder().build().also{it.setSurfaceProvider(view.surfaceProvider)};val scanner=BarcodeScanning.getClient();val executor=Executors.newSingleThreadExecutor();val sent=AtomicBoolean(false);val analysis=ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build();analysis.setAnalyzer(executor){proxy->val media=proxy.image;if(media==null)proxy.close()else scanner.process(InputImage.fromMediaImage(media,proxy.imageInfo.rotationDegrees)).addOnSuccessListener{codes->codes.firstOrNull()?.rawValue?.let{value->if(sent.compareAndSet(false,true)){val vib=c.getSystemService(Vibrator::class.java);if(Build.VERSION.SDK_INT>=26)vib?.vibrate(VibrationEffect.createOneShot(90,VibrationEffect.DEFAULT_AMPLITUDE));onResult(value)}}}.addOnCompleteListener{proxy.close()}};try{provider.unbindAll();provider.bindToLifecycle(owner,CameraSelector.DEFAULT_BACK_CAMERA,preview,analysis)}catch(_:Exception){}},ContextCompat.getMainExecutor(c));view},Modifier.fillMaxSize())
 IconButton(onClick=onBack,modifier=Modifier.align(Alignment.TopStart).padding(10.dp)){Icon(Icons.Default.ArrowBack,null,tint=Color.White)}
 Box(Modifier.align(Alignment.Center).size(260.dp).border(3.dp,Color(0xFFFFD60A),RoundedCornerShape(24.dp)))
 Text("Point camera at a QR code or barcode",Modifier.align(Alignment.BottomCenter).padding(28.dp),color=Color.White)
 if(!allowed)Text("Camera permission is required",Modifier.align(Alignment.Center),color=Color.White)
 }
}