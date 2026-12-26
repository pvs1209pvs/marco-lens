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

){
    fun rating(target: Target): Double {

        if (calories <= 0.0 || protein <= 0.0) return 1.0

        val proteinSharePct = (protein * 4.0 / calories) * 100.0
        val targetRange = when (target) {
            Target.CUT -> 40.0..60.0
            Target.MAINTAIN -> 30.0..40.0
            Target.BULK -> 20.0..30.0
        }

        val score = when {
            proteinSharePct in targetRange -> 10.0
            proteinSharePct < targetRange.start -> 10.0 - (targetRange.start - proteinSharePct) * 0.375
            else -> 10.0 - (proteinSharePct - targetRange.endInclusive) * 0.375
        }

        return score.coerceIn(1.0, 10.0)
    }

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