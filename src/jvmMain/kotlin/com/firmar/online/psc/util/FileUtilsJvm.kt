package com.firmar.online.psc.util

import java.io.File
import java.nio.file.Files
import java.nio.file.Paths

/**
 * Implementación JVM de FileUtils
 */
actual object FileUtils {
    /**
     * Detecta el tipo MIME de un archivo
     * 
     * @param filePath Ruta del archivo
     * @return Tipo MIME del archivo
     */
    actual fun detectContentType(filePath: String): String {
        return try {
            Files.probeContentType(Paths.get(filePath)) ?: "application/octet-stream"
        } catch (e: Exception) {
            "application/octet-stream"
        }
    }
    
    /**
     * Convierte un archivo a Base64
     * 
     * @param filePath Ruta del archivo
     * @return Contenido del archivo en Base64
     */
    actual fun fileToBase64(filePath: String): String {
        val bytes = File(filePath).readBytes()
        return Base64Utils.encode(bytes)
    }
    
    /**
     * Guarda bytes en un archivo
     * 
     * @param bytes Bytes a guardar
     * @param filePath Ruta del archivo
     */
    actual fun saveBytes(bytes: ByteArray, filePath: String) {
        File(filePath).writeBytes(bytes)
    }
}