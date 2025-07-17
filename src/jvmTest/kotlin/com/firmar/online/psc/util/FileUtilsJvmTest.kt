package com.firmar.online.psc.util

import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FileUtilsJvmTest {
    
    private val testDir = "build/test-files"
    private val testFile = "$testDir/test.txt"
    private val testPdfFile = "$testDir/test.pdf"
    
    @BeforeTest
    fun setup() {
        // Crear directorio de prueba
        File(testDir).mkdirs()
        
        // Crear archivo de texto de prueba
        File(testFile).writeText("Hello, World!")
        
        // Crear archivo PDF de prueba (en realidad es un archivo de texto con extensión .pdf)
        File(testPdfFile).writeText("PDF content")
    }
    
    @AfterTest
    fun cleanup() {
        // Eliminar archivos de prueba
        File(testFile).delete()
        File(testPdfFile).delete()
        File(testDir).delete()
    }
    
    @Test
    fun testDetectContentType() {
        // Verificar que detecta correctamente el tipo MIME
        assertEquals("text/plain", FileUtils.detectContentType(testFile))
        assertEquals("application/pdf", FileUtils.detectContentType(testPdfFile))
    }
    
    @Test
    fun testFileToBase64() {
        // Convertir archivo a Base64
        val base64 = FileUtils.fileToBase64(testFile)
        
        // Verificar que es un Base64 válido
        assertTrue(Base64Utils.isValid(base64))
        
        // Decodificar y verificar contenido
        val decoded = Base64Utils.decode(base64)
        assertEquals("Hello, World!", decoded.decodeToString())
    }
    
    @Test
    fun testSaveBytes() {
        val content = "Test content"
        val bytes = content.encodeToByteArray()
        val outputFile = "$testDir/output.txt"
        
        // Guardar bytes en archivo
        FileUtils.saveBytes(bytes, outputFile)
        
        // Verificar que el archivo se creó correctamente
        val file = File(outputFile)
        assertTrue(file.exists())
        assertEquals(content, file.readText())
        
        // Limpiar
        file.delete()
    }
}