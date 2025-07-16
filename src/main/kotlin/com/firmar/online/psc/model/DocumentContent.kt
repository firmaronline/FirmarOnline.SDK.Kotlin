package com.firmar.online.psc.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Contenido de un documento
 */
@Serializable
data class DocumentContent(
    @SerialName("name")
    val name: String,
    
    @SerialName("b64PDFContent")
    val b64PDFContent: String
)

/**
 * Información de un documento
 */
@Serializable
data class DocumentInfo(
    @SerialName("id")
    val id: String? = null,
    
    @SerialName("documentId")
    val documentId: String? = null,
    
    @SerialName("name")
    val name: String? = null,
    
    @SerialName("contentType")
    val contentType: String? = null,
    
    @SerialName("size")
    val size: Long? = null,
    
    @SerialName("pages")
    val pages: Int? = null
)