package com.firmar.online.psc.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Sobre de documentos para firma
 */
@Serializable
data class DocumentSet(
    @SerialName("documentSetName")
    val documentSetName: String,
    
    @SerialName("description")
    val description: String? = null,
    
    @SerialName("reference")
    val reference: String? = null,
    
    @SerialName("teamId")
    val teamId: String? = null,
    
    @SerialName("senderName")
    val senderName: String? = null,
    
    @SerialName("senderMail")
    val senderMail: String,
    
    @SerialName("expirationDaysTimeout")
    val expirationDaysTimeout: Int? = null,
    
    @SerialName("ltv")
    val ltv: Boolean = false,
    
    @SerialName("corporateSignature")
    val corporateSignature: CorporateSignature? = null,
    
    @SerialName("documents")
    val documents: List<DocumentContent>,
    
    @SerialName("recipients")
    val recipients: List<Recipient>
)

/**
 * Sobre simple con un único documento y destinatario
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
    val senderName: String? = null,
    
    @SerialName("senderMail")
    val senderMail: String,
    
    @SerialName("expirationDaysTimeout")
    val expirationDaysTimeout: Int? = null,
    
    @SerialName("ltv")
    val ltv: Boolean = false,
    
    @SerialName("corporateSignature")
    val corporateSignature: CorporateSignature? = null,
    
    @SerialName("document")
    val document: DocumentContent,
    
    @SerialName("recipient")
    val recipient: SingleDocumentRecipient
)