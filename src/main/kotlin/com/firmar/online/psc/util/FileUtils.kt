package com.firmar.online.psc.util

import java.io.File
import java.util.*

/**
 * Utilidades avanzadas para manejo de archivos en el contexto del SDK PSC.
 * 
 * Proporciona funciones para conversión de formatos, validación de archivos,
 * detección de tipos MIME y operaciones comunes con documentos.
 */
object FileUtils {
    
    /**
     * Convierte un archivo a string base64.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val base64Content = FileUtils.fileToBase64(File("documento.pdf"))
     * // Usar en documentSet
     * document {
     *     name = "documento.pdf"
     *     b64PDFContent = base64Content
     * }
     * ```
     * 
     * @param file Archivo a convertir
     * @return Contenido del archivo codificado en base64
     * @throws IllegalArgumentException si el archivo no existe o no es válido
     */
    fun fileToBase64(file: File): String {
        require(file.exists()) { "El archivo no existe: ${file.absolutePath}" }
        require(file.isFile) { "La ruta no es un archivo: ${file.absolutePath}" }
        require(file.canRead()) { "No se puede leer el archivo: ${file.absolutePath}" }
        
        return Base64.getEncoder().encodeToString(file.readBytes())
    }
    
    /**
     * Convierte un archivo a string base64 usando la ruta del archivo.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val base64Content = FileUtils.fileToBase64("documentos/contrato.pdf")
     * ```
     * 
     * @param filePath Ruta del archivo a convertir
     * @return Contenido del archivo codificado en base64
     * @throws IllegalArgumentException si el archivo no existe o no es válido
     */
    fun fileToBase64(filePath: String): String {
        return fileToBase64(File(filePath))
    }
    
    /**
     * Convierte un array de bytes a string base64.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val pdfBytes = generatePdfBytes()
     * val base64 = FileUtils.bytesToBase64(pdfBytes)
     * ```
     * 
     * @param bytes Array de bytes a convertir
     * @return Contenido codificado en base64
     */
    fun bytesToBase64(bytes: ByteArray): String {
        return Base64.getEncoder().encodeToString(bytes)
    }
    
    /**
     * Convierte string base64 a array de bytes.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val signedBytes = FileUtils.base64ToBytes(base64Content)
     * File("documento_firmado.pdf").writeBytes(signedBytes)
     * ```
     * 
     * @param base64 String en formato base64
     * @return Array de bytes decodificado
     * @throws IllegalArgumentException si el base64 no es válido
     */
    fun base64ToBytes(base64: String): ByteArray {
        require(isValidBase64(base64)) { "El string base64 no es válido" }
        return Base64.getDecoder().decode(base64)
    }
    
    /**
     * Detecta el tipo MIME de un archivo basado en su extensión.
     * 
     * Soporta los formatos más comunes utilizados en documentos de firma.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val mimeType = FileUtils.detectContentType("contrato.pdf")
     * println(mimeType) // "application/pdf"
     * ```
     * 
     * @param fileName Nombre del archivo con extensión
     * @return Tipo MIME del archivo
     */
    fun detectContentType(fileName: String): String {
        val extension = getFileExtension(fileName).lowercase()
        
        return when (extension) {
            // Documentos PDF
            "pdf" -> "application/pdf"
            
            // Documentos Microsoft Office
            "doc" -> "application/msword"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "xls" -> "application/vnd.ms-excel"
            "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            "ppt" -> "application/vnd.ms-powerpoint"
            "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            
            // Documentos OpenOffice/LibreOffice
            "odt" -> "application/vnd.oasis.opendocument.text"
            "ods" -> "application/vnd.oasis.opendocument.spreadsheet"
            "odp" -> "application/vnd.oasis.opendocument.presentation"
            
            // Imágenes
            "png" -> "image/png"
            "jpg", "jpeg" -> "image/jpeg"
            "gif" -> "image/gif"
            "bmp" -> "image/bmp"
            "tiff", "tif" -> "image/tiff"
            "svg" -> "image/svg+xml"
            
            // Texto
            "txt" -> "text/plain"
            "rtf" -> "application/rtf"
            "csv" -> "text/csv"
            
            // Archivos comprimidos
            "zip" -> "application/zip"
            "rar" -> "application/x-rar-compressed"
            "7z" -> "application/x-7z-compressed"
            
            // Por defecto
            else -> "application/octet-stream"
        }
    }
    
    /**
     * Obtiene la extensión de un archivo.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val extension = FileUtils.getFileExtension("documento.pdf")
     * println(extension) // "pdf"
     * ```
     * 
     * @param fileName Nombre del archivo
     * @return Extensión del archivo (sin el punto)
     */
    fun getFileExtension(fileName: String): String {
        if (fileName.isBlank()) return ""
        
        val lastDotIndex = fileName.lastIndexOf('.')
        return if (lastDotIndex == -1 || lastDotIndex == fileName.length - 1) {
            ""
        } else {
            fileName.substring(lastDotIndex + 1)
        }
    }
    
    /**
     * Valida que un string sea base64 válido.
     * 
     * ## Ejemplo:
     * ```kotlin
     * if (FileUtils.isValidBase64(base64Content)) {
     *     // Procesar contenido base64
     * } else {
     *     throw IllegalArgumentException("Contenido base64 inválido")
     * }
     * ```
     * 
     * @param base64 String a validar
     * @return true si es base64 válido, false en caso contrario
     */
    fun isValidBase64(base64: String): Boolean {
        if (base64.isBlank()) return false
        
        return try {
            Base64.getDecoder().decode(base64)
            true
        } catch (e: IllegalArgumentException) {
            false
        }
    }
    
    /**
     * Guarda un array de bytes en un archivo.
     * 
     * Crea los directorios padre si no existen.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val signedDocument = client.documents.downloadSignedDocument(docSetId, docId)
     * FileUtils.saveBytes(signedDocument, "descargas/documento_firmado.pdf")
     * ```
     * 
     * @param bytes Array de bytes a guardar
     * @param filePath Ruta donde guardar el archivo
     */
    fun saveBytes(bytes: ByteArray, filePath: String) {
        val file = File(filePath)
        file.parentFile?.mkdirs() // Crear directorios padre si no existen
        file.writeBytes(bytes)
    }
    
    /**
     * Guarda contenido base64 como archivo.
     * 
     * ## Ejemplo:
     * ```kotlin
     * FileUtils.saveBase64AsFile(base64Content, "documento_decodificado.pdf")
     * ```
     * 
     * @param base64 Contenido en formato base64
     * @param filePath Ruta donde guardar el archivo
     * @throws IllegalArgumentException si el base64 no es válido
     */
    fun saveBase64AsFile(base64: String, filePath: String) {
        val bytes = base64ToBytes(base64)
        saveBytes(bytes, filePath)
    }
    
    /**
     * Valida que un archivo sea un PDF válido basándose en su contenido.
     * 
     * ## Ejemplo:
     * ```kotlin
     * if (FileUtils.isValidPdf(File("documento.pdf"))) {
     *     val base64 = FileUtils.fileToBase64("documento.pdf")
     *     // Usar en documentSet
     * }
     * ```
     * 
     * @param file Archivo a validar
     * @return true si es un PDF válido
     */
    fun isValidPdf(file: File): Boolean {
        if (!file.exists() || !file.isFile) return false
        
        return try {
            val header = file.inputStream().use { stream ->
                val buffer = ByteArray(5)
                stream.read(buffer)
                String(buffer)
            }
            header.startsWith("%PDF-")
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Obtiene el tamaño de un archivo en bytes.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val size = FileUtils.getFileSize("documento.pdf")
     * println("Tamaño: ${size / 1024} KB")
     * ```
     * 
     * @param filePath Ruta del archivo
     * @return Tamaño en bytes
     */
    fun getFileSize(filePath: String): Long {
        return File(filePath).length()
    }
    
    /**
     * Formatea el tamaño de un archivo en una representación legible.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val readable = FileUtils.formatFileSize(1048576)
     * println(readable) // "1.0 MB"
     * ```
     * 
     * @param bytes Tamaño en bytes
     * @return Tamaño formateado (ej: "1.5 MB", "256 KB")
     */
    fun formatFileSize(bytes: Long): String {
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        var size = bytes.toDouble()
        var unitIndex = 0
        
        while (size >= 1024 && unitIndex < units.size - 1) {
            size /= 1024
            unitIndex++
        }
        
        return "%.1f %s".format(size, units[unitIndex])
    }
}