package com.example.aloprefeita.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.core.content.ContextCompat
import android.Manifest
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.aloprefeita.ui.components.BarraNavegacao
import com.example.aloprefeita.ui.components.BotaoCategorias
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.mapbox.geojson.Point
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import com.example.aloprefeita.viewmodel.MapaViewModel
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.Style
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.style.MapStyle
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.createPointAnnotationManager
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import com.google.gson.JsonObject
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt
import com.example.aloprefeita.R
import com.example.aloprefeita.ui.components.DetalhesAlertaBottomSheet

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MapaScreen(
    viewModel: MapaViewModel = hiltViewModel(),
    onAbrirCamera: (String) -> Unit
) {

    var pointManager by remember { mutableStateOf<PointAnnotationManager?>(null) }
    val alertas by viewModel.alertas.collectAsState()
    var alertaSelecionado by remember { mutableStateOf<com.example.aloprefeita.model.Alerta?>(null) }

    // 1. Configuração do Estado do Mapa
    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            zoom(14.0)
            center(Point.fromLngLat(-47.9385, -19.7456)) // Fallback inicial
            pitch(0.0)
            bearing(0.0)
        }
    }

    // Estado local para saber se o menu de categorias do FAB está aberto
    var isMenuExpandido by remember { mutableStateOf(false) }

    // 2. Gerenciamento de Permissão de GPS
    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    // Observa a localização vinda do ViewModel
    val localizacaoUsuario by viewModel.localizacaoUsuario.collectAsState()

    // 3. Efeitos Colaterais (Side Effects)
    LaunchedEffect(Unit) {
        if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    LaunchedEffect(locationPermissionState.status.isGranted) {
        if (locationPermissionState.status.isGranted) {
            viewModel.buscarLocalizacaoAtual()
        }
    }

    // 🚀 Fase 2: Cria os pontos e atribui a imagem invisível
    LaunchedEffect(alertas, pointManager) {
        val manager = pointManager ?: return@LaunchedEffect

        manager.deleteAll()

        // Garante que não vamos tentar desenhar uma lista vazia
        if (alertas.isNotEmpty()) {
            val pointOptionsList = alertas.map { alerta ->
                val point = Point.fromLngLat(alerta.longitude, alerta.latitude)

                val dadosExtras = JsonObject().apply { addProperty("id", alerta.id) }

                PointAnnotationOptions()
                    .withPoint(point)
                    .withIconImage("pino_alerta") // 🚀 Aqui damos o "rosto" para o ponto!
                    .withIconSize(1.5)
                    .withData(dadosExtras)// Aumentamos 50% o tamanho nativo para ficar visível
            }

            manager.create(pointOptionsList)

            // 🚀 Escuta o clique em qualquer pino do mapa
            manager.addClickListener { annotation ->
                val idClicado = annotation.getData()?.asJsonObject?.get("id")?.asString
                // Encontra o alerta correspondente na lista e abre o Modal
                alertaSelecionado = alertas.find { it.id == idClicado }
                true // Retorna true para avisar que o clique foi processado
            }
        }
    }

    // Quando a localização mudar, movemos a câmera suavemente
    LaunchedEffect(localizacaoUsuario) {
        localizacaoUsuario?.let { point ->
            mapViewportState.flyTo(
                cameraOptions = CameraOptions.Builder()
                    .center(point)
                    .zoom(15.0)
                    .build(),
                animationOptions = MapAnimationOptions.mapAnimationOptions {
                    duration(2000)
                }
            )
        }
    }

    Scaffold(
        bottomBar = {
            BarraNavegacao() // Pluga a nossa barra inferior
        },
        floatingActionButton = {
            BotaoCategorias(
                expandido = isMenuExpandido,
                onClickPrincipal = { isMenuExpandido = !isMenuExpandido },
                onCategoriaClique = { categoria ->
                    isMenuExpandido = false
                    onAbrirCamera(categoria)
                }
            )
        },
        floatingActionButtonPosition = FabPosition.End // Posiciona no canto inferior direito
    ) { paddingValues ->

        // O Box serve para garantir que o mapa ocupe o fundo e aplique o padding do Scaffold
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val context = LocalContext.current

            MapboxMap(
                modifier = Modifier.fillMaxSize(),
                mapViewportState = mapViewportState,
                style = { MapStyle(style = Style.MAPBOX_STREETS) },
                logo = { Logo(Modifier.padding(start = 8.dp, bottom = 16.dp)) },
                attribution = { Attribution(Modifier.padding(start = 8.dp, bottom = 16.dp)) }
            ) {

                // 🚀 Fase 1: Inicializa o Gerente e registra a imagem no mapa
                MapEffect(Unit) { mapView ->

                    // Espera o estilo de ruas do Mapbox carregar e substitui o ícone nele
                    mapView.mapboxMap.getStyle { style ->
                        // Pega o desenho nativo do Android e transforma em Bitmap
                        val bitmap = getBitmapFromVectorDrawable(context, R.drawable.ic_pin_alerta)

                        if (bitmap != null) {
                            style.addImage("pino_alerta", bitmap)
                        }

                        val annotationApi = mapView.annotations
                        pointManager = annotationApi.createPointAnnotationManager()
                    }
                }
            }

            val sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true // 🚀 Esta é a chave: Pula o estado parcial
            )

            alertaSelecionado?.let { alerta ->
                DetalhesAlertaBottomSheet(
                    alerta = alerta,
                    sheetState = sheetState,
                    onDismiss = {
                        // Quando o usuário arrastar a gaveta para baixo, limpamos o estado
                        alertaSelecionado = null
                    }
                )
            }
        }
    }
}

// Função de apoio para transformar vetor em Bitmap para o Mapbox
fun getBitmapFromVectorDrawable(context: Context, drawableId: Int): Bitmap? {
    val drawable = ContextCompat.getDrawable(context, drawableId) ?: return null

    // Cria uma tela em branco com o tamanho do ícone
    val bitmap = createBitmap(drawable.intrinsicWidth, drawable.intrinsicHeight)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)

    // 🚀 Opcional: Pinta o ícone com a cor laranja do seu app
    drawable.setTint("#FFFF6B00".toColorInt())

    drawable.draw(canvas)
    return bitmap
}