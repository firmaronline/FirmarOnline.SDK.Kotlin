package com.firmar.online.psc.service

import com.firmar.online.psc.config.PscConfig
import io.ktor.client.*
import kotlinx.serialization.json.Json

/**
 * Servicio para gestión de dispositivos
 */
class DeviceService(
    httpClient: HttpClient,
    config: PscConfig,
    json: Json
) : BaseService(httpClient, config, json) {

    /**
     * Obtiene los dispositivos registrados para un usuario
     * 
     * @param userId ID del usuario
     * @return Lista de dispositivos
     */
    suspend fun getUserDevices(userId: String): List<Any> {
        // Implementación simulada
        return emptyList()
    }
}