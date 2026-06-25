package com.example.aloprefeita.ui.components

import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalhesAlertaBottomSheet(
    alerta: com.example.aloprefeita.model.Alerta,
    sheetState: SheetState,
    onDismiss: () -> Unit
) {
    var enderecoFormatado by remember { mutableStateOf("Buscando endereço...") }
    val context = LocalContext.current

    // Busca o nome da rua baseado na coordenada do pino
    LaunchedEffect(alerta) {
        val geocoder = Geocoder(context, Locale.getDefault())
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocation(alerta.latitude, alerta.longitude, 1) { addresses ->
                    enderecoFormatado = addresses.firstOrNull()?.thoroughfare ?: "Endereço não encontrado"
                }
            } else {
                withContext(Dispatchers.IO) {
                    val addresses = geocoder.getFromLocation(alerta.latitude, alerta.longitude, 1)
                    enderecoFormatado = addresses?.firstOrNull()?.thoroughfare ?: "Endereço não encontrado"
                }
            }
        } catch (e: Exception) {
            Log.e("Erro", "Erro ao transformar coordenadas em endereço: ${e.message}", e)
            enderecoFormatado = "Coordenadas: ${alerta.latitude}, ${alerta.longitude}"
        }
    }

    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = onDismiss,
        containerColor = Color(0xFFF4F0F4), // Fundo levemente arroxeado/cinza da sua imagem
        dragHandle = null // Removemos a barrinha de puxar para a foto encostar no topo absoluto
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // 1. A IMAGEM DE TOPO (Estilo Edge-to-Edge)
            val fotoUrl = alerta.photos.firstOrNull()
            if (fotoUrl != null) {
                AsyncImage(
                    model = fotoUrl,
                    contentDescription = "Foto do problema",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                // Caso o problema não tenha foto
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(Color.LightGray)
                )
            }

            // 2. CONTEÚDO DE TEXTO
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Título
                Text(
                    text = alerta.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF2D2D2D)
                )

                // Endereço (Subtítulo)
                Text(
                    text = enderecoFormatado,
                    fontSize = 14.sp,
                    color = Color(0xFF5A5A5A),
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                // Descrição
                Text(
                    text = alerta.description ?: "Sem descrição fornecida pelo usuário.",
                    fontSize = 15.sp,
                    color = Color(0xFF4A4A4A),
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // 3. BOTÕES LADO A LADO
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Botão Esquerdo (Já foi resolvido)
                    OutlinedButton(
                        onClick = { /* TODO: Lógica de curtir/resolver no backend */ },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF1E7B22)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF333333) // Texto escuro
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF1E7B22), // Verde
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Resolvido", fontSize = 14.sp)
                    }

                    // Botão Direito (Apoiar)
                    Button(
                        onClick = { /* TODO: Lógica de apoiar no backend */ },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF3B82F6) // Azul fiel à imagem
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.ThumbUp, // Ícone que lembra o "Apoiar"
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Apoiar", fontSize = 14.sp)
                    }
                }
            }
        }
    }
}