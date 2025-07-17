package com.firmar.online.psc.dsl

import com.firmar.online.psc.model.*

/**
 * DSL para crear un sobre simple con un documento y un destinatario
 */
fun simpleDocumentSet(block: SimpleDocumentSetBuilder.() -> Unit): SimpleDocumentSet {
    return SimpleDocumentSetBuilder().apply(block).build()
}

/**
 * Builder para crear un sobre simple
 */
class SimpleDocumentSetBuilder {
    var documentSetName: String = ""
    var description: String? = null
    var reference: String? = null
    var teamId: String? = null
    var senderName: String = ""
    var senderMail: String = ""
    var expirationDaysTimeout: Int = 30
    var ltv: Boolean = false
    var corporateSignature: Boolean? = null
    
    private var documentBuilder: DocumentContentBuilder? = null
    private var recipientBuilder: SingleDocumentRecipientBuilder? = null
    
    /**
     * Configura el documento del sobre
     */
    fun document(block: DocumentContentBuilder.() -> Unit) {
        documentBuilder = DocumentContentBuilder().apply(block)
    }
    
    /**
     * Configura el destinatario del sobre
     */
    fun recipient(block: SingleDocumentRecipientBuilder.() -> Unit) {
        recipientBuilder = SingleDocumentRecipientBuilder().apply(block)
    }
    
    /**
     * Construye el sobre simple
     */
    fun build(): SimpleDocumentSet {
        require(documentSetName.isNotBlank()) { "El nombre del sobre es obligatorio" }
        require(senderName.isNotBlank()) { "El nombre del remitente es obligatorio" }
        require(senderMail.isNotBlank()) { "El email del remitente es obligatorio" }
        
        val document = documentBuilder?.build() 
            ?: throw IllegalStateException("El documento es obligatorio")
            
        val recipient = recipientBuilder?.build()
            ?: throw IllegalStateException("El destinatario es obligatorio")
            
        return SimpleDocumentSet(
            documentSetName = documentSetName,
            description = description,
            reference = reference,
            teamId = teamId,
            senderName = senderName,
            senderMail = senderMail,
            expirationDaysTimeout = expirationDaysTimeout,
            ltv = ltv,
            corporateSignature = corporateSignature,
            document = document,
            recipient = recipient
        )
    }
}

/**
 * Builder para crear el contenido de un documento
 */
class DocumentContentBuilder {
    var name: String = ""
    var b64PDFContent: String = ""
    
    /**
     * Construye el contenido del documento
     */
    fun build(): DocumentContent {
        require(name.isNotBlank()) { "El nombre del documento es obligatorio" }
        require(b64PDFContent.isNotBlank()) { "El contenido del documento es obligatorio" }
        
        return DocumentContent(
            name = name,
            b64PDFContent = b64PDFContent
        )
    }
}

/**
 * Builder para crear un destinatario
 */
class SingleDocumentRecipientBuilder {
    var name: String = ""
    var email: String = ""
    var cardId: String? = null
    var phoneNumber: String? = null
    var deviceId: String? = null
    var authType: RecipientAuthenticationType = RecipientAuthenticationType.BASIC
    var actionType: RecipientActionType = RecipientActionType.BIO_SIGNATURE
    var accessCode: String? = null
    var attachments: Boolean? = null
    
    private var widgetBuilder: WidgetBuilder? = null
    
    /**
     * Configura el widget de firma
     */
    fun widget(block: WidgetBuilder.() -> Unit) {
        widgetBuilder = WidgetBuilder().apply(block)
    }
    
    /**
     * Construye el destinatario
     */
    fun build(): SingleDocumentRecipient {
        require(name.isNotBlank()) { "El nombre del destinatario es obligatorio" }
        require(email.isNotBlank()) { "El email del destinatario es obligatorio" }
        
        return SingleDocumentRecipient(
            name = name,
            email = email,
            cardId = cardId,
            phoneNumber = phoneNumber,
            deviceId = deviceId,
            authType = authType,
            actionType = actionType,
            widget = widgetBuilder?.build(),
            accessCode = accessCode,
            attachments = attachments
        )
    }
}

/**
 * Builder para crear un widget de firma
 */
class WidgetBuilder {
    var b64Image: String? = null
    var customText: String? = null
    var rotation: Int? = null
    var width: Int = 200
    var height: Int = 50
    var page: Int = 1
    var x: Int = 0
    var y: Int = 0
    
    /**
     * Configura la posición del widget
     */
    fun position(x: Int, y: Int) {
        this.x = x
        this.y = y
    }
    
    /**
     * Configura el tamaño del widget
     */
    fun size(width: Int, height: Int) {
        this.width = width
        this.height = height
    }
    
    /**
     * Configura el texto personalizado del widget
     */
    fun textLine(text: String) {
        this.customText = text
    }
    
    /**
     * Construye el widget
     */
    fun build(): Widget {
        return Widget(
            b64Image = b64Image,
            customText = customText,
            rotation = rotation,
            width = width,
            height = height,
            page = page,
            x = x,
            y = y
        )
    }
}