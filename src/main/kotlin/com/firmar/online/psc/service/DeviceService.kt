package com.firmar.online.psc.service

import com.firmar.online.psc.config.PscConfig
import com.firmar.online.psc.model.UserDevice
import io.ktor.client.*
import kotlinx.serialization.json.Json

/**
 * Servicio para gestión de dispositivos de firma digital.
 * 
 * Este servicio permite consultar y gestionar los dispositivos registrados
 * para firma digital con certificados, incluyendo tarjetas inteligentes,
 * tokens USB y certificados en la nube.
 * 
 * ## Funcionalidades:
 * - Consulta de dispositivos registrados
 * - Información de certificados disponibles
 * - Estado de dispositivos
 * 
 * @param httpClient Cliente HTTP configurado
 * @param config Configuración del servicio PSC
 * @param json Configuración de serialización JSON
 */
class DeviceService(
    httpClient: HttpClient,
    config: PscConfig,
    json: Json
) : BaseService(httpClient, config, json) {
    
    /**
     * Lista todos los dispositivos de firma registrados para el usuario.
     * 
     * Devuelve información de todos los dispositivos disponibles para
     * realizar firmas digitales, incluyendo:
     * - Tarjetas inteligentes
     * - Tokens USB
     * - Certificados en la nube
     * - HSMs (Hardware Security Modules)
     * 
     * ## Ejemplo:
     * ```kotlin
     * val devices = client.devices.listUserDevices()
     * devices.forEach { device ->
     *     println("Dispositivo: ${device.alias}")
     *     println("ID: ${device.deviceId}")
     * }
     * ```
     * 
     * ## Casos de uso:
     * - Mostrar dispositivos disponibles al usuario
     * - Validar que el usuario tiene dispositivos configurados
     * - Seleccionar dispositivo específico para firma
     * 
     * @return Lista de dispositivos registrados
     * @throws PscApiException si hay errores de API
     * @throws PscNetworkException si hay problemas de conectividad
     * @see UserDevice
     */
    suspend fun listUserDevices(): List<UserDevice> {
        return get("/PSC/v40/Device")
    }
    
    /**
     * Obtiene información detallada de un dispositivo específico.
     * 
     * Devuelve información completa de un dispositivo, incluyendo
     * certificados disponibles y su estado actual.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val device = client.devices.getDevice(deviceId)
     * println("Dispositivo: ${device.alias}")
     * println("Estado: ${if (device.isActive) "Activo" else "Inactivo"}")
     * ```
     * 
     * @param deviceId ID único del dispositivo
     * @return Información detallada del dispositivo
     * @throws PscApiException si el dispositivo no existe
     * @throws PscNetworkException si hay problemas de conectividad
     */
    suspend fun getDevice(deviceId: String): UserDevice {
        return get("/PSC/v40/Device/$deviceId")
    }
}