package com.firmar.online.psc.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Destinatario de un documento
 */
@Serializable
data class Recipient(
    @SerialName("name")
    val name: String,
    
    @SerialName("email")
    val email: String? = null,
    
    @SerialName("cardId")
    val cardId: String? = null,
    
    @SerialName("phoneNumber")
    val phoneNumber: String? = null,
    
    @SerialName("deviceId")
    val deviceId: String? = null,
    
    @SerialName("accessCode")
    val accessCode: RecipientAccessCode? = null,
    
    @SerialName("attachments")
    val attachments: List<RecipientDefinitionAttachment>? = null,
    
    @SerialName("authType")
    val authType: RecipientAuthenticationType = RecipientAuthenticationType.BASIC,
    
    @SerialName("actionType")
    val actionType: RecipientActionType,
    
    @SerialName("id")
    val id: String? = null,
    
    @SerialName("order")
    val order: Int? = null,
    
    @SerialName("widgets")
    val widgets: List<RecipientAction>? = null
)

/**
 * Destinatario para documento único
 */
@Serializable
data class SingleDocumentRecipient(
    @SerialName("name")
    val name: String,
    
    @SerialName("email")
    val email: String? = null,
    
    @SerialName("cardId")
    val cardId: String? = null,
    
    @SerialName("phoneNumber")
    val phoneNumber: String? = null,
    
    @SerialName("deviceId")
    val deviceId: String? = null,
    
    @SerialName("accessCode")
    val accessCode: RecipientAccessCode? = null,
    
    @SerialName("attachments")
    val attachments: List<RecipientDefinitionAttachment>? = null,
    
    @SerialName("authType")
    val authType: RecipientAuthenticationType = RecipientAuthenticationType.BASIC,
    
    @SerialName("actionType")
    val actionType: RecipientActionType,
    
    @SerialName("widget")
    val widget: Widget? = null
)

/**
 * Código de acceso del destinatario
 */
@Serializable
data class RecipientAccessCode(
    @SerialName("challenge")
    val challenge: String? = null,
    
    @SerialName("response")
    val response: String? = null,
    
    @SerialName("format")
    val format: String? = null
)

/**
 * Definición de anexo del destinatario
 */
@Serializable
data class RecipientDefinitionAttachment(
    @SerialName("description")
    val description: String,
    
    @SerialName("required")
    val required: Boolean = false
)

/**
 * Acción del destinatario en un documento
 */
@Serializable
data class RecipientAction(
    @SerialName("documentId")
    val documentId: String? = null,
    
    @SerialName("widget")
    val widget: Widget? = null
)