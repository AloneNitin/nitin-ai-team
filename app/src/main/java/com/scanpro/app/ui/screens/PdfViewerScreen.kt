package com.scanpro.app.ui.screens
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import java.io.File
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun PdfViewerScreen(path:String,onBack:()->Unit,onShare:()->Unit){var pages by remember{mutableStateOf<List<Bitmap>>(emptyList())};LaunchedEffect(path){pages=runCatching{val fd=ParcelFileDescriptor.open(File(path),ParcelFileDescriptor.MODE_READ_ONLY);val r=PdfRenderer(fd);val list=(0 until r.pageCount).map{i->val p=r.openPage(i);val b=Bitmap.createBitmap(p.width*2,p.height*2,Bitmap.Config.ARGB_8888);p.render(b,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);p.close();b};r.close();fd.close();list}.getOrDefault(emptyList())};Scaffold(topBar={TopAppBar(title={Text(File(path).name)},navigationIcon={IconButton(onClick=onBack){Icon(Icons.Default.ArrowBack,null)}},actions={IconButton(onClick=onShare){Icon(Icons.Default.Share,null)}})}){pad->LazyColumn(Modifier.fillMaxSize().padding(pad)){items(pages.size){i->var scale by remember{mutableFloatStateOf(1f)};val state=rememberTransformableState{z,_,_->scale=(scale*z).coerceIn(1f,5f)};Image(pages[i].asImageBitmap(),null,Modifier.fillMaxWidth().padding(8.dp).graphicsLayer(scaleX=scale,scaleY=scale).transformable(state))}}}}