package com.scanpro.app.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.scanpro.app.ui.components.CaptureButton
import com.scanpro.app.ui.components.ScanOverlay
@Composable fun ScannerScreen(onCancel:()->Unit,onStartScan:()->Unit){Box(Modifier.fillMaxSize().background(Color.Black)){ScanOverlay();Row(Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(16.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){TextButton(onClick=onCancel){Text("Cancel",color=Color.White)};Text("AUTO",color=Color(0xFFFFD60A));Icon(Icons.Default.FlashOff,null,tint=Color.White)};Text("Google ML Kit provides live document detection, crop, rotate and enhancement tools.",Modifier.align(Alignment.Center).padding(30.dp),color=Color.White);Row(Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(26.dp),horizontalArrangement=Arrangement.SpaceAround,verticalAlignment=Alignment.CenterVertically){IconButton(onClick=onStartScan){Icon(Icons.Default.PhotoLibrary,null,tint=Color.White)};CaptureButton(onStartScan);TextButton(onClick=onStartScan){Text("Color",color=Color.White)}}}}