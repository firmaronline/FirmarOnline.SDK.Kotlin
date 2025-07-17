package com.firmar.online.psc.model

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class DocumentSetTest {
    private val json = Json { 
        ignoreUnknownKeys = true 
        isLenient = true
        encodeDefaults = true
    }
    
    @Test
    fun testSimpleDocumentSetSerialization() {
        // Crear un sobre simple
        val documentSet = SimpleDocumentSet(
            documentSetName = "Test Document Set",
            description = "Test Description",
            senderName = "Test Sender",
            senderMail = "sender@example.com",
            document = DocumentContent(
                name = "test.pdf",
                b64PDFContent = "dGVzdA==" // "test" en Base64
            ),
            recipient = SingleDocumentRecipient(
                name = "Test Recipient",
                email = "recipient@example.com",
                actionType = RecipientActionType.BIO_SIGNATURE,
                widget = Widget(
                    width = 200,
                    height = 50,
                    page = 1,
                    x = 100,
                    y = 200
                )
            )
        )
        
        // Serializar a JSON
        val jsonString = json.encodeToString(documentSet)
        
        // Deserializar de JSON
        val deserializedDocumentSet = json.decodeFromString<SimpleDocumentSet>(jsonString)
        
        // Verificar que los datos son correctos
        assertEquals("Test Document Set", deserializedDocumentSet.documentSetName)
        assertEquals("Test Description", deserializedDocumentSet.description)
        assertEquals("Test Sender", deserializedDocumentSet.senderName)
        assertEquals("sender@example.com", deserializedDocumentSet.senderMail)
        
        // Verificar documento
        assertNotNull(deserializedDocumentSet.document)
        assertEquals("test.pdf", deserializedDocumentSet.document.name)
        assertEquals("dGVzdA==", deserializedDocumentSet.document.b64PDFContent)
        
        // Verificar destinatario
        assertNotNull(deserializedDocumentSet.recipient)
        assertEquals("Test Recipient", deserializedDocumentSet.recipient.name)
        assertEquals("recipient@example.com", deserializedDocumentSet.recipient.email)
        assertEquals(RecipientActionType.BIO_SIGNATURE, deserializedDocumentSet.recipient.actionType)
        
        // Verificar widget
        assertNotNull(deserializedDocumentSet.recipient.widget)
        assertEquals(200, deserializedDocumentSet.recipient.widget?.width)
        assertEquals(50, deserializedDocumentSet.recipient.widget?.height)
        assertEquals(1, deserializedDocumentSet.recipient.widget?.page)
        assertEquals(100, deserializedDocumentSet.recipient.widget?.x)
        assertEquals(200, deserializedDocumentSet.recipient.widget?.y)
    }
    
    @Test
    fun testDocumentSetStatusCodeSerialization() {
        // Serializar a JSON
        val jsonString = json.encodeToString(DocumentSetStatusCode.COMPLETED)
        
        // Verificar que se serializa correctamente
        assertEquals("\"3\"", jsonString)
        
        // Deserializar de JSON
        val deserializedStatus = json.decodeFromString<DocumentSetStatusCode>("\"3\"")
        
        // Verificar que se deserializa correctamente
        assertEquals(DocumentSetStatusCode.COMPLETED, deserializedStatus)
    }
}