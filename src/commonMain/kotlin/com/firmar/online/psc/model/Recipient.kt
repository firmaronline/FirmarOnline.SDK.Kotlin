package com.firmar.online.psc.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Representa un destinatario de un sobre
 */
@Serializable
data class Recipient(
    @SerialName("recipientId")
    val recipientId: String? = null,
    
    @SerialName("name")
    val name: String,
    
    @SerialName("email")
    val email: String,
    
    @SerialName("cardId")
    val cardId: String? = null,
    
    @SerialName("phoneNumber")
    val phoneNumber: String? = null,
    
    @SerialName("deviceId")
    val deviceId: String? = null,
    
    @SerialName("authType")
    val authType: RecipientAuthenticationType = RecipientAuthenticationType.BASIC,
    
    @SerialName("recipientActions")
    val recipientActions: List<RecipientAction>? = null
)

/**
 * Destinatario para un sobre simple con un solo documento
 */
@Serializable
data class SingleDocumentRecipient(
    @SerialName("name")
    val name: String,
    
    @SerialName("email")
    val email: String,
    
    @SerialName("cardId")
    val cardId: String? = null,
    
    @SerialName("phoneNumber")
    val phoneNumber: String? = null,
    
    @SerialName("deviceId")
    val deviceId: String? = null,
    
    @SerialName("authType")
    val authType: RecipientAuthenticationType = RecipientAuthenticationType.BASIC,
    
    @SerialName("actionType")
    val actionType: RecipientActionType,
    
    @SerialName("widget")
    val widget: Widget? = null,
    
    @SerialName("accessCode")
    val accessCode: String? = null,
    
    @SerialName("attachments")
    val attachments: Boolean? = null
)

/**
 * Acción de un destinatario
 */
@Serializable
data class RecipientAction(
    @SerialName("actionId")
    val actionId: String? = null,
    
    @SerialName("actionType")
    val actionType: RecipientActionType,
    
    @SerialName("actionStatus")
    val actionStatus: RecipientActionStatus? = null,
    
    @SerialName("documentId")
    val documentId: String? = null,
    
    @SerialName("widget")
    val widget: Widget? = null
)

/**
 * Tipo de autenticación de un destinatario
 */
@Serializable
enum class RecipientAuthenticationType {
    @SerialName("10")
    BASIC,
    
    @SerialName("20")
    OTP_SMS,
    
    @SerialName("21")
    OTP_EMAIL,
    
    @SerialName("22")
    OTP_WHATSAPP,
    
    @SerialName("30")
    CERTIFICATE
}

/**
 * Tipo de acción de un destinatario
 */
@Serializable
enum class RecipientActionType {
    @SerialName("10")
    ACCEPTANCE,
    
    @SerialName("20")
    CERTIFIED_NOTIFICATION,
    
    @SerialName("30")
    BIO_SIGNATURE,
    
    @SerialName("31")
    OTP_SIGNATURE,
    
    @SerialName("32")
    OTP_WHATSAPP_SIGNATURE,
    
    @SerialName("33")
    BIO_OTP_SIGNATURE,
    
    @SerialName("40")
    CRYPTO_API_SIGNATURE
}

/**
 * Estado de una acción de un destinatario
 */
@Serializable
enum class RecipientActionStatus {
    @SerialName("1")
    PENDING,
    
    @SerialName("2")
    COMPLETED,
    
    @SerialName("3")
    REJECTED,
    
    @SerialName("4")
    EXPIRED
}

/**
 * Widget de firma
 */
@Serializable
data class Widget(
    @SerialName("b64Image")
    val b64Image: String? = null,
    
    @SerialName("customText")
    val customText: String? = null,
    
    @SerialName("rotation")
    val rotation: Int? = null,
    
    @SerialName("width")
    val width: Int,
    
    @SerialName("height")
    val height: Int,
    
    @SerialName("page")
    val page: Int,
    
    @SerialName("x")
    val x: Int,
    
    @SerialName("y")
    val y: Int
)