package com.firmar.online.psc.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/**
 * Serializador para RecipientActionType
 */
object RecipientActionTypeSerializer : KSerializer<RecipientActionType> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("RecipientActionType", PrimitiveKind.INT)
    
    override fun serialize(encoder: Encoder, value: RecipientActionType) {
        encoder.encodeInt(value.value)
    }
    
    override fun deserialize(decoder: Decoder): RecipientActionType {
        val value = decoder.decodeInt()
        return RecipientActionType.values().find { it.value == value }
            ?: throw IllegalArgumentException("Unknown RecipientActionType value: $value")
    }
}

/**
 * Serializador para RecipientAuthenticationType
 */
object RecipientAuthenticationTypeSerializer : KSerializer<RecipientAuthenticationType> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("RecipientAuthenticationType", PrimitiveKind.INT)
    
    override fun serialize(encoder: Encoder, value: RecipientAuthenticationType) {
        encoder.encodeInt(value.value)
    }
    
    override fun deserialize(decoder: Decoder): RecipientAuthenticationType {
        val value = decoder.decodeInt()
        return RecipientAuthenticationType.values().find { it.value == value }
            ?: throw IllegalArgumentException("Unknown RecipientAuthenticationType value: $value")
    }
}

/**
 * Serializador para DocumentSetStatusCode
 */
object DocumentSetStatusCodeSerializer : KSerializer<DocumentSetStatusCode> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("DocumentSetStatusCode", PrimitiveKind.INT)
    
    override fun serialize(encoder: Encoder, value: DocumentSetStatusCode) {
        encoder.encodeInt(value.value)
    }
    
    override fun deserialize(decoder: Decoder): DocumentSetStatusCode {
        val value = decoder.decodeInt()
        return DocumentSetStatusCode.values().find { it.value == value }
            ?: throw IllegalArgumentException("Unknown DocumentSetStatusCode value: $value")
    }
}

/**
 * Serializador para RecipientActionStatusCode
 */
object RecipientActionStatusCodeSerializer : KSerializer<RecipientActionStatusCode> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("RecipientActionStatusCode", PrimitiveKind.INT)
    
    override fun serialize(encoder: Encoder, value: RecipientActionStatusCode) {
        encoder.encodeInt(value.value)
    }
    
    override fun deserialize(decoder: Decoder): RecipientActionStatusCode {
        val value = decoder.decodeInt()
        return RecipientActionStatusCode.values().find { it.value == value }
            ?: throw IllegalArgumentException("Unknown RecipientActionStatusCode value: $value")
    }
}