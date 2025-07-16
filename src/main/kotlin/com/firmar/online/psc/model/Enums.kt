package com.firmar.online.psc.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Tipo de acción que debe realizar el destinatario
 */
@Serializable(with = RecipientActionTypeSerializer::class)
enum class RecipientActionType(val value: Int) {
    CERTIFIED_NOTIFICATION(10),
    ACCEPTANCE(20),
    ACCEPTANCE_SIGNATURE(21),
    BIO_SIGNATURE(30),
    OTP_SIGNATURE(40),
    OTP_WHATSAPP_SIGNATURE(41),
    BIO_OTP_SIGNATURE(50),
    BIO_OTP_WHATSAPP_SIGNATURE(51),
    CRYPTO_API_SIGNATURE(60),
    PKCS8_SIGNATURE(62)
}

/**
 * Tipo de autenticación del destinatario
 */
@Serializable(with = RecipientAuthenticationTypeSerializer::class)
enum class RecipientAuthenticationType(val value: Int) {
    NONE(0),
    BASIC(10),
    ACCESS_CODE(20),
    MRZ_OCR(30),
    MRZ(31),
    OTP(40),
    OTP_WHATSAPP(41)
}

/**
 * Estado de un sobre de documentos
 */
@Serializable(with = DocumentSetStatusCodeSerializer::class)
enum class DocumentSetStatusCode(val value: Int) {
    NONE(0),
    CREATED(1),
    PENDING(2),
    COMPLETED(3),
    CANCELED(4),
    EXPIRED(5)
}

/**
 * Estado de acción del destinatario
 */
@Serializable(with = RecipientActionStatusCodeSerializer::class)
enum class RecipientActionStatusCode(val value: Int) {
    NONE(0),
    CREATED(1),
    PENDING(2),
    SIGNING(3),
    ACCEPTED(4),
    REJECTED(5),
    CERTIFIED_NOTIFICATION_DELIVERED(6),
    SIGNED(7),
    CANCELED(8)
}

/**
 * Tipo de rotación
 */
@Serializable
enum class RotationType(val value: Int) {
    @SerialName("0")
    DEGREES_0(0),
    
    @SerialName("1")
    DEGREES_90(1),
    
    @SerialName("2")
    DEGREES_180(2),
    
    @SerialName("3")
    DEGREES_270(3)
}

/**
 * Método de envío
 */
@Serializable
enum class SendMethod(val value: Int) {
    @SerialName("0")
    NONE(0),
    
    @SerialName("1")
    EMAIL(1),
    
    @SerialName("2")
    SMS(2),
    
    @SerialName("3")
    WHATSAPP(3),
    
    @SerialName("4")
    DEVICE(4)
}