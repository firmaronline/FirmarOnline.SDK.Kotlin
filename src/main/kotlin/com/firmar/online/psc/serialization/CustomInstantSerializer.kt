package com.firmar.online.psc.serialization

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/**
 * Serializador personalizado para Instant que maneja el formato de fecha de la API PSC
 * Formato esperado: "2025-11-13T00:00:00" (sin zona horaria)
 */
object CustomInstantSerializer : KSerializer<Instant> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("Instant", PrimitiveKind.STRING)
    
    override fun serialize(encoder: Encoder, value: Instant) {
        // Convertir a string en formato ISO sin zona horaria (asumiendo UTC)
        val localDateTime = value.toString().substringBefore('Z').substringBefore('+')
        encoder.encodeString(localDateTime)
    }
    
    override fun deserialize(decoder: Decoder): Instant {
        val dateString = decoder.decodeString()
        
        return try {
            // Intentar parsear como LocalDateTime y convertir a Instant asumiendo UTC
            val localDateTime = LocalDateTime.parse(dateString)
            localDateTime.toInstant(TimeZone.UTC)
        } catch (e: Exception) {
            // Si falla, intentar como ISO completo
            try {
                Instant.parse(dateString)
            } catch (e2: Exception) {
                throw IllegalArgumentException("Cannot parse date string: $dateString", e2)
            }
        }
    }
}