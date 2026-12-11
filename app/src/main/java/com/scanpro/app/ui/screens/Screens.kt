package com.scanpro.app.ui.screens

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun HomeScreen(scans: List<ScanEntity>, onScan: () -> Unit, onQr: () -> Unit, onOpen: (String) -> Unit) {
 Column(Modifier.fillMaxSize().padding(20.dp)) {
  Text("ScanPro", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
  Text("Turn paper into digital documents", color = MaterialTheme.colorScheme.onSurfaceVariant)
  Spacer(Modifier.height(24.dp))
  Button(onClick=onScan, modifier=Modifier.fillMaxWidth().height(58.dp)) { Icon(Icons.Default.DocumentScanner,null); Spacer(Modifier.width(10.dp)); Text("Scan document") }
  OutlinedButton(onClick=onQr, modifier=Modifier.fillMaxWidth().height(54.dp)) { Icon(Icons.Default.QrCodeScanner,null); Spacer(Modifier.width(10.dp)); Text("Scan QR code") }
  Spacer(Modifier.height(24.dp))
  Text("Recent scans", style=MaterialTheme.typography.titleLarge, fontWeight=FontWeight.SemiBold)
  if(scans.isEmpty()) Text("Your scanned documents will appear here.", modifier=Modifier.padding(top=16.dp), color=MaterialTheme.colorScheme.onSurfaceVariant)
  scans.take(6).forEach { item -> ListItem(headlineContent={Text(item.title)}, supportingContent={Text("${item.pageCount} pages · ${File(item.filePath).length()/1024} KB")}, leadingContent={Icon(Icons.Default.PictureAsPdf,null)}, modifier=Modifier.clickable{onOpen(item.filePath)}) }
 }
}

@Composable
fun ScannerScreen(onCancel: () -> Unit, onStartScan: () -> Unit) {
 Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.Center) {
  Icon(Icons.Default.DocumentScanner,null,Modifier.size(76.dp),tint=MaterialTheme.colorScheme.primary)
  Spacer(Modifier.height(18.dp)); Text("Document scanner",style=MaterialTheme.typography.headlineMedium)
  Text("Use automatic edge detection, crop and enhance pages, then save as PDF.", modifier=Modifier.padding(vertical=12.dp), color=MaterialTheme.colorScheme.onSurfaceVariant)
  Button(onClick=onStartScan,modifier=Modifier.fillMaxWidth()){Text("Open camera scanner")}
  TextButton(onClick=onCancel){Text("Cancel")}
 }
}

@Composable
fun QrScannerScreen(onBack: () -> Unit, onResult: (String) -> Unit) {
 var value by remember { mutableStateOf("") }
 Column(Modifier.fillMaxSize().padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
  Icon(Icons.Default.QrCodeScanner,null,Modifier.size(72.dp),tint=MaterialTheme.colorScheme.primary)
  Text("QR & barcode",style=MaterialTheme.typography.headlineMedium)
  Text("Live camera scanning is not connected in this build. You can test a decoded value here.",color=MaterialTheme.colorScheme.onSurfaceVariant)
  OutlinedTextField(value,{value=it},label={Text("Decoded text or URL")},modifier=Modifier.fillMaxWidth())
  Button(onClick={if(value.isNotBlank())onResult(value)},enabled=value.isNotBlank(),modifier=Modifier.fillMaxWidth()){Text("Show result")}
  TextButton(onClick=onBack){Text("Back")}
 }
}

@Composable
fun PdfViewerScreen(path: String, onBack: () -> Unit, onShare: () -> Unit) {
 Column(Modifier.fillMaxSize().padding(20.dp)) {
  Row(verticalAlignment=Alignment.CenterVertically){IconButton(onClick=onBack){Icon(Icons.Default.ArrowBack,null)}; Text(File(path).name,style=MaterialTheme.typography.titleMedium)}
  Spacer(Modifier.height(20.dp))
  Icon(Icons.Default.PictureAsPdf,null,Modifier.size(64.dp),tint=MaterialTheme.colorScheme.primary)
  Text("PDF saved",style=MaterialTheme.typography.headlineSmall)
  Text(path,color=MaterialTheme.colorScheme.onSurfaceVariant)
  Spacer(Modifier.height(16.dp))
  Button(onClick=onShare,modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.Share,null);Text("Share PDF")}
 }
}

@Composable
fun FilesScreen(scans: List<ScanEntity>, onOpen:(String)->Unit, onDelete:(ScanEntity)->Unit, onRename:(ScanEntity)->Unit, onShare:(ScanEntity)->Unit) {
 var query by remember { mutableStateOf("") }
 var sort by remember { mutableStateOf("Newest") }
 val visible=scans.filter{it.title.contains(query,true)}.let{if(sort=="Name")it.sortedBy{f->f.title.lowercase()} else it.sortedByDescending{f->f.createdAt}}
 Column(Modifier.fillMaxSize().padding(16.dp)) {
  Text("Your files",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold)
  OutlinedTextField(query,{query=it},modifier=Modifier.fillMaxWidth(),label={Text("Search files")},leadingIcon={Icon(Icons.Default.Search,null)},singleLine=true)
  Row(verticalAlignment=Alignment.CenterVertically){Text("Sort by");Spacer(Modifier.width(8.dp));FilterChip(selected=sort=="Newest",onClick={sort="Newest"},label={Text("Newest")});Spacer(Modifier.width(8.dp));FilterChip(selected=sort=="Name",onClick={sort="Name"},label={Text("Name")})}
  LazyColumn { items(visible,key={it.id}) { item -> Card(Modifier.fillMaxWidth().padding(vertical=4.dp)) { Column {
   ListItem(headlineContent={Text(item.title)},supportingContent={Text("${item.pageCount} pages · ${item.sizeBytes/1024} KB")},leadingContent={Icon(Icons.Default.PictureAsPdf,null)},modifier=Modifier.clickable{onOpen(item.filePath)})
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End){TextButton(onClick={onShare(item)}){Text("Share")};TextButton(onClick={onRename(item)}){Text("Rename")};TextButton(onClick={onDelete(item)}){Text("Delete")}}
  } } } }
 }
}

@Composable
fun SettingsScreen() {
 val context= LocalContext.current
 val repo= remember { ScanPreferences(context) }
 val scope= rememberCoroutineScope()
 val settings by repo.settings.collectAsState(initial=ScanSettings())
 Column(Modifier.fillMaxSize().padding(20.dp)) {
  Text("Settings",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold)
  Spacer(Modifier.height(16.dp))
  Text("Default scan filter",style=MaterialTheme.typography.titleMedium)
  Row { listOf("Color","Grayscale","B&W").forEach { v->FilterChip(selected=settings.filter==v,onClick={scope.launch{repo.update(settings.copy(filter=v))}},label={Text(v)},modifier=Modifier.padding(end=6.dp)) } }
  Spacer(Modifier.height(12.dp))
  Text("Default file format",style=MaterialTheme.typography.titleMedium)
  Row { listOf("PDF","JPEG").forEach { v->FilterChip(selected=settings.format==v,onClick={scope.launch{repo.update(settings.copy(format=v))}},label={Text(v)},modifier=Modifier.padding(end=6.dp)) } }
  HorizontalDivider(Modifier.padding(vertical=12.dp))
  Text("Language",style=MaterialTheme.typography.titleMedium)
  listOf("English","हिन्दी","ਪੰਜਾਬੀ").forEach { v->Row(verticalAlignment=Alignment.CenterVertically){RadioButton(selected=settings.language==v,onClick={scope.launch{repo.update(settings.copy(language=v))}});Text(v)} }
  HorizontalDivider(Modifier.padding(vertical=12.dp))
  Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("Auto capture preference");Text("Remember this preference for supported scanner flows",style=MaterialTheme.typography.bodySmall)};Switch(checked=settings.autoCapture,onCheckedChange={v->scope.launch{repo.update(settings.copy(autoCapture=v))}})}
  Spacer(Modifier.height(20.dp));Text("ScanPro · Version 1.0",color=MaterialTheme.colorScheme.onSurfaceVariant)
 }
}
