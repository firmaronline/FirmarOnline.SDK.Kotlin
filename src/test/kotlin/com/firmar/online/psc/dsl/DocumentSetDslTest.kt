package com.firmar.online.psc.dsl

import com.firmar.online.psc.model.RecipientActionType
import com.firmar.online.psc.model.RecipientAuthenticationType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertFailsWith

/**
 * Tests para el DSL de DocumentSet
 */
class DocumentSetDslTest {
    
    @Test
    fun `should create simple document set with DSL`() {
        val documentSet = simpleDocumentSet {
            documentSetName = "Test Document Set"
            description = "Test description"
            senderMail = "test@example.com"
            senderName = "Test Sender"
            expirationDaysTimeout = 30
            ltv = false
            
            document {
                name = "test.pdf"
                b64PDFContent = "dGVzdCBjb250ZW50" // "test content" en base64
            }
            
            recipient {
                name = "Test Recipient"
                email = "recipient@example.com"
                actionType = RecipientActionType.BIO_SIGNATURE
                authType = RecipientAuthenticationType.BASIC
                
                widget {
                    page = 1
                    position(x = 100, y = 200)
                    size(width = 200, height = 50)
                    textLine("Test signature", fontSize = 10)
                }
            }
        }
        
        assertEquals("Test Document Set", documentSet.documentSetName)
        assertEquals("Test description", documentSet.description)
        assertEquals("test@example.com", documentSet.senderMail)
        assertEquals("Test Sender", documentSet.senderName)
        assertEquals(30, documentSet.expirationDaysTimeout)
        assertEquals(false, documentSet.ltv)
        
        assertNotNull(documentSet.document)
        assertEquals("test.pdf", documentSet.document.name)
        assertEquals("dGVzdCBjb250ZW50", documentSet.document.b64PDFContent)
        
        assertNotNull(documentSet.recipient)
        assertEquals("Test Recipient", documentSet.recipient.name)
        assertEquals("recipient@example.com", documentSet.recipient.email)
        assertEquals(RecipientActionType.BIO_SIGNATURE, documentSet.recipient.actionType)
        assertEquals(RecipientAuthenticationType.BASIC, documentSet.recipient.authType)
        
        assertNotNull(documentSet.recipient.widget)
        assertEquals(1, documentSet.recipient.widget?.page)
        assertEquals(100, documentSet.recipient.widget?.x)
        assertEquals(200, documentSet.recipient.widget?.y)
        assertEquals(200, documentSet.recipient.widget?.width)
        assertEquals(50, documentSet.recipient.widget?.height)
    }
    
    @Test
    fun `should fail when required fields are missing`() {
        assertFailsWith<IllegalArgumentException> {
            simpleDocumentSet {
                // documentSetName faltante
                senderMail = "test@example.com"
                
                document {
                    name = "test.pdf"
                    b64PDFContent = "dGVzdA=="
                }
                
                recipient {
                    name = "Test"
                    actionType = RecipientActionType.BIO_SIGNATURE
                }
            }
        }
    }
    
    @Test
    fun `should fail when document is missing`() {
        assertFailsWith<IllegalArgumentException> {
            simpleDocumentSet {
                documentSetName = "Test"
                senderMail = "test@example.com"
                
                // document faltante
                
                recipient {
                    name = "Test"
                    actionType = RecipientActionType.BIO_SIGNATURE
                }
            }
        }
    }
    
    @Test
    fun `should fail when recipient is missing`() {
        assertFailsWith<IllegalArgumentException> {
            simpleDocumentSet {
                documentSetName = "Test"
                senderMail = "test@example.com"
                
                document {
                    name = "test.pdf"
                    b64PDFContent = "dGVzdA=="
                }
                
                // recipient faltante
            }
        }
    }
}