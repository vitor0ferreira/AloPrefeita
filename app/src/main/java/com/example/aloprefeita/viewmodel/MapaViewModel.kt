package com.example.aloprefeita.viewmodel

import android.annotation.SuppressLint
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aloprefeita.model.Alerta
import com.example.aloprefeita.network.AloPrefeitaApi
import com.google.android.gms.location.FusedLocationProviderClient
import com.mapbox.geojson.Point
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject

@HiltViewModel
class MapaViewModel @Inject constructor(
    private val fusedLocationClient: FusedLocationProviderClient,
    private val api: AloPrefeitaApi // Injeção do Retrofit
) : ViewModel() {

    // 1. Estado da localização do usuário (Mapbox)
    private val _localizacaoUsuario = MutableStateFlow<Point?>(null)
    val localizacaoUsuario: StateFlow<Point?> = _localizacaoUsuario.asStateFlow()

    // 2. Estado para armazenar os pinos do mapa vindos do banco de dados
    private val _alertas = MutableStateFlow<List<Alerta>>(emptyList())
    val alertas: StateFlow<List<Alerta>> = _alertas.asStateFlow()

    // 3. Estado reativo para gerenciar o comportamento do botão "Enviar" no formulário
    private val _statusEnvio = MutableStateFlow<StatusEnvio>(StatusEnvio.Ocioso)
    val statusEnvio: StateFlow<StatusEnvio> = _statusEnvio.asStateFlow()

    init {
        // Busca os problemas já reportados assim que o app abre
        buscarAlertas()
    }

    @SuppressLint("MissingPermission")
    fun buscarLocalizacaoAtual() {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                _localizacaoUsuario.value = Point.fromLngLat(location.longitude, location.latitude)
            }
        }
    }

    private fun buscarAlertas() {
        viewModelScope.launch {
            try {
                val resultado = api.getAlertas()
                _alertas.value = resultado
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Função que empacota os dados para o Fastify
    fun enviarNovoAlerta(
        categoria: String,
        descricao: String,
        fotoUri: String
    ) {
        val coordenada = _localizacaoUsuario.value ?: return
        _statusEnvio.value = StatusEnvio.Carregando // Trava o botão e exibe o spinner

        viewModelScope.launch {
            try {
                val mediaTypeText = "text/plain".toMediaTypeOrNull()

                // Mapeamento exato dos campos obrigatórios exigidos pelo backend
                val titleBody = "Ocorrência: $categoria".toRequestBody(mediaTypeText)
                val descBody = descricao.toRequestBody(mediaTypeText)
                val catBody = categoria.toRequestBody(mediaTypeText)
                val latBody = coordenada.latitude().toString().toRequestBody(mediaTypeText)
                val lngBody = coordenada.longitude().toString().toRequestBody(mediaTypeText)
                val userBody = "962f4a0e-8f1a-40c4-a8a8-f5525cab2abb".toRequestBody(mediaTypeText) // ID temporário

                // Transformando a foto salva no cache em MultipartBody para envio
                val uri = Uri.parse(fotoUri)
                val file = File(uri.path!!)
                val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                val fotoBody = MultipartBody.Part.createFormData("photo", file.name, requestFile)

                // Disparo da requisição via Retrofit
                val response = api.enviarAlerta(
                    title = titleBody,
                    description = descBody,
                    category = catBody,
                    latitude = latBody,
                    longitude = lngBody,
                    userId = userBody,
                    foto = fotoBody
                )

                Log.d("UPLOAD_API", "Código da resposta POST: ${response.code()}")

                if (response.isSuccessful) {
                    _statusEnvio.value = StatusEnvio.Sucesso
                    // Limpeza de memória: exclui a foto do aparelho após o envio
                    if (file.exists()) file.delete()
                    // Atualiza o mapa silenciosamente para o novo pino aparecer
                    buscarAlertas()
                } else {
                    val erroBody = response.errorBody()?.string()
                    Log.e("UPLOAD_API", "Erro do Fastify: $erroBody")
                    _statusEnvio.value = StatusEnvio.Erro("Erro na API: ${response.code()}")
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("UPLOAD_API", "A requisição fahluo no bloco catch ${e.message}", e)
                _statusEnvio.value = StatusEnvio.Erro("Falha na conexão com o servidor")
            }
        }
    }

    fun resetarStatusEnvio() {
        _statusEnvio.value = StatusEnvio.Ocioso
    }
}

// Controle rigoroso dos estados da UI (Máquina de Estados)
sealed class StatusEnvio {
    object Ocioso : StatusEnvio()
    object Carregando : StatusEnvio()
    object Sucesso : StatusEnvio()
    data class Erro(val mensagem: String) : StatusEnvio()
}