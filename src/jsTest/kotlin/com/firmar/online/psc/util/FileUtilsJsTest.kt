package com.firmar.online.psc.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class FileUtilsJsTest {
    
    @Test
    fun testDetectContentType() {
        // Verificar que detecta correctamente el tipo MIME
        assertEquals("text/plain", FileUtils.detectContentType("test.txt"))
        assertEquals("application/pdf", FileUtils.detectContentType("test.pdf"))
        assertEquals("image/jpeg", FileUtils.detectContentType("test.jpg"))
        assertEquals("image/png", FileUtils.detectContentType("test.png"))
        assertEquals("application/json", FileUtils.detectContentType("test.json"))
        assertEquals("application/octet-stream", FileUtils.detectContentType("test.unknown"))
    }
    
    @Test
    fun testFileToBase64NotImplemented() {
        // Verificar que lanza excepción
        assertFailsWith<UnsupportedOperationException> {
            FileUtils.fileToBase64("test.txt")
        }
    }
    
    @Test
    fun testSaveBytesNotImplemented() {
        // Verificar que lanza excepción
        assertFailsWith<UnsupportedOperationException> {
            FileUtils.saveBytes(ByteArray(0), "test.txt")
        }
    }
}