package com.firmar.online.psc.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.datetime.Instant

/**
 * Representa un sobre de documentos
 */
@Serializable
data class DocumentSet(
    @SerialName("documentSetId")
    val documentSetId: String? = null,
    
    @SerialName("documentSetName")
    val documentSetName: String,
    
    @SerialName("description")
    val description: String? = null,
    
    @SerialName("reference")
    val reference: String? = null,
    
    @SerialName("teamId")
    val teamId: String? = null,
    
    @SerialName("senderName")
    val senderName: String,
    
    @SerialName("senderMail")
    val senderMail: String,
    
    @SerialName("expirationDaysTimeout")
    val expirationDaysTimeout: Int = 30,
    
    @SerialName("ltv")
    val ltv: Boolean = false,
    
    @SerialName("corporateSignature")
    val corporateSignature: Boolean? = null,
    
    @SerialName("statusCode")
    val statusCode: DocumentSetStatusCode? = null,
    
    @SerialName("creationDate")
    val creationDate: Instant? = null,
    
    @SerialName("documents")
    val documents: List<Document>? = null,
    
    @SerialName("recipients")
    val recipients: List<Recipient>? = null
)

/**
 * Sobre simple con un documento y un destinatario
 */
@Serializable
data class SimpleDocumentSet(
    @SerialName("documentSetName")
    val documentSetName: String,
    
    @SerialName("description")
    val description: String? = null,
    
    @SerialName("reference")
    val reference: String? = null,
    
    @SerialName("teamId")
    val teamId: String? = null,
    
    @SerialName("senderName")
    val senderName: String,
    
    @SerialName("senderMail")
    val senderMail: String,
    
    @SerialName("expirationDaysTimeout")
    val expirationDaysTimeout: Int = 30,
    
    @SerialName("ltv")
    val ltv: Boolean = false,
    
    @SerialName("corporateSignature")
    val corporateSignature: Boolean? = null,
    
    @SerialName("document")
    val document: DocumentContent,
    
    @SerialName("recipient")
    val recipient: SingleDocumentRecipient
)

/**
 * Estado de un sobre
 */
@Serializable
enum class DocumentSetStatusCode {
    @SerialName("0")
    DRAFT,
    
    @SerialName("1")
    PENDING,
    
    @SerialName("2")
    IN_PROCESS,
    
    @SerialName("3")
    COMPLETED,
    
    @SerialName("4")
    EXPIRED,
    
    @SerialName("5")
    CANCELED,
    
    @SerialName("6")
    REJECTED
}