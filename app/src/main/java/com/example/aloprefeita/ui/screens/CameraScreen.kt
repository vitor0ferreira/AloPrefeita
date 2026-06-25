package com.example.aloprefeita.ui.screens

import android.Manifest
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import android.content.Context
import android.net.Uri
import androidx.camera.core.ImageCaptureException
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(
    categoria: String, // Recebemos a categoria escolhida para mostrar na tela
    onFechar: () -> Unit,
    onFotoTirada: (String) -> Unit // URI da foto aqui
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    // Controlador para capturar a imagem
    val imageCapture = remember { ImageCapture.Builder().build() }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    if (cameraPermissionState.status.isGranted) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

            // 1. O Visor da Câmera (Preview)
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val previewView = PreviewView(ctx)

                    // Configuração assíncrona do CameraX
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()

                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }

                        // Lente Traseira
                        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                        try {
                            cameraProvider.unbindAll() // Limpa configurações anteriores
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                imageCapture
                            )
                        } catch (e: Exception) {
                            Log.e("CameraScreen", "Erro ao abrir câmera", e)
                        }
                    }, ContextCompat.getMainExecutor(ctx))

                    previewView
                }
            )

            // 2. Interface Sobreposta (Textos e Botões)

            // Botão de Fechar e Título (Topo)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onFechar) {
                    Icon(Icons.Filled.Close, contentDescription = "Fechar", tint = Color.White)
                }
                Text(
                    text = "Reportando: $categoria",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape).padding(horizontal = 16.dp, vertical = 8.dp)
                )
                Spacer(modifier = Modifier.width(48.dp)) // Apenas para equilibrar o layout
            }

            // Botão de Captura (Fundo)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 64.dp)
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.3f))
                    .border(4.dp, Color.White, CircleShape)
                    .clickable {
                        // 🚀 Dispara a função de salvar a foto
                        tirarFoto(
                            imageCapture = imageCapture,
                            context = context,
                            executor = cameraExecutor,
                            onFotoSalva = { uri ->
                                onFotoTirada(uri.toString())
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // Miolo do botão
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }
    } else {
        // Tela de aviso caso o usuário não dê permissão
        Box(modifier = Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            Text("Permissão de câmera necessária.", color = Color.White)
        }
    }
}

// Função auxiliar para tirar e salvar a foto no cache do app
private fun tirarFoto(
    imageCapture: ImageCapture,
    context: Context,
    executor: java.util.concurrent.Executor,
    onFotoSalva: (Uri) -> Unit
) {
    // 1. Cria um nome de arquivo único baseado na data/hora
    val nomeArquivo = SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.US).format(System.currentTimeMillis()) + ".jpg"

    // 2. Aponta para a pasta de cache do app (limpa automaticamente pelo Android se faltar espaço)
    val arquivoFoto = File(context.cacheDir, nomeArquivo)
    val outputOptions = ImageCapture.OutputFileOptions.Builder(arquivoFoto).build()

    // 3. Pede para a lente capturar e salvar
    imageCapture.takePicture(
        outputOptions,
        executor,
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                val uriSalva = Uri.fromFile(arquivoFoto)
                // Volta para a thread principal (UI) para fazer a navegação
                ContextCompat.getMainExecutor(context).execute {
                    onFotoSalva(uriSalva)
                }
            }

            override fun onError(exception: ImageCaptureException) {
                Log.e("CameraScreen", "Erro ao salvar foto: ${exception.message}", exception)
            }
        }
    )
}