package com.firmar.online.psc.util

import com.firmar.online.psc.model.SimpleDocumentSet
import java.util.regex.Pattern

/**
 * Utilidades de validación para el SDK PSC.
 * 
 * Proporciona funciones para validar datos antes de enviarlos a la API,
 * ayudando a detectar errores comunes antes de realizar las peticiones.
 */
object ValidationUtils {
    
    private val EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )
    
    private val PHONE_PATTERN = Pattern.compile(
        "^[+]?[0-9]{9,15}$"
    )
    
    /**
     * Valida que una dirección de email sea válida.
     * 
     * ## Ejemplo:
     * ```kotlin
     * if (ValidationUtils.isValidEmail("usuario@example.com")) {
     *     // Email válido
     * } else {
     *     throw IllegalArgumentException("Email inválido")
     * }
     * ```
     * 
     * @param email Dirección de email a validar
     * @return true si el email es válido
     */
    fun isValidEmail(email: String?): Boolean {
        return email != null && EMAIL_PATTERN.matcher(email).matches()
    }
    
    /**
     * Valida que un número de teléfono sea válido.
     * 
     * Acepta formatos internacionales con o sin prefijo +.
     * 
     * ## Ejemplo:
     * ```kotlin
     * ValidationUtils.isValidPhoneNumber("+34123456789") // true
     * ValidationUtils.isValidPhoneNumber("123456789") // true
     * ValidationUtils.isValidPhoneNumber("123") // false
     * ```
     * 
     * @param phoneNumber Número de teléfono a validar
     * @return true si el número es válido
     */
    fun isValidPhoneNumber(phoneNumber: String?): Boolean {
        return phoneNumber != null && PHONE_PATTERN.matcher(phoneNumber).matches()
    }
    
    /**
     * Valida que un nombre no esté vacío y tenga una longitud razonable.
     * 
     * @param name Nombre a validar
     * @return true si el nombre es válido
     */
    fun isValidName(name: String?): Boolean {
        return name != null && name.trim().length in 2..100
    }
    
    /**
     * Valida que un ID de documento/sobre tenga el formato correcto.
     * 
     * Los IDs de PSC suelen ser strings hexadecimales de 32 caracteres.
     * 
     * @param id ID a validar
     * @return true si el ID tiene formato válido
     */
    fun isValidDocumentSetId(id: String?): Boolean {
        return id != null && id.matches(Regex("^[A-Fa-f0-9]{32}$"))
    }
    
    /**
     * Valida que el contenido base64 de un PDF sea válido.
     * 
     * Verifica tanto el formato base64 como que el contenido sea un PDF.
     * 
     * @param base64Content Contenido base64 a validar
     * @return true si es un PDF válido en base64
     */
    fun isValidPdfBase64(base64Content: String?): Boolean {
        if (base64Content.isNullOrBlank()) return false
        
        return try {
            if (!FileUtils.isValidBase64(base64Content)) return false
            
            val bytes = FileUtils.base64ToBytes(base64Content)
            val header = String(bytes.take(5).toByteArray())
            header.startsWith("%PDF-")
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Valida un sobre simple antes de enviarlo a la API.
     * 
     * Verifica todos los campos requeridos y sus formatos.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val errors = ValidationUtils.validateSimpleDocumentSet(documentSet)
     * if (errors.isNotEmpty()) {
     *     throw IllegalArgumentException("Errores de validación: ${errors.joinToString()}")
     * }
     * ```
     * 
     * @param documentSet Sobre a validar
     * @return Lista de errores encontrados (vacía si es válido)
     */
    fun validateSimpleDocumentSet(documentSet: SimpleDocumentSet): List<String> {
        val errors = mutableListOf<String>()
        
        // Validar nombre del sobre
        if (documentSet.documentSetName.isNullOrBlank()) {
            errors.add("El nombre del sobre es requerido")
        } else if (documentSet.documentSetName.length > 200) {
            errors.add("El nombre del sobre no puede exceder 200 caracteres")
        }
        
        // Validar email del remitente
        if (!isValidEmail(documentSet.senderMail)) {
            errors.add("El email del remitente no es válido: ${documentSet.senderMail}")
        }
        
        // Validar nombre del remitente
        if (!isValidName(documentSet.senderName)) {
            errors.add("El nombre del remitente no es válido")
        }
        
        // Validar documento
        documentSet.document.let { document ->
            if (document.name.isNullOrBlank()) {
                errors.add("El nombre del documento es requerido")
            }
            
            if (!isValidPdfBase64(document.b64PDFContent)) {
                errors.add("El contenido del documento no es un PDF válido en base64")
            }
        }
        
        // Validar destinatario
        documentSet.recipient.let { recipient ->
            if (!isValidName(recipient.name)) {
                errors.add("El nombre del destinatario no es válido")
            }
            
            if (!isValidEmail(recipient.email)) {
                errors.add("El email del destinatario no es válido: ${recipient.email}")
            }
            
            // Validar número de teléfono si está presente
            recipient.phoneNumber?.let { phone ->
                if (!isValidPhoneNumber(phone)) {
                    errors.add("El número de teléfono del destinatario no es válido: $phone")
                }
            }
        }
        
        // Validar configuración de expiración
        if (documentSet.expirationDaysTimeout != null && documentSet.expirationDaysTimeout <= 0) {
            errors.add("Los días de expiración deben ser mayor a 0")
        }
        
        return errors
    }
    
    /**
     * Valida que una URL sea válida.
     * 
     * @param url URL a validar
     * @return true si la URL es válida
     */
    fun isValidUrl(url: String?): Boolean {
        return try {
            url != null && java.net.URL(url).toURI() != null
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Valida que una API key tenga el formato correcto.
     * 
     * Las API keys de PSC suelen ser UUIDs o strings alfanuméricos.
     * 
     * @param apiKey API key a validar
     * @return true si tiene formato válido
     */
    fun isValidApiKey(apiKey: String?): Boolean {
        return apiKey != null && apiKey.length >= 20 && apiKey.matches(Regex("^[A-Za-z0-9-]+$"))
    }
    
    /**
     * Sanitiza un string removiendo caracteres peligrosos.
     * 
     * Útil para limpiar inputs del usuario antes de enviarlos a la API.
     * 
     * @param input String a sanitizar
     * @return String sanitizado
     */
    fun sanitizeString(input: String?): String {
        return input?.trim()
            ?.replace(Regex("[<>\"'&]"), "")
            ?.take(1000) // Limitar longitud
            ?: ""
    }
    
    /**
     * Valida rangos de coordenadas para widgets de firma.
     * 
     * @param x Coordenada X
     * @param y Coordenada Y
     * @param width Ancho
     * @param height Alto
     * @return true si las coordenadas son válidas
     */
    fun isValidWidgetCoordinates(x: Int?, y: Int?, width: Int?, height: Int?): Boolean {
        return x != null && y != null && width != null && height != null &&
               x >= 0 && y >= 0 && width > 0 && height > 0 &&
               x <= 2000 && y <= 2000 && width <= 500 && height <= 200
    }
    
    /**
     * Resultado de validación con detalles.
     */
    data class ValidationResult(
        val isValid: Boolean,
        val errors: List<String> = emptyList(),
        val warnings: List<String> = emptyList()
    ) {
        /**
         * Lanza una excepción si la validación falló.
         */
        fun throwIfInvalid() {
            if (!isValid) {
                throw IllegalArgumentException("Errores de validación: ${errors.joinToString("; ")}")
            }
        }
    }
    
    /**
     * Realiza una validación completa de un sobre simple.
     * 
     * @param documentSet Sobre a validar
     * @return Resultado detallado de la validación
     */
    fun validateSimpleDocumentSetDetailed(documentSet: SimpleDocumentSet): ValidationResult {
        val errors = validateSimpleDocumentSet(documentSet)
        val warnings = mutableListOf<String>()
        
        // Agregar advertencias
        if (documentSet.description.isNullOrBlank()) {
            warnings.add("Se recomienda agregar una descripción al sobre")
        }
        
        if (documentSet.expirationDaysTimeout == null) {
            warnings.add("No se especificó tiempo de expiración, se usará el valor por defecto")
        }
        
        return ValidationResult(
            isValid = errors.isEmpty(),
            errors = errors,
            warnings = warnings
        )
    }
}