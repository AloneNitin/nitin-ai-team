package com.scanpro.app.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Path as NativePath
import android.graphics.pdf.PdfDocument
import android.graphics.Color as NativeColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.widget.ImageView
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scanpro.app.data.ScanEntity
import com.scanpro.app.data.ScanPreferences
import com.scanpro.app.data.ScanSettings
import com.scanpro.app.utils.PdfOcrHelper
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun HomeScreen(scans: List<ScanEntity>, onScan: () -> Unit, onQr: () -> Unit, onOpen: (String) -> Unit) {
 LazyColumn(
  modifier=Modifier.fillMaxSize(),
  contentPadding=PaddingValues(horizontal=20.dp, vertical=22.dp),
  verticalArrangement=Arrangement.spacedBy(16.dp)
 ) {
  item {
   Column {
    Text("Good day",style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.primary)
    Text("ScanPro",style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Bold)
    Text("Your documents, neatly organised.",style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
   }
  }
  item {
   Card(
    onClick=onScan,
    modifier=Modifier.fillMaxWidth(),
    colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primaryContainer),
    shape=MaterialTheme.shapes.extraLarge
   ) {
    Row(Modifier.fillMaxWidth().padding(22.dp),verticalAlignment=Alignment.CenterVertically) {
     Column(Modifier.weight(1f)) {
      Text("NEW SCAN",style=MaterialTheme.typography.labelMedium,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onPrimaryContainer)
      Spacer(Modifier.height(6.dp))
      Text("Scan document",style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onPrimaryContainer)
      Text("Capture pages and save as PDF",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onPrimaryContainer)
      Spacer(Modifier.height(14.dp))
      FilledTonalButton(onClick=onScan) { Text("Start scanning"); Spacer(Modifier.width(6.dp)); Icon(Icons.Default.ArrowForward,null) }
     }
     Icon(Icons.Default.DocumentScanner,null,Modifier.size(58.dp),tint=MaterialTheme.colorScheme.onPrimaryContainer)
    }
   }
  }
  item {
   OutlinedCard(onClick=onQr,modifier=Modifier.fillMaxWidth(),shape=MaterialTheme.shapes.large) {
    Row(Modifier.fillMaxWidth().padding(horizontal=18.dp,vertical=16.dp),verticalAlignment=Alignment.CenterVertically) {
     Icon(Icons.Default.QrCodeScanner,null,tint=MaterialTheme.colorScheme.primary,modifier=Modifier.size(28.dp))
     Spacer(Modifier.width(14.dp))
     Column(Modifier.weight(1f)) {
      Text("Scan QR code",fontWeight=FontWeight.SemiBold)
      Text("Read links, text and barcodes",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
     }
     Icon(Icons.Default.ChevronRight,null,tint=MaterialTheme.colorScheme.onSurfaceVariant)
    }
   }
  }
  item {
   Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
    Text("Recent documents",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
    Text("${scans.size} files",style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
   }
  }
  if(scans.isEmpty()) {
   item {
    Card(modifier=Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant)) {
     Column(Modifier.fillMaxWidth().padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally) {
      Icon(Icons.Default.FolderOpen,null,Modifier.size(42.dp),tint=MaterialTheme.colorScheme.onSurfaceVariant)
      Spacer(Modifier.height(10.dp))
      Text("No scans yet",fontWeight=FontWeight.SemiBold)
      Text("Your saved documents will appear here.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
      Spacer(Modifier.height(12.dp))
      TextButton(onClick=onScan){Text("Create your first scan")}
     }
    }
   }
  } else {
   items(scans.take(8),key={it.id}) { item ->
    Card(
     onClick={onOpen(item.filePath)},
     modifier=Modifier.fillMaxWidth(),
     shape=MaterialTheme.shapes.large,
     colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)
    ) {
     Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
      Surface(shape=MaterialTheme.shapes.medium,color=MaterialTheme.colorScheme.secondaryContainer) {
       Icon(if(item.filePath.endsWith(".pdf",true)) Icons.Default.PictureAsPdf else Icons.Default.Image,null,
        Modifier.padding(12.dp).size(25.dp),tint=MaterialTheme.colorScheme.onSecondaryContainer)
      }
      Spacer(Modifier.width(14.dp))
      Column(Modifier.weight(1f)) {
       Text(item.title,maxLines=1,fontWeight=FontWeight.SemiBold)
       Text("${item.pageCount} pages  ·  ${File(item.filePath).length()/1024} KB",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Icon(Icons.Default.ChevronRight,null,tint=MaterialTheme.colorScheme.onSurfaceVariant)
     }
    }
   }
  }
 }
}
@Composable
fun ScannerScreen(onCancel: () -> Unit, onStartScan: () -> Unit) {
 Column(
  Modifier.fillMaxSize().padding(24.dp),
  horizontalAlignment=Alignment.CenterHorizontally,
  verticalArrangement=Arrangement.Center
 ) {
  Surface(shape=MaterialTheme.shapes.extraLarge,color=MaterialTheme.colorScheme.primaryContainer) {
   Icon(Icons.Default.DocumentScanner,null,Modifier.padding(28.dp).size(58.dp),tint=MaterialTheme.colorScheme.onPrimaryContainer)
  }
  Spacer(Modifier.height(24.dp))
  Text("Ready to scan?",style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Bold)
  Text("Turn paper pages into clear digital documents.",modifier=Modifier.padding(top=8.dp,bottom=24.dp),color=MaterialTheme.colorScheme.onSurfaceVariant)
  Card(modifier=Modifier.fillMaxWidth(),shape=MaterialTheme.shapes.large) {
   Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
    Row(verticalAlignment=Alignment.CenterVertically) {
     Icon(Icons.Default.AutoAwesome,null,tint=MaterialTheme.colorScheme.primary)
     Spacer(Modifier.width(10.dp))
     Text("Smart document capture",fontWeight=FontWeight.SemiBold)
    }
    Text("The document scanner helps detect page edges, crop pages and enhance the result before saving.",style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
   }
  }
  Spacer(Modifier.height(24.dp))
  Button(onClick=onStartScan,modifier=Modifier.fillMaxWidth().height(54.dp)) {
   Icon(Icons.Default.CameraAlt,null); Spacer(Modifier.width(10.dp)); Text("Open camera scanner")
  }
  TextButton(onClick=onCancel){Text("Go back")}
 }
}
@Composable
fun QrScannerScreen(onBack: () -> Unit, onResult: (String) -> Unit) {
 val context=LocalContext.current
 val lifecycleOwner=LocalLifecycleOwner.current
 var hasPermission by remember { mutableStateOf(ContextCompat.checkSelfPermission(context,Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED) }
 var cameraError by remember { mutableStateOf<String?>(null) }
 val delivered= remember { AtomicBoolean(false) }
 val executor= remember { Executors.newSingleThreadExecutor() }
 var boundProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
 var barcodeClient by remember { mutableStateOf<com.google.mlkit.vision.barcode.BarcodeScanner?>(null) }
 val previewView= remember { PreviewView(context).apply { scaleType=PreviewView.ScaleType.FILL_CENTER } }
 val permissionLauncher= rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasPermission=it }
 DisposableEffect(Unit) { onDispose { boundProvider?.unbindAll(); barcodeClient?.close(); executor.shutdown() } }
 LaunchedEffect(hasPermission) {
  if(hasPermission) {
   val future=ProcessCameraProvider.getInstance(context)
   future.addListener({
    try {
     val provider=future.get()
     boundProvider=provider
     val preview=Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
     val analysis=ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
     val scanner=BarcodeScanning.getClient()
     barcodeClient=scanner
     analysis.setAnalyzer(executor) { proxy ->
      val media=proxy.image
      if(media==null || delivered.get()) { proxy.close() }
      else {
       val image=InputImage.fromMediaImage(media,proxy.imageInfo.rotationDegrees)
       scanner.process(image)
        .addOnSuccessListener { codes ->
         val text=codes.firstNotNullOfOrNull { it.rawValue }
         if(!text.isNullOrBlank() && delivered.compareAndSet(false,true)) {
          vibrateOnce(context)
          onResult(text)
         }
        }.addOnFailureListener { }.addOnCompleteListener { proxy.close() }
      }
     }
     provider.unbindAll()
     provider.bindToLifecycle(lifecycleOwner,CameraSelector.DEFAULT_BACK_CAMERA,preview,analysis)
    } catch(e:Exception) { cameraError=e.localizedMessage ?: "Unable to start camera." }
   },ContextCompat.getMainExecutor(context))
  }
 }
 Column(Modifier.fillMaxSize()) {
  Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
   IconButton(onClick=onBack){Icon(Icons.Default.ArrowBack,null)}
   Text("Scan QR & barcode",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
  }
  if(!hasPermission) {
   Column(Modifier.fillMaxSize().padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
    Icon(Icons.Default.CameraAlt,null,Modifier.size(64.dp),tint=MaterialTheme.colorScheme.primary)
    Text("Camera permission required",style=MaterialTheme.typography.titleLarge)
    Text("Allow camera access to scan QR codes and barcodes.",modifier=Modifier.padding(vertical=12.dp))
    Button(onClick={permissionLauncher.launch(Manifest.permission.CAMERA)}){Text("Allow camera")}
   }
  } else {
   Box(Modifier.weight(1f).fillMaxWidth()) {
    AndroidView(factory={previewView},modifier=Modifier.fillMaxSize())
    Box(Modifier.align(Alignment.Center).size(240.dp))
    if(cameraError!=null) Text(cameraError!!,Modifier.align(Alignment.BottomCenter).padding(16.dp),color=MaterialTheme.colorScheme.error)
    Text("Point the camera at a code",Modifier.align(Alignment.BottomCenter).padding(24.dp),color=androidx.compose.ui.graphics.Color.White)
   }
  }
 }
}

private data class PdfMark(val page:Int,val type:String,val points:List<Pair<Float,Float>> = emptyList(),val text:String = "",val x:Float = 0f,val y:Float = 0f)

@Composable
fun PdfViewerScreen(path: String, onBack: () -> Unit, onShare: () -> Unit, language:String = "English") {
 val context=LocalContext.current
 val scope= rememberCoroutineScope()
 val isImage = path.endsWith(".jpg",true) || path.endsWith(".jpeg",true) || path.endsWith(".png",true)
 var previewBitmap by remember(path) { mutableStateOf<Bitmap?>(null) }
 var imageScale by remember(path) { mutableFloatStateOf(1f) }
 var imageOffsetX by remember(path) { mutableFloatStateOf(0f) }
 var imageOffsetY by remember(path) { mutableFloatStateOf(0f) }
 var currentPage by remember(path) { mutableIntStateOf(0) }
 var continuousView by remember(path) { mutableStateOf(true) }
 var totalPages by remember(path) { mutableIntStateOf(0) }
 var pageJump by remember(path) { mutableStateOf("") }
 var markupMode by remember(path) { mutableStateOf("Off") }
 var pdfMarks by remember(path) { mutableStateOf(listOf<PdfMark>()) }
 var drawingPoints by remember(path,currentPage) { mutableStateOf(listOf<Pair<Float,Float>>()) }
 var textAnchor by remember(path,currentPage) { mutableStateOf<Pair<Float,Float>?>(null) }
 var markText by remember { mutableStateOf("") }
 DisposableEffect(previewBitmap) { onDispose { previewBitmap?.takeIf { !it.isRecycled }?.recycle() } }
 LaunchedEffect(path, currentPage) {
  val rendered = withContext(Dispatchers.IO) {
   runCatching {
    if(isImage) 1 to BitmapFactory.decodeFile(path) else ParcelFileDescriptor.open(File(path),ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
     PdfRenderer(fd).use { renderer ->
      val count=renderer.pageCount
      val bitmap=if(count>0) renderer.openPage(currentPage.coerceIn(0,count-1)).use { page ->
       val w=1000; val h=(w.toFloat()*page.height/page.width).toInt().coerceAtLeast(1)
       Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888).also { page.render(it,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY) }
      } else null
      count to bitmap
     }
    }
   }.getOrElse { 0 to null }
  }
  totalPages=rendered.first
  previewBitmap=rendered.second
 }
 var extracted by remember(path) { mutableStateOf<String?>(null) }
 var ocrSearch by remember(path) { mutableStateOf("") }
 val textExportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
  if (uri != null && extracted != null) runCatching { context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(extracted.orEmpty()) } }
 }
 val pageExportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/jpeg")) { uri ->
  val bitmap = previewBitmap
  if (uri != null && bitmap != null) runCatching {
   context.contentResolver.openOutputStream(uri)?.use { output -> bitmap.compress(Bitmap.CompressFormat.JPEG, 94, output) }
  }
 }
 var busy by remember(path) { mutableStateOf(false) }
 var error by remember(path) { mutableStateOf<String?>(null) }
 val annotatedPdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
  if(uri!=null) scope.launch {
   busy=true;error=null
   try {
    withContext(Dispatchers.IO) {
     val output=context.contentResolver.openOutputStream(uri) ?: throw IllegalStateException("Could not open output PDF.")
     output.use { exportPdfWithMarks(path,it,pdfMarks) }
    }
    error="Annotated PDF saved. The original is unchanged."
   } catch(e:Exception) { error=e.localizedMessage ?: "Could not export PDF." }
   finally { busy=false }
  }
 }
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=16.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
   IconButton(onClick=onBack){Icon(Icons.Default.ArrowBack,null)}
   Column(Modifier.weight(1f)) {
    Text("DOCUMENT VIEWER",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold)
    Text(File(path).name,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold,maxLines=1)
   }
   IconButton(onClick=onShare){Icon(Icons.Default.Share,"Share document")}
  }
  Card(Modifier.fillMaxWidth(),shape=MaterialTheme.shapes.extraLarge,colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant)) {
   Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment=Alignment.CenterVertically) {
    Surface(shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.primaryContainer) {
     Icon(if(isImage) Icons.Default.Image else Icons.Default.PictureAsPdf,null,Modifier.padding(14.dp).size(30.dp),tint=MaterialTheme.colorScheme.onPrimaryContainer)
    }
    Spacer(Modifier.width(14.dp))
    Column(Modifier.weight(1f)) {
     Text(if(isImage) "Scanned image" else "PDF document",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
     Text("${File(path).length()/1024} KB · ${if(isImage) "Image file" else if(totalPages>0) "$totalPages pages" else "Loading pages"}",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
   }
  }
  if(previewBitmap==null) Text(if(File(path).exists()) "Preview unavailable. The file may be damaged or unsupported." else "File not found. It may have been moved or deleted.",color=MaterialTheme.colorScheme.error,modifier=Modifier.padding(vertical=12.dp))
  if(!isImage && totalPages>0) Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End) {
   TextButton(enabled=!continuousView,onClick={continuousView=true}) { Text("Continuous") }
   TextButton(enabled=continuousView,onClick={continuousView=false}) { Text("Single page") }
  }
  if(continuousView && !isImage && totalPages>0) ContinuousPdfPages(path,totalPages)
  else previewBitmap?.let { bitmap ->
   Box(Modifier.fillMaxWidth().heightIn(max=360.dp)) {
    Image(bitmap.asImageBitmap(),contentDescription="Document page",modifier=Modifier.fillMaxWidth().heightIn(max=360.dp).pointerInput(path,currentPage,markupMode) {
     if(markupMode=="Off") detectTransformGestures { _,pan,zoom,_ -> imageScale=(imageScale*zoom).coerceIn(1f,5f);imageOffsetX=if(imageScale==1f) 0f else imageOffsetX+pan.x;imageOffsetY=if(imageScale==1f) 0f else imageOffsetY+pan.y }
    }.graphicsLayer { scaleX=imageScale;scaleY=imageScale;translationX=imageOffsetX;translationY=imageOffsetY })
    Canvas(Modifier.fillMaxWidth().heightIn(max=360.dp).pointerInput(markupMode,currentPage) {
     if(markupMode=="Pen" || markupMode=="Highlight") detectDragGestures(onDragStart={p->drawingPoints=listOf((p.x/size.width).coerceIn(0f,1f) to (p.y/size.height).coerceIn(0f,1f))},onDragEnd={if(drawingPoints.isNotEmpty()) pdfMarks=pdfMarks+PdfMark(currentPage,markupMode,drawingPoints);drawingPoints=emptyList()}) { change,_->change.consume();drawingPoints=drawingPoints+((change.position.x/size.width).coerceIn(0f,1f) to (change.position.y/size.height).coerceIn(0f,1f)) }
     else if(markupMode=="Text") detectTapGestures { p->textAnchor=(p.x/size.width).coerceIn(0f,1f) to (p.y/size.height).coerceIn(0f,1f);markText="" }
    }) {
     (pdfMarks.filter { it.page==currentPage } + if(drawingPoints.isNotEmpty()) listOf(PdfMark(currentPage,markupMode,drawingPoints)) else emptyList()).forEach { mark ->
      if(mark.type=="Text") {
       val notePaint=Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color=NativeColor.BLACK
        textSize=18f
        setShadowLayer(2f,1f,1f,NativeColor.WHITE)
      }
       drawContext.canvas.nativeCanvas.drawText(mark.text,mark.x*size.width,mark.y*size.height,notePaint)
      } else if(mark.points.size>1) {
       val line=Path().apply { moveTo(mark.points.first().first*size.width,mark.points.first().second*size.height);mark.points.drop(1).forEach { lineTo(it.first*size.width,it.second*size.height) } }
       drawPath(line,if(mark.type=="Highlight") androidx.compose.ui.graphics.Color.Yellow.copy(alpha=.45f) else androidx.compose.ui.graphics.Color.Black,style=Stroke(width=if(mark.type=="Highlight") 22f else 5f,cap=StrokeCap.Round))
      }
     }
    }
   }
   TextButton(onClick={imageScale=1f;imageOffsetX=0f;imageOffsetY=0f}) { Text("Reset zoom") }
  }
  TextButton(onClick={pageExportLauncher.launch(File(path).nameWithoutExtension+"_page_${currentPage+1}.jpg")},enabled=previewBitmap!=null) { Icon(Icons.Default.Image,null);Text("Save page as JPEG") }
  if(!isImage) {
   Text("PDF markup · page ${currentPage+1}",style=MaterialTheme.typography.titleSmall)
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)) { listOf("Off" to "Off","Pen" to "Signature","Highlight" to "Highlight","Text" to "Text note").forEach { (mode,label) -> FilterChip(selected=markupMode==mode,onClick={markupMode=mode;if(mode!="Off") continuousView=false},label={Text(label)}) } }
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
    TextButton(onClick={pdfMarks=pdfMarks.dropLast(1)}) { Text("Undo") }
    TextButton(onClick={pdfMarks=pdfMarks.filterNot { it.page==currentPage }}) { Text("Clear page") }
    Button(enabled=pdfMarks.isNotEmpty()&&!busy,onClick={annotatedPdfLauncher.launch(File(path).nameWithoutExtension+"_annotated.pdf")}) { Text("Export annotated PDF") }
   }
   Text(if(markupMode=="Pen") "Signature mode: draw your signature directly on the page." else if(markupMode=="Highlight") "Highlight mode: drag across text or areas you want to mark." else if(markupMode=="Text") "Text note mode: tap the page to place a note, then enter its text." else "Choose Signature, Highlight or Text note to annotate this PDF. Annotation mode switches to single-page view automatically.",style=MaterialTheme.typography.bodySmall)
   val pageNotes=pdfMarks.filter { it.page==currentPage && it.type=="Text" }
   if(pageNotes.isNotEmpty()) Card(Modifier.fillMaxWidth().padding(top=8.dp)) { Column(Modifier.padding(10.dp)) { Text("Text notes on this page",style=MaterialTheme.typography.labelLarge);pageNotes.forEach { note -> Text("• ${note.text}",style=MaterialTheme.typography.bodySmall,modifier=Modifier.padding(top=4.dp)) } } }
  }
  if(totalPages>0 && !isImage && !continuousView) {
   Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
    TextButton(enabled=currentPage>0,onClick={currentPage--}) { Icon(Icons.Default.ChevronLeft,null);Text("Previous") }
    Column(horizontalAlignment=Alignment.CenterHorizontally) {
     Text("Page ${currentPage+1} of $totalPages",style=MaterialTheme.typography.labelLarge)
     Row(verticalAlignment=Alignment.CenterVertically) {
      OutlinedTextField(value=pageJump,onValueChange={pageJump=it.filter(Char::isDigit).take(4)},modifier=Modifier.width(86.dp),singleLine=true,label={Text("Go to")})
      TextButton(onClick={pageJump.toIntOrNull()?.let { target -> if(target in 1..totalPages) { currentPage=target-1;pageJump="" } }}) { Text("Go") }
     }
    }
    TextButton(enabled=currentPage<totalPages-1,onClick={currentPage++}) { Text("Next");Icon(Icons.Default.ChevronRight,null) }
   }
  }
  Spacer(Modifier.height(16.dp))
  Button(onClick=onShare,modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.Share,null);Spacer(Modifier.width(8.dp));Text("Share document")}
  OutlinedButton(enabled=!busy,onClick={
   busy=true;error=null
   scope.launch {
    try { extracted=PdfOcrHelper.extractText(context,path,language) }
    catch(e:Exception) { error=e.localizedMessage ?: "Could not recognize text from this file." }
    finally { busy=false }
   }
  },modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.TextFields,null);Spacer(Modifier.width(8.dp));Text(if(busy)"Recognizing text…" else if(isImage) "Extract text from image (OCR)" else "Extract text (OCR)")}
  if(busy) LinearProgressIndicator(Modifier.fillMaxWidth())
  error?.let { Text(it,color=MaterialTheme.colorScheme.error,modifier=Modifier.padding(top=8.dp)) }
  textAnchor?.let { point ->
   AlertDialog(onDismissRequest={textAnchor=null},title={Text("Add text note")},text={OutlinedTextField(value=markText,onValueChange={markText=it},label={Text("Note")})},confirmButton={TextButton(onClick={if(markText.isNotBlank()) pdfMarks=pdfMarks+PdfMark(currentPage,"Text",text=markText,x=point.first,y=point.second);textAnchor=null}) { Text("Add") }},dismissButton={TextButton(onClick={textAnchor=null}) { Text("Cancel") }})
  }
  extracted?.let { result ->
   Text("Recognized text",style=MaterialTheme.typography.titleLarge,modifier=Modifier.padding(top=16.dp))
   OutlinedTextField(value=ocrSearch,onValueChange={ocrSearch=it},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Find in recognized text")},leadingIcon={Icon(Icons.Default.Search,null)})
   val matchingLines = remember(result,ocrSearch) { if(ocrSearch.isBlank()) result else result.lineSequence().filter { it.contains(ocrSearch,true) || it.startsWith("Page ",true) }.joinToString("\n") }
   Text(if(ocrSearch.isBlank()) "${result.lineSequence().count()} lines" else "${matchingLines.lineSequence().count()} matching lines",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
   Card(Modifier.fillMaxWidth().weight(1f,false)) { SelectionContainer { Text(matchingLines.ifBlank { "No matching text found." },Modifier.padding(12.dp),style=MaterialTheme.typography.bodyMedium) } }
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
    TextButton(onClick={val clipboard=context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager;clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Extracted text",result))}) { Icon(Icons.Default.ContentCopy,null);Text("Copy text") }
    TextButton(onClick={textExportLauncher.launch(File(path).nameWithoutExtension+"_text.txt")}) { Icon(Icons.Default.SaveAlt,null);Text("Save text") }
   }
  }
 }
}

private fun exportPdfWithMarks(sourcePath:String,output:java.io.OutputStream,marks:List<PdfMark>) {
 val source=File(sourcePath)
 check(source.exists() && source.extension.equals("pdf",true)) { "Only PDF files can be annotated." }
 val document=PdfDocument()
 try {
  ParcelFileDescriptor.open(source,ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
   PdfRenderer(descriptor).use { renderer ->
    for(index in 0 until renderer.pageCount) renderer.openPage(index).use { page ->
     val renderScale=minOf(2f,2600f/maxOf(page.width,page.height).toFloat())
     val width=(page.width*renderScale).toInt().coerceAtLeast(1);val height=(page.height*renderScale).toInt().coerceAtLeast(1)
     val bitmap=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888)
     try {
      page.render(bitmap,null,null,PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
      val info=PdfDocument.PageInfo.Builder(width,height,index+1).create()
      val outputPage=document.startPage(info);val canvas=outputPage.canvas
      canvas.drawBitmap(bitmap,0f,0f,null)
      marks.filter { it.page==index }.forEach { mark ->
       if(mark.type=="Text") {
        val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply { color=NativeColor.BLACK;textSize=42f }
        canvas.drawText(mark.text,mark.x*width,mark.y*height,paint)
       } else if(mark.points.isNotEmpty()) {
        val path=NativePath();path.moveTo(mark.points.first().first*width,mark.points.first().second*height)
        mark.points.drop(1).forEach { path.lineTo(it.first*width,it.second*height) }
        val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply { style=Paint.Style.STROKE;strokeCap=Paint.Cap.ROUND;strokeJoin=Paint.Join.ROUND;color=if(mark.type=="Highlight") NativeColor.argb(105,255,220,0) else NativeColor.BLACK;strokeWidth=if(mark.type=="Highlight") 48f else 9f }
        canvas.drawPath(path,paint)
       }
      }
      document.finishPage(outputPage)
     } finally { bitmap.recycle() }
    }
   }
  }
  document.writeTo(output)
 } finally { document.close() }
}
@Composable
private fun ContinuousPdfPages(path:String,pageCount:Int) {
 LazyColumn(
  modifier=Modifier.fillMaxWidth().heightIn(max=520.dp),
  verticalArrangement=Arrangement.spacedBy(12.dp)
 ) {
  items(count=pageCount) { pageIndex -> ContinuousPdfPage(path,pageIndex) }
 }
}

@Composable
private fun ContinuousPdfPage(path:String,pageIndex:Int) {
 var bitmap by remember(path,pageIndex) { mutableStateOf<Bitmap?>(null) }
 var failed by remember(path,pageIndex) { mutableStateOf(false) }
 LaunchedEffect(path,pageIndex) {
  val result=withContext(Dispatchers.IO) {
   runCatching {
    ParcelFileDescriptor.open(File(path),ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
     PdfRenderer(fd).use { renderer ->
      if(pageIndex !in 0 until renderer.pageCount) null
      else renderer.openPage(pageIndex).use { page ->
       val width=1000
       val height=(width.toFloat()*page.height/page.width).toInt().coerceAtLeast(1)
       Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888).also {
        page.render(it,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
       }
      }
     }
    }
   }.getOrNull()
  }
  bitmap=result
  failed=result==null
 }
 DisposableEffect(bitmap) { onDispose { bitmap?.takeIf { !it.isRecycled }?.recycle() } }
 Card(Modifier.fillMaxWidth()) {
  Column(Modifier.padding(8.dp)) {
   Text("Page ${pageIndex+1}",style=MaterialTheme.typography.labelLarge)
   if(bitmap!=null) Image(bitmap!!.asImageBitmap(),contentDescription="PDF page ${pageIndex+1}",modifier=Modifier.fillMaxWidth().heightIn(max=520.dp),contentScale=ContentScale.Fit)
   else if(failed) Text("Could not render this page.",color=MaterialTheme.colorScheme.error,modifier=Modifier.padding(16.dp))
   else Box(Modifier.fillMaxWidth().height(180.dp),contentAlignment=Alignment.Center) { CircularProgressIndicator() }
  }
 }
}

@Composable
fun FilesScreen(scans: List<ScanEntity>, onImport:()->Unit, onOpen:(String)->Unit, onDelete:(ScanEntity)->Unit, onDeleteMany:(List<ScanEntity>)->Unit, onShareMany:(List<ScanEntity>)->Unit, onRename:(ScanEntity)->Unit, onShare:(ScanEntity)->Unit, onDuplicate:(ScanEntity)->Unit) {
 var query by remember { mutableStateOf("") }
 var selectedIds by remember { mutableStateOf(setOf<Long>()) }
 var sort by remember { mutableStateOf("Newest") }
 var grid by remember { mutableStateOf(false) }
 var typeFilter by remember { mutableStateOf("All") }
 val visible=scans.filter { item ->
  item.title.contains(query,true) && when(typeFilter) {
   "PDF" -> item.filePath.endsWith(".pdf",true)
   "Images" -> item.filePath.endsWith(".jpg",true) || item.filePath.endsWith(".jpeg",true) || item.filePath.endsWith(".png",true)
   else -> true
  }
 }.let { when(sort) {
  "Name" -> it.sortedBy { f->f.title.lowercase() }
  "Largest" -> it.sortedByDescending { f->f.sizeBytes }
  "Smallest" -> it.sortedBy { f->f.sizeBytes }
  "Oldest" -> it.sortedBy { f->f.createdAt }
  else -> it.sortedByDescending { f->f.createdAt }
 } }
 Column(Modifier.fillMaxSize().padding(horizontal=16.dp,vertical=14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
  Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
   Column(Modifier.weight(1f)) {
    Text("Your library",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold)
    Text("\${scans.size} documents · \${scans.sumOf { it.sizeBytes }/1024} KB",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
   }
   FilledTonalButton(onClick=onImport) { Icon(Icons.Default.FileOpen,null);Spacer(Modifier.width(6.dp));Text("Import") }
  }
  OutlinedTextField(query,{query=it},modifier=Modifier.fillMaxWidth(),label={Text("Search documents")},leadingIcon={Icon(Icons.Default.Search,null)},trailingIcon={if(query.isNotEmpty()) IconButton(onClick={query=""}){Icon(Icons.Default.Close,"Clear search")}},singleLine=true,shape=MaterialTheme.shapes.large)
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
   listOf("All","PDF","Images").forEach { value -> FilterChip(selected=typeFilter==value,onClick={typeFilter=value},label={Text(value)}) }
   Spacer(Modifier.weight(1f))
   IconButton(onClick={grid=!grid}) { Icon(if(grid) Icons.Default.ViewList else Icons.Default.GridView,if(grid) "List view" else "Grid view") }
  }
  Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically) {
   Text("Sort",style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
   listOf("Newest","Oldest","Name","Largest","Smallest").forEach { value -> FilterChip(selected=sort==value,onClick={sort=value},label={Text(value)}) }
  }
  if(selectedIds.isNotEmpty()) {
   Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.secondaryContainer),shape=MaterialTheme.shapes.large) {
    Row(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=6.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)) {
     Text("\${selectedIds.size} selected",modifier=Modifier.weight(1f),fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSecondaryContainer)
     TextButton(onClick={selectedIds=if(selectedIds.size==visible.size) emptySet() else visible.map { it.id }.toSet()}) { Text(if(selectedIds.size==visible.size) "Clear" else "All") }
     IconButton(onClick={onShareMany(scans.filter { it.id in selectedIds });selectedIds=emptySet()}) { Icon(Icons.Default.Share,"Share selected") }
     IconButton(onClick={onDeleteMany(scans.filter { it.id in selectedIds });selectedIds=emptySet()}) { Icon(Icons.Default.Delete,"Delete selected",tint=MaterialTheme.colorScheme.error) }
    }
   }
  }
  if(visible.isEmpty()) {
   Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center) {
    Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)) {
     Icon(if(query.isBlank()) Icons.Default.FolderOpen else Icons.Default.SearchOff,null,Modifier.size(48.dp),tint=MaterialTheme.colorScheme.onSurfaceVariant)
     Text(if(query.isBlank() && scans.isEmpty()) "Your library is empty" else "No matching documents",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold)
     Text(if(query.isBlank() && scans.isEmpty()) "Scan a document or import a file to get started." else "Try another search or filter.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
     if(scans.isEmpty()) FilledTonalButton(onClick=onImport){Text("Import a document")}
    }
   }
  } else if(grid) {
   LazyVerticalGrid(columns=GridCells.Fixed(2),modifier=Modifier.weight(1f).fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp),horizontalArrangement=Arrangement.spacedBy(10.dp),contentPadding=PaddingValues(bottom=12.dp)) {
    gridItems(visible,key={it.id}) { item ->
     Card(shape=MaterialTheme.shapes.large,colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) {
      Column(Modifier.padding(10.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
       Box(Modifier.fillMaxWidth()) {
        FileThumbnail(item.filePath,Modifier.fillMaxWidth().height(126.dp))
        Checkbox(checked=item.id in selectedIds,onCheckedChange={checked->selectedIds=if(checked) selectedIds+item.id else selectedIds-item.id},modifier=Modifier.align(Alignment.TopEnd))
       }
       Text(item.title,style=MaterialTheme.typography.titleSmall,maxLines=1,fontWeight=FontWeight.SemiBold)
       Text("\${item.pageCount} pages · \${item.sizeBytes/1024} KB",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=1)
       Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
        TextButton(onClick={onOpen(item.filePath)}) { Text("Open") }
        var menu by remember(item.id) { mutableStateOf(false) }
        Box {
         IconButton(onClick={menu=true}) { Icon(Icons.Default.MoreVert,"More actions") }
         DropdownMenu(expanded=menu,onDismissRequest={menu=false}) {
          DropdownMenuItem(text={Text("Share")},leadingIcon={Icon(Icons.Default.Share,null)},onClick={menu=false;onShare(item)})
          DropdownMenuItem(text={Text("Duplicate")},leadingIcon={Icon(Icons.Default.ContentCopy,null)},onClick={menu=false;onDuplicate(item)})
          DropdownMenuItem(text={Text("Rename")},leadingIcon={Icon(Icons.Default.Edit,null)},onClick={menu=false;onRename(item)})
          DropdownMenuItem(text={Text("Delete")},leadingIcon={Icon(Icons.Default.Delete,null)},onClick={menu=false;onDelete(item)})
         }
        }
       }
      }
     }
    }
   }
  } else {
   LazyColumn(modifier=Modifier.weight(1f).fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(8.dp),contentPadding=PaddingValues(bottom=12.dp)) {
    items(visible,key={it.id}) { item ->
     Card(shape=MaterialTheme.shapes.large,colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) {
      Row(Modifier.fillMaxWidth().padding(horizontal=8.dp,vertical=6.dp),verticalAlignment=Alignment.CenterVertically) {
       Checkbox(checked=item.id in selectedIds,onCheckedChange={checked->selectedIds=if(checked) selectedIds+item.id else selectedIds-item.id})
       Surface(shape=MaterialTheme.shapes.medium,color=MaterialTheme.colorScheme.secondaryContainer) {
        Icon(if(item.filePath.endsWith(".pdf",true)) Icons.Default.PictureAsPdf else Icons.Default.Image,null,Modifier.padding(12.dp).size(26.dp),tint=MaterialTheme.colorScheme.onSecondaryContainer)
       }
       Column(Modifier.weight(1f).clickable{onOpen(item.filePath)}.padding(horizontal=10.dp,vertical=8.dp)) {
        Text(item.title,maxLines=1,fontWeight=FontWeight.SemiBold)
        Text("\${item.pageCount} pages · \${item.sizeBytes/1024} KB"+if(File(item.filePath).exists()) "" else " · Missing",style=MaterialTheme.typography.bodySmall,color=if(File(item.filePath).exists()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,maxLines=1)
       }
       var menu by remember(item.id) { mutableStateOf(false) }
       Box {
        IconButton(onClick={menu=true}) { Icon(Icons.Default.MoreVert,"More actions") }
        DropdownMenu(expanded=menu,onDismissRequest={menu=false}) {
         DropdownMenuItem(text={Text("Open")},leadingIcon={Icon(Icons.Default.OpenInNew,null)},onClick={menu=false;onOpen(item.filePath)})
         DropdownMenuItem(text={Text("Share")},leadingIcon={Icon(Icons.Default.Share,null)},onClick={menu=false;onShare(item)})
         DropdownMenuItem(text={Text("Duplicate")},leadingIcon={Icon(Icons.Default.ContentCopy,null)},onClick={menu=false;onDuplicate(item)})
         DropdownMenuItem(text={Text("Rename")},leadingIcon={Icon(Icons.Default.Edit,null)},onClick={menu=false;onRename(item)})
         DropdownMenuItem(text={Text("Delete")},leadingIcon={Icon(Icons.Default.Delete,null)},onClick={menu=false;onDelete(item)})
        }
       }
      }
     }
    }
   }
  }
 }
}

@Composable
private fun FileThumbnail(path:String,modifier:Modifier=Modifier) {
 val bitmap by produceState<Bitmap?>(initialValue=null,key1=path) {
  value=withContext(Dispatchers.IO) {
   runCatching {
    val file=File(path)
    if(!file.exists() || !file.isFile || file.length()<=0L) return@runCatching null
    if(file.extension.equals("pdf",true)) {
     ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
      PdfRenderer(descriptor).use { renderer ->
       if(renderer.pageCount==0) null else renderer.openPage(0).use { page ->
        val scale=minOf(1f,520f/maxOf(page.width,page.height).toFloat())
        val width=(page.width*scale).toInt().coerceAtLeast(1)
        val height=(page.height*scale).toInt().coerceAtLeast(1)
        Bitmap.createBitmap(width,height,Bitmap.Config.RGB_565).also { page.render(it,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY) }
       }
      }
     }
    } else {
     val bounds=BitmapFactory.Options().apply { inJustDecodeBounds=true }
     BitmapFactory.decodeFile(path,bounds)
     if(bounds.outWidth<=0 || bounds.outHeight<=0) return@runCatching null
     var sample=1
     while(bounds.outWidth/sample>520 || bounds.outHeight/sample>520) sample*=2
     BitmapFactory.decodeFile(path,BitmapFactory.Options().apply {
      inSampleSize=sample
      inPreferredConfig=Bitmap.Config.RGB_565
     })
    }
   }.getOrNull()
  }
 }
 DisposableEffect(bitmap) { onDispose { bitmap?.takeIf { !it.isRecycled }?.recycle() } }
 Box(modifier,contentAlignment=Alignment.Center) {
  if(bitmap!=null) Image(bitmap!!.asImageBitmap(),contentDescription="Document thumbnail",modifier=Modifier.fillMaxSize(),contentScale=ContentScale.Crop)
  else Icon(if(path.endsWith(".pdf",true)) Icons.Default.PictureAsPdf else Icons.Default.Image,null,Modifier.size(36.dp),tint=MaterialTheme.colorScheme.primary)
 }
}
@Composable
fun SettingsScreen() {
 val context=LocalContext.current
 val repo= remember { ScanPreferences(context) }
 val scope= rememberCoroutineScope()
 val settings by repo.settings.collectAsState(initial=ScanSettings())
 LazyColumn(
  modifier=Modifier.fillMaxSize(),
  contentPadding=PaddingValues(horizontal=20.dp,vertical=22.dp),
  verticalArrangement=Arrangement.spacedBy(16.dp)
 ) {
  item {
   Column {
    Text("PREFERENCES",style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.primary)
    Text("Settings",style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Bold)
    Text("Make ScanPro work the way you like.",style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
   }
  }
  item {
   Card(modifier=Modifier.fillMaxWidth(),shape=MaterialTheme.shapes.large) {
    Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
     Row(verticalAlignment=Alignment.CenterVertically) {
      Icon(Icons.Default.Tune,null,tint=MaterialTheme.colorScheme.primary)
      Spacer(Modifier.width(10.dp))
      Text("Scanning defaults",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
     }
     Text("Default scan filter",style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.onSurfaceVariant)
     Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
      listOf("Color","Grayscale","B&W").forEach { v->FilterChip(selected=settings.filter==v,onClick={scope.launch{repo.update(settings.copy(filter=v))}},label={Text(v)}) }
     }
     HorizontalDivider()
     Text("Default file format",style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.onSurfaceVariant)
     Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
      listOf("PDF","JPEG").forEach { v->FilterChip(selected=settings.format==v,onClick={scope.launch{repo.update(settings.copy(format=v))}},label={Text(v)}) }
     }
     HorizontalDivider()
     Row(verticalAlignment=Alignment.CenterVertically) {
      Column(Modifier.weight(1f)) {
       Text("Auto capture preference",fontWeight=FontWeight.SemiBold)
       Text("Remember this preference for supported scanner flows.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Switch(checked=settings.autoCapture,onCheckedChange={v->scope.launch{repo.update(settings.copy(autoCapture=v))}})
     }
    }
   }
  }
  item {
   Card(modifier=Modifier.fillMaxWidth(),shape=MaterialTheme.shapes.large) {
    Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
     Row(verticalAlignment=Alignment.CenterVertically) {
      Icon(Icons.Default.Translate,null,tint=MaterialTheme.colorScheme.primary)
      Spacer(Modifier.width(10.dp))
      Text("Text recognition",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
     }
     Text("OCR language",style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.onSurfaceVariant)
     listOf("English","हिन्दी","ਪੰਜਾਬੀ").forEach { v->
      Row(verticalAlignment=Alignment.CenterVertically) {
       RadioButton(selected=settings.language==v,onClick={scope.launch{repo.update(settings.copy(language=v))}})
       Text(v)
      }
     }
     if(settings.language=="ਪੰਜਾਬੀ") Text("Punjabi OCR is not yet available in the current recognition engine; English OCR will be used.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.error)
    }
   }
  }
  item {
   Card(modifier=Modifier.fillMaxWidth(),shape=MaterialTheme.shapes.large) {
    Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
     Row(verticalAlignment=Alignment.CenterVertically) {
      Icon(Icons.Default.Shield,null,tint=MaterialTheme.colorScheme.primary)
      Spacer(Modifier.width(10.dp))
      Text("Privacy",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
     }
     Text("Scanned files are saved in this app's private storage. Imported documents are copied into ScanPro so they remain available in your library. Sharing sends a copy through the app you choose.",style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
   }
  }
  item {
   Text("ScanPro  ·  Version 1.0",modifier=Modifier.fillMaxWidth().padding(vertical=8.dp),style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
  }
 }
}
@Suppress("DEPRECATION")
private fun vibrateOnce(context: Context) {
 val vibrator = if (Build.VERSION.SDK_INT >= 31) {
  (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
 } else {
  context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
 }
 if (Build.VERSION.SDK_INT >= 26) vibrator.vibrate(VibrationEffect.createOneShot(90, VibrationEffect.DEFAULT_AMPLITUDE))
 else vibrator.vibrate(90)
}
