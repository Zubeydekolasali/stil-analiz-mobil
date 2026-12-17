package com.example.stilanaliz

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stilanaliz.ui.theme.StilAnalizTheme
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StilAnalizTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { icBosluk ->
                    AnaEkran(modifier = Modifier.padding(icBosluk))
                }
            }
        }
    }
}

@Composable
fun AnaEkran(modifier: Modifier = Modifier, vm: MainViewModel = viewModel()) {
    val durum by vm.durum.collectAsState()
    val context = LocalContext.current
    var kameraUri by remember { mutableStateOf<Uri?>(null) }

    // Galeriden fotoğraf seçici
    val galeriAcici = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) vm.fotoSecildi(uri)
    }

    // Kamera ile fotoğraf çekici
    val kameraAcici = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { basarili ->
        val uri = kameraUri
        if (basarili && uri != null) vm.fotoSecildi(uri)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "👗 Stil Analiz",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        OutlinedButton(
            onClick = { vm.baglantiyiKontrolEt() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sunucu bağlantısını test et")
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    val dosya = File(context.cacheDir, "kamera_foto.jpg")
                    val uri = FileProvider.getUriForFile(
                        context, "${context.packageName}.fileprovider", dosya
                    )
                    kameraUri = uri
                    kameraAcici.launch(uri)
                },
                modifier = Modifier.weight(1f)
            ) { Text("📷 Kamera") }

            Button(
                onClick = {
                    galeriAcici.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.weight(1f)
            ) { Text("🖼️ Galeri") }
        }

        durum.secilenFoto?.let { foto ->
            Text("Seçilen fotoğraf", fontWeight = FontWeight.SemiBold)
            Image(
                bitmap = foto.asImageBitmap(),
                contentDescription = "Seçilen fotoğraf",
                modifier = Modifier.fillMaxWidth().heightIn(max = 350.dp),
                contentScale = ContentScale.Fit
            )
            Button(
                onClick = { vm.analizEt() },
                enabled = !durum.yukleniyor,
                modifier = Modifier.fillMaxWidth()
            ) { Text("🔍 Analiz Et") }
        }

        if (durum.yukleniyor) {
            CircularProgressIndicator()
        }

        Text(text = durum.mesaj, style = MaterialTheme.typography.bodyLarge)

        durum.islenmisFoto?.let { foto ->
            Text("Sunucuda işlenmiş fotoğraf (OpenCV)", fontWeight = FontWeight.SemiBold)
            Image(
                bitmap = foto.asImageBitmap(),
                contentDescription = "İşlenmiş fotoğraf",
                modifier = Modifier.fillMaxWidth().heightIn(max = 350.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}