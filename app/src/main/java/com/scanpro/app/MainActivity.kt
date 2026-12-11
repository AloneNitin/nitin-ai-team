package com.scanpro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { ScanProApp() } }
}

@Composable private fun ScanProApp() {
 var page by remember { mutableStateOf("Home") }
 MaterialTheme(colorScheme=lightColorScheme(background=Color.White,surface=Color.White)) {
  Scaffold(bottomBar={NavigationBar { listOf("Scan","Files","Settings").forEach { label -> NavigationBarItem(selected=page==label,onClick={page=label},icon={Icon(when(label){"Files"->Icons.Default.Folder;"Settings"->Icons.Default.Settings;else->Icons.Default.DocumentScanner},null)},label={Text(label)}) } }}) { pad ->
   when(page) {
    "Scan" -> Column(Modifier.fillMaxSize().background(Color.White).padding(pad).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) { Text("ScanPro",style=MaterialTheme.typography.headlineLarge); Button(onClick={},modifier=Modifier.fillMaxWidth().height(110.dp)){Icon(Icons.Default.DocumentScanner,null);Spacer(Modifier.width(8.dp));Text("Scan Document")}; OutlinedButton(onClick={},modifier=Modifier.fillMaxWidth().height(90.dp)){Icon(Icons.Default.QrCodeScanner,null);Spacer(Modifier.width(8.dp));Text("Scan QR Code")};Text("Recent Scans",style=MaterialTheme.typography.titleLarge);Text("Your scans will appear here.") }
    "Files" -> Column(Modifier.padding(pad).padding(20.dp)){Text("Files",style=MaterialTheme.typography.headlineLarge);Text("Your saved PDFs and images will appear here.")}
    else -> Column(Modifier.padding(pad).padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){Text("Settings",style=MaterialTheme.typography.headlineLarge);Text("Default Filter: Color / B&W");Text("Default Format: PDF / JPG");Text("Auto Capture");Text("Language: English / Hindi / Punjabi");Text("ScanPro • Version 1.0")}
   }
  }
 }
}
