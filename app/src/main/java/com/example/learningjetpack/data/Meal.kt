package com.example.learningjetpack.data

import kotlinx.serialization.Serializable

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.descriptors.*
import kotlinx.serialization.encoding.*
import java.util.UUID
import kotlin.time.Instant

@Serializable
data class Meal(

    @Serializable(with = UUIDSerializer::class)
    val id: UUID,

    val title: String,

    val description: String,

    val protein: Int,

    val calories: Int,

    @SerialName("created_at")
    val createdAt: Instant

) {

}


object UUIDSerializer : KSerializer<UUID> {

    override val descriptor = PrimitiveSerialDescriptor(
        "UUID",
        PrimitiveKind.STRING
    )

    override fun serialize(encoder: Encoder, value: UUID) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(decoder: Decoder): UUID {
        return UUID.fromString(decoder.decodeString())
    }
}