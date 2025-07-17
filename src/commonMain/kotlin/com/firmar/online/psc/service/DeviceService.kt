package com.firmar.online.psc.service

import com.firmar.online.psc.config.PscConfig
import io.ktor.client.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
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
    suspend fun getUserDevices(userId: String): List<Device> {
        return get("api/v1/users/$userId/devices")
    }
    
    /**
     * Registra un nuevo dispositivo para un usuario
     * 
     * @param userId ID del usuario
     * @param deviceInfo Información del dispositivo
     * @return ID del dispositivo registrado
     */
    suspend fun registerDevice(userId: String, deviceInfo: DeviceRegistration): String {
        return post<DeviceRegistration, String>("api/v1/users/$userId/devices", deviceInfo)
    }
    
    /**
     * Elimina un dispositivo registrado
     * 
     * @param userId ID del usuario
     * @param deviceId ID del dispositivo
     * @return true si se eliminó correctamente
     */
    suspend fun deleteDevice(userId: String, deviceId: String): Boolean {
        val endpoint = "api/v1/users/$userId/devices/$deviceId"
        return try {
            val response = httpClient.delete("$baseUrl/$endpoint") {
                header("Authorization", authHeader)
            }
            handleResponse<Boolean>(response)
        } catch (e: Exception) {
            when (e) {
                is com.firmar.online.psc.exception.PscApiException, 
                is com.firmar.online.psc.exception.PscNetworkException, 
                is com.firmar.online.psc.exception.PscSerializationException -> throw e
                else -> throw com.firmar.online.psc.exception.PscNetworkException("Error de red: ${e.message}", e)
            }
        }
    }
}

/**
 * Información de un dispositivo
 */
@Serializable
data class Device(
    @SerialName("deviceId")
    val deviceId: String,
    
    @SerialName("name")
    val name: String,
    
    @SerialName("type")
    val type: String,
    
    @SerialName("lastUsed")
    val lastUsed: String? = null,
    
    @SerialName("status")
    val status: DeviceStatus
)

/**
 * Estado de un dispositivo
 */
@Serializable
enum class DeviceStatus {
    @SerialName("ACTIVE")
    ACTIVE,
    
    @SerialName("INACTIVE")
    INACTIVE,
    
    @SerialName("PENDING")
    PENDING
}

/**
 * Información para registrar un dispositivo
 */
@Serializable
data class DeviceRegistration(
    @SerialName("name")
    val name: String,
    
    @SerialName("type")
    val type: String,
    
    @SerialName("publicKey")
    val publicKey: String
)