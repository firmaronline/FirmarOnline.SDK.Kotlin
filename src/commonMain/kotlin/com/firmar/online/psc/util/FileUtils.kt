package com.firmar.online.psc.util

/**
 * Utilidades para trabajar con archivos
 */
expect object FileUtils {
    /**
     * Detecta el tipo MIME de un archivo
     * 
     * @param filePath Ruta del archivo
     * @return Tipo MIME del archivo
     */
    fun detectContentType(filePath: String): String
    
    /**
     * Convierte un archivo a Base64
     * 
     * @param filePath Ruta del archivo
     * @return Contenido del archivo en Base64
     */
    fun fileToBase64(filePath: String): String
    
    /**
     * Guarda bytes en un archivo
     * 
     * @param bytes Bytes a guardar
     * @param filePath Ruta del archivo
     */
    fun saveBytes(bytes: ByteArray, filePath: String)
}