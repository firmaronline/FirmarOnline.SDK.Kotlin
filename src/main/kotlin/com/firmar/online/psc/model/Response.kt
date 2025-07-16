package com.firmar.online.psc.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.datetime.Instant
import kotlinx.serialization.Contextual

/**
 * Información de un sobre de documentos
 */
@Serializable
data class DocumentSetInfo(
    @SerialName("documentSetId")
    val documentSetId: String? = null,
    
    @SerialName("documentSetName")
    val documentSetName: String? = null,
    
    @SerialName("description")
    val description: String? = null,
    
    @SerialName("reference")
    val reference: String? = null,
    
    @SerialName("documentSetReference")
    val documentSetReference: String? = null,
    
    @SerialName("status")
    val status: Int? = null,
    
    @SerialName("creationTime")
    @Contextual
    val creationTime: Instant? = null,
    
    @SerialName("creationDate")
    @Contextual
    val creationDate: Instant? = null,
    
    @SerialName("expirationTime")
    @Contextual
    val expirationTime: Instant? = null,
    
    @SerialName("expirationDate")
    @Contextual
    val expirationDate: Instant? = null,
    
    @SerialName("estimatedPurgationDate")
    @Contextual
    val estimatedPurgationDate: Instant? = null,
    
    @SerialName("purgated")
    val purgated: Boolean? = null,
    
    @SerialName("purgationDate")
    @Contextual
    val purgationDate: Instant? = null,
    
    @SerialName("downloaded")
    val downloaded: Boolean? = null,
    
    @SerialName("sendMethod")
    val sendMethod: Int? = null,
    
    @SerialName("reminderDays")
    val reminderDays: Int? = null,
    
    @SerialName("expireDays")
    val expireDays: Int? = null,
    
    @SerialName("listDatesReminderDays")
    val listDatesReminderDays: List<String>? = null,
    
    @SerialName("statusTime")
    @Contextual
    val statusTime: Instant? = null,
    
    @SerialName("senderName")
    val senderName: String? = null,
    
    @SerialName("senderMail")
    val senderMail: String? = null,
    
    @SerialName("documents")
    val documents: List<DocumentInfo>? = null,
    
    @SerialName("recipients")
    val recipients: List<RecipientInfo>? = null
) {
    /**
     * Obtiene el estado como enum
     */
    val statusCode: DocumentSetStatusCode?
        get() = status?.let { code ->
            DocumentSetStatusCode.values().find { it.value == code }
        }
}

/**
 * Información del destinatario
 */
@Serializable
data class RecipientInfo(
    @SerialName("recipientid")
    val recipientId: String? = null,
    
    @SerialName("order")
    val order: Int? = null,
    
    @SerialName("name")
    val name: String? = null,
    
    @SerialName("email")
    val email: String? = null,
    
    @SerialName("cardId")
    val cardId: String? = null,
    
    @SerialName("phoneNumber")
    val phoneNumber: String? = null,
    
    @SerialName("authType")
    val authType: RecipientAuthenticationType? = null,
    
    @SerialName("recipientActions")
    val recipientActions: List<RecipientActionInfo>? = null,
    
    @SerialName("attachments")
    val attachments: List<AttachmentInfo>? = null
)

/**
 * Información de acción del destinatario
 */
@Serializable
data class RecipientActionInfo(
    @SerialName("actionType")
    val actionType: RecipientActionType? = null,
    
    @SerialName("id")
    val id: String? = null,
    
    @SerialName("actionStatus")
    val actionStatus: RecipientActionStatusCode? = null,
    
    @SerialName("statusTime")
    @Contextual
    val statusTime: Instant? = null
)

/**
 * Información de anexo
 */
@Serializable
data class AttachmentInfo(
    @SerialName("attachmentId")
    val attachmentId: String? = null,
    
    @SerialName("description")
    val description: String? = null,
    
    @SerialName("fileName")
    val fileName: String? = null,
    
    @SerialName("contentType")
    val contentType: String? = null,
    
    @SerialName("size")
    val size: Long? = null,
    
    @SerialName("required")
    val required: Boolean? = null
)

/**
 * Información de dispositivo de usuario
 */
@Serializable
data class UserDevice(
    @SerialName("deviceId")
    val deviceId: String? = null,
    
    @SerialName("alias")
    val alias: String? = null
)