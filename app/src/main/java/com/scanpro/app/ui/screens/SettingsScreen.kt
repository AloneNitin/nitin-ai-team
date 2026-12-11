package com.scanpro.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable fun SettingsScreen(){var filter by remember{mutableStateOf("Color")};var format by remember{mutableStateOf("PDF")};var auto by remember{mutableStateOf(true)};var language by remember{mutableStateOf("English")};Column(Modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){Text("Settings",style=MaterialTheme.typography.headlineLarge);Text("Default Filter");Row{listOf("Color","B&W").forEach{FilterChip(filter==it,{filter=it},label={Text(it)})}};Text("Default Save Format");Row{listOf("PDF","JPG").forEach{FilterChip(format==it,{format=it},label={Text(it)})}};Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("Auto Capture");Switch(auto,{auto=it})};Text("Language");listOf("English","Hindi","Punjabi").forEach{Row{RadioButton(language==it,{language=it});Text(it)}};HorizontalDivider();Text("ScanPro • Version 1.0");Text("Scans are stored locally. Sharing occurs only when you choose to share a file.")}}