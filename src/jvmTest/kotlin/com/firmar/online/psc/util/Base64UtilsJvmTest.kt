package com.firmar.online.psc.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class Base64UtilsJvmTest {
    
    @Test
    fun testEncodeAndDecode() {
        val original = "Hello, World!"
        val bytes = original.encodeToByteArray()
        
        // Codificar a Base64
        val base64 = Base64Utils.encode(bytes)
        
        // Verificar que es un Base64 válido
        assertTrue(Base64Utils.isValid(base64))
        
        // Decodificar de Base64
        val decoded = Base64Utils.decode(base64)
        
        // Verificar que se decodifica correctamente
        assertEquals(original, decoded.decodeToString())
    }
    
    @Test
    fun testIsValid() {
        // Base64 válido
        assertTrue(Base64Utils.isValid("SGVsbG8sIFdvcmxkIQ=="))
        
        // Base64 inválido (caracteres no permitidos)
        assertFalse(Base64Utils.isValid("SGVsbG8sIFdvcmxkIQ=!"))
        
        // Base64 inválido (longitud incorrecta)
        assertFalse(Base64Utils.isValid("SGVsbG8sIFdvcmxkIQ="))
    }
}