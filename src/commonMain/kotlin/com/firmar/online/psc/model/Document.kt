package com.firmar.online.psc.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Representa un documento dentro de un sobre
 */
@Serializable
data class Document(
    @SerialName("documentId")
    val documentId: String? = null,
    
    @SerialName("name")
    val name: String,
    
    @SerialName("pages")
    val pages: Int? = null,
    
    @SerialName("size")
    val size: Long? = null,
    
    @SerialName("contentType")
    val contentType: String? = null,
    
    @SerialName("hash")
    val hash: String? = null,
    
    @SerialName("hashAlgorithm")
    val hashAlgorithm: String? = null
)

/**
 * Contenido de un documento para crear un sobre
 */
@Serializable
data class DocumentContent(
    @SerialName("name")
    val name: String,
    
    @SerialName("b64PDFContent")
    val b64PDFContent: String
)