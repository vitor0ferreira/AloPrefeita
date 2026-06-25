package com.example.aloprefeita.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BotaoCategorias(
    expandido: Boolean,
    onClickPrincipal: () -> Unit,
    onCategoriaClique: (String) -> Unit
) {
    // Animação para rotacionar o ícone de "+" para parecer um "X" quando expandido
    val rotacaoAnima by animateFloatAsState(if (expandido) 45f else 0f, label = "rotação")

    Column(
        horizontalAlignment = Alignment.End
    ) {
        // Opções secundárias que aparecem com animação fluida para cima
        AnimatedVisibility(visible = expandido) {
            Column(horizontalAlignment = Alignment.End) {
                SmallFloatingActionButton(
                    onClick = { onCategoriaClique("Vias") },
                    containerColor = Color(0xFFF3F4F6),
                ) {
                    Text("🚧 Vias", modifier = Modifier.rotate(0f).padding(10.dp, 4.dp), fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))

                SmallFloatingActionButton(
                    onClick = { onCategoriaClique("Iluminação") },
                    containerColor = Color(0xFFF3F4F6),
                ) {
                    Text("💡 Luz", modifier = Modifier.rotate(0f).padding(10.dp, 4.dp), fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))

                SmallFloatingActionButton(
                    onClick = { onCategoriaClique("Limpeza") },
                    containerColor = Color(0xFFF3F4F6),
                ) {
                    Text("🌿 Limpeza", modifier = Modifier.rotate(0f).padding(10.dp, 4.dp), fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        // Botão Principal de "+" (Laranja de destaque)
        FloatingActionButton(
            onClick = onClickPrincipal,
            containerColor = Color(0xFFFF6B00), // Cor laranja vibrante
            contentColor = Color.White
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Adicionar Alerta",
                modifier = Modifier.rotate(rotacaoAnima) // Aplica a animação de rotação
            )
        }
    }
}