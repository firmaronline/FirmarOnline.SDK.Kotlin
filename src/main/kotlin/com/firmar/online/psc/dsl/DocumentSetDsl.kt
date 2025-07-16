package com.firmar.online.psc.dsl

import com.firmar.online.psc.model.*

/**
 * DSL para crear sobres de documentos de forma fluida
 */
@DslMarker
annotation class PscDsl

/**
 * Builder para SimpleDocumentSet
 */
@PscDsl
class SimpleDocumentSetBuilder {
    var documentSetName: String = ""
    var description: String? = null
    var reference: String? = null
    var teamId: String? = null
    var senderName: String? = null
    var senderMail: String = ""
    var expirationDaysTimeout: Int? = null
    var ltv: Boolean = false
    
    private var documentBuilder: DocumentContentBuilder? = null
    private var recipientBuilder: SingleDocumentRecipientBuilder? = null
    private var corporateSignatureBuilder: CorporateSignatureBuilder? = null
    
    fun document(block: DocumentContentBuilder.() -> Unit) {
        documentBuilder = DocumentContentBuilder().apply(block)
    }
    
    fun recipient(block: SingleDocumentRecipientBuilder.() -> Unit) {
        recipientBuilder = SingleDocumentRecipientBuilder().apply(block)
    }
    
    fun corporateSignature(block: CorporateSignatureBuilder.() -> Unit) {
        corporateSignatureBuilder = CorporateSignatureBuilder().apply(block)
    }
    
    fun build(): SimpleDocumentSet {
        require(documentSetName.isNotBlank()) { "documentSetName is required" }
        require(senderMail.isNotBlank()) { "senderMail is required" }
        require(documentBuilder != null) { "document is required" }
        require(recipientBuilder != null) { "recipient is required" }
        
        return SimpleDocumentSet(
            documentSetName = documentSetName,
            description = description,
            reference = reference,
            teamId = teamId,
            senderName = senderName,
            senderMail = senderMail,
            expirationDaysTimeout = expirationDaysTimeout,
            ltv = ltv,
            corporateSignature = corporateSignatureBuilder?.build(),
            document = documentBuilder!!.build(),
            recipient = recipientBuilder!!.build()
        )
    }
}

/**
 * Builder para DocumentContent
 */
@PscDsl
class DocumentContentBuilder {
    var name: String = ""
    var b64PDFContent: String = ""
    
    fun build(): DocumentContent {
        require(name.isNotBlank()) { "Document name is required" }
        require(b64PDFContent.isNotBlank()) { "Document content is required" }
        
        return DocumentContent(
            name = name,
            b64PDFContent = b64PDFContent
        )
    }
}

/**
 * Builder para SingleDocumentRecipient
 */
@PscDsl
class SingleDocumentRecipientBuilder {
    var name: String = ""
    var email: String? = null
    var cardId: String? = null
    var phoneNumber: String? = null
    var deviceId: String? = null
    var authType: RecipientAuthenticationType = RecipientAuthenticationType.BASIC
    var actionType: RecipientActionType = RecipientActionType.BIO_SIGNATURE
    
    private var widgetBuilder: WidgetBuilder? = null
    private var accessCodeBuilder: RecipientAccessCodeBuilder? = null
    private val attachmentBuilders = mutableListOf<RecipientDefinitionAttachmentBuilder>()
    
    fun widget(block: WidgetBuilder.() -> Unit) {
        widgetBuilder = WidgetBuilder().apply(block)
    }
    
    fun accessCode(block: RecipientAccessCodeBuilder.() -> Unit) {
        accessCodeBuilder = RecipientAccessCodeBuilder().apply(block)
    }
    
    fun attachment(block: RecipientDefinitionAttachmentBuilder.() -> Unit) {
        attachmentBuilders.add(RecipientDefinitionAttachmentBuilder().apply(block))
    }
    
    fun build(): SingleDocumentRecipient {
        require(name.isNotBlank()) { "Recipient name is required" }
        
        return SingleDocumentRecipient(
            name = name,
            email = email,
            cardId = cardId,
            phoneNumber = phoneNumber,
            deviceId = deviceId,
            authType = authType,
            actionType = actionType,
            widget = widgetBuilder?.build(),
            accessCode = accessCodeBuilder?.build(),
            attachments = if (attachmentBuilders.isNotEmpty()) {
                attachmentBuilders.map { it.build() }
            } else null
        )
    }
}

/**
 * Builder para Widget
 */
@PscDsl
class WidgetBuilder {
    var b64Image: String? = null
    var rotation: RotationType? = null
    var width: Int? = null
    var height: Int? = null
    var page: Int? = null
    var x: Int? = null
    var y: Int? = null
    
    private val textLines = mutableListOf<TextLine>()
    
    fun position(x: Int, y: Int) {
        this.x = x
        this.y = y
    }
    
    fun size(width: Int, height: Int) {
        this.width = width
        this.height = height
    }
    
    fun textLine(text: String, fontSize: Int = 4) {
        textLines.add(TextLine(fontSize = fontSize, text = text))
    }
    
    fun build(): Widget {
        return Widget(
            b64Image = b64Image,
            customText = if (textLines.isNotEmpty()) textLines else null,
            rotation = rotation,
            width = width,
            height = height,
            page = page,
            x = x,
            y = y
        )
    }
}

/**
 * Builder para CorporateSignature
 */
@PscDsl
class CorporateSignatureBuilder {
    var certificateId: String? = null
    var reason: String? = null
    var location: String? = null
    var contact: String? = null
    
    fun build(): CorporateSignature {
        return CorporateSignature(
            certificateId = certificateId,
            reason = reason,
            location = location,
            contact = contact
        )
    }
}

/**
 * Builder para RecipientAccessCode
 */
@PscDsl
class RecipientAccessCodeBuilder {
    var challenge: String? = null
    var response: String? = null
    var format: String? = null
    
    fun build(): RecipientAccessCode {
        return RecipientAccessCode(
            challenge = challenge,
            response = response,
            format = format
        )
    }
}

/**
 * Builder para RecipientDefinitionAttachment
 */
@PscDsl
class RecipientDefinitionAttachmentBuilder {
    var description: String = ""
    var required: Boolean = false
    
    fun build(): RecipientDefinitionAttachment {
        require(description.isNotBlank()) { "Attachment description is required" }
        
        return RecipientDefinitionAttachment(
            description = description,
            required = required
        )
    }
}

/**
 * Función de extensión para crear SimpleDocumentSet con DSL
 */
fun simpleDocumentSet(block: SimpleDocumentSetBuilder.() -> Unit): SimpleDocumentSet {
    return SimpleDocumentSetBuilder().apply(block).build()
}