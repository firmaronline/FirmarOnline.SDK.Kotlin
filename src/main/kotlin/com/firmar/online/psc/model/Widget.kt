package com.firmar.online.psc.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Widget base para firma
 */
@Serializable
data class Widget(
    @SerialName("b64Image")
    val b64Image: String? = null,
    
    @SerialName("customText")
    val customText: List<TextLine>? = null,
    
    @SerialName("rotation")
    val rotation: RotationType? = null,
    
    @SerialName("width")
    val width: Int? = null,
    
    @SerialName("height")
    val height: Int? = null,
    
    @SerialName("page")
    val page: Int? = null,
    
    @SerialName("x")
    val x: Int? = null,
    
    @SerialName("y")
    val y: Int? = null
)

/**
 * Línea de texto para widgets
 */
@Serializable
data class TextLine(
    @SerialName("fontSize")
    val fontSize: Int = 4,
    
    @SerialName("text")
    val text: String? = null
)

/**
 * Firma corporativa
 */
@Serializable
data class CorporateSignature(
    @SerialName("certificateId")
    val certificateId: String? = null,
    
    @SerialName("reason")
    val reason: String? = null,
    
    @SerialName("location")
    val location: String? = null,
    
    @SerialName("contact")
    val contact: String? = null
)