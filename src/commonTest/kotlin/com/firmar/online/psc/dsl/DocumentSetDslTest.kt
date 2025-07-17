package com.firmar.online.psc.dsl

import com.firmar.online.psc.model.RecipientActionType
import com.firmar.online.psc.model.RecipientAuthenticationType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class DocumentSetDslTest {
    
    @Test
    fun testSimpleDocumentSetDsl() {
        // Crear un sobre simple usando el DSL
        val documentSet = simpleDocumentSet {
            documentSetName = "Test Document Set"
            description = "Test Description"
            senderName = "Test Sender"
            senderMail = "sender@example.com"
            expirationDaysTimeout = 15
            ltv = true
            
            document {
                name = "test.pdf"
                b64PDFContent = "dGVzdA==" // "test" en Base64
            }
            
            recipient {
                name = "Test Recipient"
                email = "recipient@example.com"
                authType = RecipientAuthenticationType.OTP_SMS
                actionType = RecipientActionType.BIO_OTP_SIGNATURE
                phoneNumber = "+34600000000"
                
                widget {
                    page = 1
                    position(100, 200)
                    size(200, 50)
                    textLine("Firmado digitalmente")
                }
            }
        }
        
        // Verificar que los datos son correctos
        assertEquals("Test Document Set", documentSet.documentSetName)
        assertEquals("Test Description", documentSet.description)
        assertEquals("Test Sender", documentSet.senderName)
        assertEquals("sender@example.com", documentSet.senderMail)
        assertEquals(15, documentSet.expirationDaysTimeout)
        assertEquals(true, documentSet.ltv)
        
        // Verificar documento
        assertEquals("test.pdf", documentSet.document.name)
        assertEquals("dGVzdA==", documentSet.document.b64PDFContent)
        
        // Verificar destinatario
        assertEquals("Test Recipient", documentSet.recipient.name)
        assertEquals("recipient@example.com", documentSet.recipient.email)
        assertEquals(RecipientAuthenticationType.OTP_SMS, documentSet.recipient.authType)
        assertEquals(RecipientActionType.BIO_OTP_SIGNATURE, documentSet.recipient.actionType)
        assertEquals("+34600000000", documentSet.recipient.phoneNumber)
        
        // Verificar widget
        assertNotNull(documentSet.recipient.widget)
        assertEquals(1, documentSet.recipient.widget?.page)
        assertEquals(100, documentSet.recipient.widget?.x)
        assertEquals(200, documentSet.recipient.widget?.y)
        assertEquals(200, documentSet.recipient.widget?.width)
        assertEquals(50, documentSet.recipient.widget?.height)
        assertEquals("Firmado digitalmente", documentSet.recipient.widget?.customText)
    }
}