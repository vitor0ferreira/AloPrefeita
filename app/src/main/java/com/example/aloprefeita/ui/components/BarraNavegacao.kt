package com.example.aloprefeita.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun BarraNavegacao() {
    var itemSelecionado by remember { mutableIntStateOf(0) }

    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Filled.LocationOn, contentDescription = "Mapa") },
            label = { Text("Mapa") },
            selected = itemSelecionado == 0,
            onClick = { itemSelecionado = 0 }
        )
        NavigationBarItem(
            icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Relatórios") },
            label = { Text("Relatórios") },
            selected = itemSelecionado == 1,
            onClick = { itemSelecionado = 1 }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.AccountCircle, contentDescription = "Perfil") },
            label = { Text("Perfil") },
            selected = itemSelecionado == 2,
            onClick = { itemSelecionado = 2 }
        )
    }
}