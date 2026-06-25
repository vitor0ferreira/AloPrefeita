package com.example.aloprefeita.ui

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.aloprefeita.ui.screens.CameraScreen
import com.example.aloprefeita.ui.screens.FormularioScreen
import com.example.aloprefeita.ui.screens.MapaScreen
import com.example.aloprefeita.ui.screens.PerfilScreen
import com.example.aloprefeita.ui.screens.RelatorioScreen

@Composable
fun AloPrefeitaNavigation() {
    // Cria o controlador de rotas (que guarda o histórico para o botão "Voltar" do celular funcionar)
    val navController = rememberNavController()

    // O NavHost define a rota inicial ("mapa") e todas as rotas possíveis
    NavHost(navController = navController, startDestination = "mapa") {

        // Rota 1: Tela Inicial (Mapa)
        composable("mapa") {
            MapaScreen(
                onAbrirCamera = { categoriaSelecionada ->
                    // Navega injetando a categoria na URL da rota
                    navController.navigate("camera/$categoriaSelecionada")
                },
            )
        }

        // Rota 2: Tela da Câmera (Recebendo parâmetro dinâmico)
        composable(
            route = "camera/{categoria}",
            arguments = listOf(navArgument("categoria") { type = NavType.StringType })
        ) { backStackEntry ->
            // Extrai a variável da "URL"
            val categoria = backStackEntry.arguments?.getString("categoria") ?: "Problema"

            CameraScreen(
                categoria = categoria,
                onFechar = { navController.popBackStack() },
                onFotoTirada = { uriDaFoto ->
                    val uriCodificada = Uri.encode(uriDaFoto)
                    navController.navigate("formulario/$categoria?fotoUri=$uriCodificada"){
                        popUpTo("camera/$categoria") { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "formulario/{categoria}?fotoUri={fotoUri}",
            arguments = listOf(
                navArgument("categoria") {type = NavType.StringType },
                navArgument("fotoUri") {
                    type = NavType.StringType
                    nullable = true // Pode ser nulo por segurança
                }
            )
        ){ backStackEntry ->
            val categoria = backStackEntry.arguments?.getString("categoria") ?: "Problema"
            val fotoUri = backStackEntry.arguments?.getString("fotoUri")

            FormularioScreen(
                categoria = categoria,
                fotoUri = fotoUri,
                onVoltar = { navController.popBackStack() },
                onEnviar = {
                    navController.navigate("mapa"){
                        popUpTo("mapa") { inclusive = true }
                    }
                }
            )
        }

        composable("relatorio") {
            RelatorioScreen(onVoltar = { navController.popBackStack() })
        }
        composable("perfil") {
            PerfilScreen(onVoltar = { navController.popBackStack() })
        }
    }
}