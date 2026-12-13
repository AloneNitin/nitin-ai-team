package com.scanpro.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.graphics.BitmapFactory
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import com.scanpro.app.data.*
import com.scanpro.app.ui.screens.*
import com.scanpro.app.utils.ScannerHelper
import com.scanpro.app.utils.ScanImageProcessor
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import java.io.File
import android.os.ParcelFileDescriptor
import android.graphics.pdf.PdfRenderer

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val dao=ScanDatabase.get(this).scanDao();setContent{ScanProApp(dao)}}
 @OptIn(ExperimentalMaterial3Api::class)
 @Composable private fun ScanProApp(dao:ScanDao){
  val scans by dao.observeAll().collectAsStateWithLifecycle(emptyList())
  val appSettings by ScanPreferences(LocalContext.current).settings.collectAsStateWithLifecycle(ScanSettings())
  var tab by remember{mutableStateOf("Scan")};var route by remember{mutableStateOf("home")};var selected by remember{mutableStateOf("")}
  var alert by remember{mutableStateOf<String?>(null)};var qrValue by remember{mutableStateOf<String?>(null)}
  var renameItem by remember{mutableStateOf<ScanEntity?>(null)};var renameText by remember{mutableStateOf("")};var deleteItem by remember{mutableStateOf<ScanEntity?>(null)};var deleteItems by remember{mutableStateOf<List<ScanEntity>>(emptyList())}
  val context= LocalContext.current
  val importLauncher=rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()){ uris ->
   if(uris.isNotEmpty()) lifecycleScope.launch {
    uris.forEach { uri ->
     runCatching {
      withContext(Dispatchers.IO) {
       val mime=contentResolver.getType(uri).orEmpty()
       val extension=when(mime) { "application/pdf"->"pdf";"image/png"->"png";"image/jpeg"->"jpg";else->error("Unsupported file type: "+mime) }
       val target=File.createTempFile("Imported_", ".$extension", filesDir)
       try {
        contentResolver.openInputStream(uri)?.use { input -> target.outputStream().use { output -> input.copyTo(output) } } ?: error("Could not open selected file.")
        check(target.exists() && target.length()>0) { "The selected file was empty." }
        val signature=ByteArray(8)
        val signatureBytes=target.inputStream().use { it.read(signature) }
        val valid=when(extension) {
         "pdf" -> {
          val header=target.inputStream().use { input -> val bytes=ByteArray(1024); val count=input.read(bytes); if(count<=0) "" else String(bytes,0,count,Charsets.ISO_8859_1) }
          header.contains("%PDF-")
         }
         "jpg" -> signatureBytes>=3 && signature[0].toInt() and 0xff==0xff && signature[1].toInt() and 0xff==0xd8 && signature[2].toInt() and 0xff==0xff
         "png" -> signatureBytes>=8 && signature.contentEquals(byteArrayOf(0x89.toByte(),0x50,0x4e,0x47,0x0d,0x0a,0x1a,0x0a))
         else -> false
        }
        check(valid) { "The file contents do not match its $extension type." }
        val pages=if(extension=="pdf") ParcelFileDescriptor.open(target,ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
         PdfRenderer(fd).use { renderer ->
          check(renderer.pageCount>0) { "The selected PDF has no pages." }
          renderer.openPage(0).use { page -> check(page.width>0 && page.height>0) { "The first PDF page is invalid." } }
          renderer.pageCount
         }
        } else {
         val bounds=BitmapFactory.Options().apply { inJustDecodeBounds=true }
         BitmapFactory.decodeFile(target.absolutePath,bounds)
         check(bounds.outWidth>0 && bounds.outHeight>0 && bounds.outWidth<=50000 && bounds.outHeight<=50000 && bounds.outWidth.toLong()*bounds.outHeight.toLong()<=200_000_000L) { "The selected image is invalid or too large to safely import." }
         1
        }
        ScanEntity(title=target.nameWithoutExtension,filePath=target.absolutePath,pageCount=pages,sizeBytes=target.length())
       } catch(error:Exception) { target.delete();throw error }
      }
     }.onSuccess { dao.insert(it) }.onFailure { alert=it.localizedMessage ?: "Unable to import one of the selected files." }
    }
   }
  }
  val scanLauncher=rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()){result->
   if(result.resultCode==RESULT_OK&&result.data!=null){
    val data=GmsDocumentScanningResult.fromActivityResultIntent(result.data)
    val pdfUri=data?.pdf?.uri
    if(pdfUri!=null){
     lifecycleScope.launch {
      runCatching {
       withContext(Dispatchers.IO) {
        val target=File(filesDir,"Scan_"+System.currentTimeMillis()+".pdf")
        try {
         contentResolver.openInputStream(pdfUri)?.use { input -> target.outputStream().use { output -> input.copyTo(output) } } ?: error("The scanner PDF could not be opened.")
         check(target.exists() && target.length()>0) { "The scanner returned an empty PDF." }
         ScanEntity(title=target.nameWithoutExtension,filePath=target.absolutePath,pageCount=data?.pdf?.pageCount?:1,sizeBytes=target.length())
        } catch(error:Throwable) { target.delete();throw error }
       }
      }.onSuccess { dao.insert(it) }.onFailure { alert=it.localizedMessage ?: "Could not save scanned PDF." }
     }
    } else {
     val pages=data?.pages.orEmpty()
     if(pages.isNotEmpty()) lifecycleScope.launch {
      val filter=ScanPreferences(this@MainActivity).settings.first().filter
      pages.forEachIndexed { index,page ->
       val target=File(filesDir,"Scan_"+System.currentTimeMillis()+"_"+(index+1)+".jpg")
       runCatching {
        withContext(Dispatchers.IO) {
         contentResolver.openInputStream(page.imageUri)?.use{input->target.outputStream().use{input.copyTo(it)}} ?: error("Could not read scanned page "+(index+1)+".")
         check(target.exists()&&target.length()>0) { "Scanned page "+(index+1)+" was empty." }
         ScanImageProcessor.applyFilter(target,filter)
         ScanEntity(title=target.nameWithoutExtension,filePath=target.absolutePath,pageCount=1,sizeBytes=target.length())
        }
       }.onSuccess { dao.insert(it) }.onFailure { target.delete();alert=it.localizedMessage ?: "Could not save scanned page." }
      }
     } else alert="The scanner returned no PDF or page images."
    }
   }
  }
  fun launchDocumentScanner(){lifecycleScope.launch{val preferences=ScanPreferences(context).settings.first();GmsDocumentScanning.getClient(ScannerHelper.options(preferences.format)).getStartScanIntent(this@MainActivity).addOnSuccessListener{sender->scanLauncher.launch(IntentSenderRequest.Builder(sender).build())}.addOnFailureListener{alert=it.localizedMessage?: "Unable to start document scanner."}}}
  fun share(item:ScanEntity){val file=File(item.filePath);if(file.exists()){val uri=androidx.core.content.FileProvider.getUriForFile(context,"com.scanpro.app.provider",file);val send=Intent(Intent.ACTION_SEND).apply{type=when(file.extension.lowercase()) { "jpg","jpeg"->"image/jpeg";"png"->"image/png";else->"application/pdf" };putExtra(Intent.EXTRA_STREAM,uri);addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)};startActivity(Intent.createChooser(send,"Share scan"))}else alert="This file is no longer available."}
  fun shareMany(items:List<ScanEntity>){
   val files=items.map { File(it.filePath) }.filter { it.exists() && it.isFile }
   if(files.isEmpty()){alert="None of the selected files are available.";return}
   runCatching {
    val uris=ArrayList<Uri>(files.map { file -> androidx.core.content.FileProvider.getUriForFile(context,"com.scanpro.app.provider",file) })
    val types=files.map { file -> when(file.extension.lowercase()) { "jpg","jpeg"->"image/jpeg";"png"->"image/png";"pdf"->"application/pdf";else->"application/octet-stream" } }.distinct()
    val send=Intent(Intent.ACTION_SEND_MULTIPLE).apply {
     type=if(types.size==1) types.first() else "*/*"
     putParcelableArrayListExtra(Intent.EXTRA_STREAM,uris)
     addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
     clipData=android.content.ClipData.newUri(contentResolver,"ScanPro documents",uris.first()).also { clip -> uris.drop(1).forEach { clip.addItem(android.content.ClipData.Item(it)) } }
    }
    startActivity(Intent.createChooser(send,"Share ${files.size} documents"))
    if(files.size!=items.size) alert="${items.size-files.size} missing files were skipped."
   }.onFailure { alert=it.localizedMessage ?: "Could not share selected documents." }
  }
  fun renameScan(item:ScanEntity,newTitle:String){lifecycleScope.launch{
   runCatching {
    withContext(Dispatchers.IO) {
     val source=File(item.filePath)
     check(source.exists()) { "Original file is missing." }
     val clean=newTitle.trim().filter { it.isLetterOrDigit() || it==' ' || it=='-' || it=='_' }.take(80).trim().ifBlank { item.title }
     val suffix=if(source.extension.isNotBlank()) "."+source.extension else ""
     var target=File(source.parentFile,clean+"_"+item.id+suffix)
     if(target.absolutePath!=source.absolutePath && target.exists()) target=File(source.parentFile,clean+"_"+item.id+"_"+System.currentTimeMillis()+suffix)
     if(target.absolutePath!=source.absolutePath) {
      if(!source.renameTo(target)) { source.copyTo(target,overwrite=false); check(source.delete()) { "Renamed copy was saved but the old file could not be removed." } }
     }
     Triple(clean,target.absolutePath,target.length())
    }
   }.onSuccess { (name,path,size)->dao.renameAndMove(item.id,name,path,size) }.onFailure { alert=it.localizedMessage ?: "Could not rename this file." }
  }}
  fun duplicate(item:ScanEntity){lifecycleScope.launch{
   runCatching {
    withContext(Dispatchers.IO) {
     val source=File(item.filePath);check(source.exists()){ "Original file is missing." }
     val copy=File(filesDir,"Copy_"+System.currentTimeMillis()+"_"+source.name)
     source.copyTo(copy,overwrite=false);copy.absolutePath to copy.length()
    }
   }.onSuccess { (path,size)->dao.insert(item.copy(id=0,title=item.title+" copy",filePath=path,sizeBytes=size,createdAt=System.currentTimeMillis())) }.onFailure{alert=it.localizedMessage?: "Could not duplicate this file."}
  }}

  MaterialTheme(colorScheme=lightColorScheme(
   primary=Color(0xFF252525),
   onPrimary=Color.White,
   primaryContainer=Color(0xFFFFE58A),
   onPrimaryContainer=Color(0xFF28210A),
   secondary=Color(0xFFB58A00),
   onSecondary=Color.White,
   secondaryContainer=Color(0xFFFFF1C2),
   onSecondaryContainer=Color(0xFF332800),
   background=Color(0xFFFFFEFA),
   surface=Color(0xFFFFFFFF),
   surfaceVariant=Color(0xFFF4F1E8),
   onSurface=Color(0xFF191919),
   onSurfaceVariant=Color(0xFF66635B)
  )){
   Scaffold(
    containerColor=Color(0xFFFFFEFA),
    bottomBar={if(route=="home") NavigationBar(containerColor=Color.White,contentColor=Color(0xFF252525)) {
     listOf("Scan","Files","Settings").forEach{n->
      NavigationBarItem(
       selected=tab==n,
       onClick={tab=n},
       icon={Icon(when(n){"Files"->Icons.Default.Folder;"Settings"->Icons.Default.Settings;else->Icons.Default.DocumentScanner},null)},
       label={Text(n)},
       colors=NavigationBarItemDefaults.colors(
        selectedIconColor=Color(0xFF252525),
        selectedTextColor=Color(0xFF252525),
        indicatorColor=Color(0xFFFFE58A),
        unselectedIconColor=Color(0xFF777777),
        unselectedTextColor=Color(0xFF777777)
       )
      )
     }
    }}
   ){padding->
    Box(Modifier.fillMaxSize().padding(padding)){
     when{
      route=="scanner"->ScannerScreen(onCancel={route="home"},onStartScan={launchDocumentScanner()})
      route=="qr"->QrScannerScreen(onBack={route="home"},onResult={qrValue=it;alert="QR_RESULT"})
      route=="pdf"->PdfViewerScreen(selected,{route="home"},{scans.firstOrNull{it.filePath==selected}?.let{share(it)}},appSettings.language)
      tab=="Files"->FilesScreen(scans,onImport={importLauncher.launch(arrayOf("application/pdf","image/jpeg","image/png"))},onOpen={selected=it;route="pdf"},onDelete={item->deleteItem=item},onDeleteMany={items->deleteItems=items},onShareMany={items->shareMany(items)},onRename={renameItem=it;renameText=it.title},onShare={share(it)},onDuplicate={duplicate(it)})
      tab=="Settings"->SettingsScreen()
      else->HomeScreen(scans,onScan={route="scanner"},onQr={route="qr"},onOpen={selected=it;route="pdf"})
     }
    }
   }
   if(alert=="QR_RESULT"&&qrValue!=null){AlertDialog(onDismissRequest={alert=null;qrValue=null},title={Text("Code detected")},text={Text(qrValue.orEmpty())},confirmButton={Row{TextButton(onClick={val clip=android.content.ClipData.newPlainText("Scanned code",qrValue);(getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager).setPrimaryClip(clip);alert=null;qrValue=null}){Text("Copy")};TextButton(onClick={val value=qrValue.orEmpty();if(value.startsWith("http://")||value.startsWith("https://"))startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(value))) else alert="This code is text, not a web link."}){Text("Open")};TextButton(onClick={val send=Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,qrValue)};startActivity(Intent.createChooser(send,"Share code"));alert=null;qrValue=null}){Text("Share")}}})}
   else if(alert!=null){AlertDialog(onDismissRequest={alert=null},title={Text("ScanPro")},text={Text(alert.orEmpty())},confirmButton={TextButton(onClick={alert=null}){Text("OK")}})}
   deleteItem?.let { item ->
    AlertDialog(onDismissRequest={deleteItem=null},title={Text("Delete document?")},text={Text("This permanently deletes \""+item.title+"\" and its saved file from ScanPro.")},confirmButton={TextButton(onClick={
     lifecycleScope.launch {
      runCatching {
       withContext(Dispatchers.IO) { File(item.filePath).let { if(it.exists()) check(it.delete()) { "Could not delete the document file." } } }
       dao.delete(item.id)
      }.onFailure { alert=it.localizedMessage ?: "Could not delete this document." }
     }
     deleteItem=null
    }) { Text("Delete",color=MaterialTheme.colorScheme.error) }},dismissButton={TextButton(onClick={deleteItem=null}){Text("Cancel")}})
   }
   if(deleteItems.isNotEmpty()) AlertDialog(onDismissRequest={deleteItems=emptyList()},title={Text("Delete ${deleteItems.size} documents?")},text={Text("This permanently deletes the selected documents and their saved files from ScanPro.")},confirmButton={TextButton(onClick={
    val items=deleteItems
    deleteItems=emptyList()
    lifecycleScope.launch {
     runCatching {
      withContext(Dispatchers.IO) { items.forEach { item -> val file=File(item.filePath);if(file.exists()) check(file.delete()) { "Could not delete ${file.name}." } } }
      dao.deleteMany(items.map { it.id })
     }.onFailure { alert=it.localizedMessage ?: "Could not delete the selected documents." }
    }
   }) { Text("Delete",color=MaterialTheme.colorScheme.error) }},dismissButton={TextButton(onClick={deleteItems=emptyList()}) { Text("Cancel") }})
   renameItem?.let{item->AlertDialog(onDismissRequest={renameItem=null},title={Text("Rename scan")},text={OutlinedTextField(renameText,{renameText=it},label={Text("File name")},singleLine=true)},confirmButton={TextButton(onClick={renameScan(item,renameText);renameItem=null}){Text("Save")}},dismissButton={TextButton(onClick={renameItem=null}){Text("Cancel")}})}
  }
 }
}