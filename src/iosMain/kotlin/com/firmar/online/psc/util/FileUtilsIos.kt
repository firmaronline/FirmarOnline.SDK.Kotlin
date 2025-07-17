package com.firmar.online.psc.util

import platform.Foundation.*
import platform.UniformTypeIdentifiers.*

/**
 * Implementación iOS de FileUtils
 */
actual object FileUtils {
    /**
     * Detecta el tipo MIME de un archivo
     * 
     * @param filePath Ruta del archivo
     * @return Tipo MIME del archivo
     */
    actual fun detectContentType(filePath: String): String {
        val extension = filePath.substringAfterLast('.', "")
        
        // En iOS 14+ podemos usar UTType
        if (NSProcessInfo.processInfo.isOperatingSystemAtLeastVersion(NSOperatingSystemVersion(14u, 0u, 0u))) {
            val utType = UTType.typeWithFilenameExtension(extension)
            return utType?.preferredMIMEType ?: "application/octet-stream"
        }
        
        // Fallback para versiones anteriores
        return when (extension.lowercase()) {
            "pdf" -> "application/pdf"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "gif" -> "image/gif"
            "txt" -> "text/plain"
            "html", "htm" -> "text/html"
            "json" -> "application/json"
            "xml" -> "application/xml"
            "zip" -> "application/zip"
            "doc" -> "application/msword"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "xls" -> "application/vnd.ms-excel"
            "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            "ppt" -> "application/vnd.ms-powerpoint"
            "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            else -> "application/octet-stream"
        }
    }
    
    /**
     * Convierte un archivo a Base64
     * 
     * @param filePath Ruta del archivo
     * @return Contenido del archivo en Base64
     */
    actual fun fileToBase64(filePath: String): String {
        val fileManager = NSFileManager.defaultManager
        val data = fileManager.contentsAtPath(filePath) ?: return ""
        return data.base64EncodedStringWithOptions(0u)
    }
    
    /**
     * Guarda bytes en un archivo
     * 
     * @param bytes Bytes a guardar
     * @param filePath Ruta del archivo
     */
    actual fun saveBytes(bytes: ByteArray, filePath: String) {
        val data = bytes.toNSData()
        data.writeToFile(filePath, true)
    }
    
    // Extensión privada para conversión de tipos
    private fun ByteArray.toNSData(): NSData {
        return NSData.create(bytes = this.refTo(0), length = this.size.toULong())
    }
}