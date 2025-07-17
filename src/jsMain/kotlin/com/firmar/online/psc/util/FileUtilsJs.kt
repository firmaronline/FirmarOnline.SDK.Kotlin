package com.firmar.online.psc.util

/**
 * Implementación JavaScript de FileUtils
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
        // En JavaScript, esta función debe ser implementada por el usuario
        // ya que depende del entorno (Node.js, navegador, etc.)
        throw UnsupportedOperationException(
            "fileToBase64 no está implementado en JavaScript. " +
            "Usa la API File o FileReader del navegador, o fs en Node.js."
        )
    }
    
    /**
     * Guarda bytes en un archivo
     * 
     * @param bytes Bytes a guardar
     * @param filePath Ruta del archivo
     */
    actual fun saveBytes(bytes: ByteArray, filePath: String) {
        // En JavaScript, esta función debe ser implementada por el usuario
        // ya que depende del entorno (Node.js, navegador, etc.)
        throw UnsupportedOperationException(
            "saveBytes no está implementado en JavaScript. " +
            "Usa la API Blob y URL.createObjectURL en el navegador, o fs en Node.js."
        )
    }
}