package com.example.aloprefeita.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import android.os.Build
import android.location.Address
import android.location.Geocoder
import android.util.Log
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.aloprefeita.viewmodel.MapaViewModel
import com.example.aloprefeita.viewmodel.StatusEnvio
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioScreen(
    categoria: String,
    fotoUri: String?,
    onVoltar: () -> Unit,
    onEnviar: () -> Unit,
    viewModel: MapaViewModel = hiltViewModel()
) {
    var descricao by remember { mutableStateOf("") }
    var enderecoFormatado by remember { mutableStateOf("Buscando endereço atual...") }

    val context = LocalContext.current
    val localizacao by viewModel.localizacaoUsuario.collectAsState()
    val statusEnvio by viewModel.statusEnvio.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.buscarLocalizacaoAtual()
    }

    LaunchedEffect(statusEnvio) {
        if (statusEnvio is StatusEnvio.Sucesso) {
            viewModel.resetarStatusEnvio() // Limpa para a próxima vez
            onEnviar() // Fecha a tela do formulário
        }
    }

    // 🚀 Efeito disparado assim que a tela abre ou a localização muda
    LaunchedEffect(localizacao) {
        localizacao?.let { point ->
            Log.d("GEOCODER", "📍 Coordenada recebida: ${point.latitude()}, ${point.longitude()}")

            if (!Geocoder.isPresent()) {
                enderecoFormatado = "Serviço de endereço indisponível no aparelho."
                Log.e("GEOCODER", "❌ Geocoder.isPresent() retornou false!")
                return@let // Para a execução aqui
            }

            val geocoder = Geocoder(context, Locale.getDefault())

            // Verifica se o aparelho roda Android 13 (API 33) ou superior
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Nova API (Assíncrona por natureza, não precisa de Dispatchers.IO)
                geocoder.getFromLocation(
                    point.latitude(),
                    point.longitude(),
                    1,
                    object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            Log.d("GEOCODER", "✅ Resposta API Nova recebida")
                            enderecoFormatado = if (addresses.isNotEmpty()) {
                                addresses[0].getAddressLine(0) ?: "Endereço desconhecido"
                            } else {
                                "Não foi possível localizar a rua."
                            }
                        }

                        override fun onError(errorMessage: String?) {
                            enderecoFormatado = "Erro na rede ao buscar endereço."
                        }
                    }
                )
            } else {
                // API Antiga (Para Android 12 ou inferior)
                withContext(Dispatchers.IO) {
                    try {
                        @Suppress("DEPRECATION") // Esconde o warning, pois estamos tratando a versão
                        val enderecos = geocoder.getFromLocation(point.latitude(), point.longitude(), 1)

                        if (!enderecos.isNullOrEmpty()) {
                            enderecoFormatado = enderecos[0].getAddressLine(0) ?: "Endereço desconhecido"
                        } else {
                            enderecoFormatado = "Não foi possível localizar a rua."
                        }
                        Log.d("GEOCODER", "✅ Resposta API Velha recebida")
                    } catch (e: Exception) {
                        enderecoFormatado = "Erro ao buscar endereço: $e"
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Revisar Alerta") },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            // Botão fixo na parte inferior
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp, 8.dp)
                    .navigationBarsPadding()
            ) {
                Button(
                    onClick = {
                        if (fotoUri != null && localizacao != null) {
                            viewModel.enviarNovoAlerta(
                                categoria = categoria,
                                descricao = descricao,
                                fotoUri = fotoUri
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (statusEnvio is StatusEnvio.Carregando) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(28.dp))
                    } else {
                        Text("Enviar para a Prefeitura")
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {

                // 🚀 Aqui entra o carregamento da imagem real com o Coil
                if (fotoUri != null) {
                    AsyncImage(
                        model = fotoUri,
                        contentDescription = "Evidência do problema reportado",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)), // Bordas arredondadas embaixo
                        contentScale = ContentScale.Crop // Corta a foto para preencher o espaço (estilo Instagram)
                    )
                } else {
                    // Fallback de segurança (caso a foto falhe por algum motivo bizarro)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .background(Color.LightGray)
                            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Erro ao carregar a foto 📷", color = Color.DarkGray)
                    }
                }

            Column(modifier = Modifier.padding(16.dp)) {
                // Badge da Categoria
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFF3F4F6),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Text(
                        text = categoria,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF6B00)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Color.Gray)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = enderecoFormatado, color = Color.Gray)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Campo de Descrição
                Text("Descrição (Opcional)", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    placeholder = { Text("Adicione detalhes sobre o problema...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFF6B00)
                    )
                )
            }
        }
    }
}