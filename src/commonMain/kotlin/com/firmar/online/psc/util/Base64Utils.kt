package com.firmar.online.psc.util

/**
 * Utilidades para trabajar con Base64
 */
expect object Base64Utils {
    /**
     * Codifica un array de bytes a Base64
     * 
     * @param bytes Array de bytes a codificar
     * @return String en formato Base64
     */
    fun encode(bytes: ByteArray): String
    
    /**
     * Decodifica un string Base64 a un array de bytes
     * 
     * @param base64 String en formato Base64
     * @return Array de bytes decodificado
     */
    fun decode(base64: String): ByteArray
    
    /**
     * Valida si un string está en formato Base64 válido
     * 
     * @param base64 String a validar
     * @return true si es un Base64 válido
     */
    fun isValid(base64: String): Boolean
}