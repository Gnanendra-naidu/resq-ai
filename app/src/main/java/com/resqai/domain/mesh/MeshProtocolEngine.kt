package com.resqai.domain.mesh

import com.resqai.core.security.PasswordHasher
import com.resqai.domain.model.EmergencySeverity
import com.resqai.domain.model.MeshDeliveryStatus
import com.resqai.domain.model.MeshMessage
import java.util.UUID

/**
 * Store-and-forward packet protocol for RESQ MESH.
 * Enforces unique message IDs, timestamps, SHA-256 integrity signature, duplicate detection, and max-hop limits.
 */
object MeshProtocolEngine {
    const val DEFAULT_MAX_HOPS = 4
    private const val PROTOCOL_PREFIX = "RESQ1"
    private const val SHARED_FRAME_KEY = "RESQ-MESH-PUBLIC-INTEGRITY-V1"

    fun createOutgoingPacket(
        originDeviceId: String,
        senderLabel: String,
        payloadText: String,
        priority: EmergencySeverity,
        isSimulated: Boolean = false
    ): MeshMessage {
        val msgId = UUID.randomUUID().toString().take(12)
        val ts = System.currentTimeMillis()
        val sanitized = payloadText.replace("|", "/").take(180)
        val sig = sign(msgId, originDeviceId, ts, sanitized)
        return MeshMessage(
            messageId = msgId,
            originDeviceId = originDeviceId,
            senderLabel = senderLabel.replace("|", "").take(24),
            payloadText = sanitized,
            priority = priority,
            hopCount = 0,
            maxHops = DEFAULT_MAX_HOPS,
            signatureHex = sig,
            createdAtEpochMs = ts,
            deliveryStatus = MeshDeliveryStatus.QUEUED,
            retryCount = 0,
            isIncoming = false,
            isSimulated = isSimulated
        )
    }

    fun encodeFrame(msg: MeshMessage): ByteArray {
        val line = listOf(
            PROTOCOL_PREFIX,
            msg.messageId,
            msg.originDeviceId,
            msg.senderLabel,
            msg.priority.name,
            msg.hopCount.toString(),
            msg.maxHops.toString(),
            msg.createdAtEpochMs.toString(),
            msg.signatureHex,
            msg.payloadText
        ).joinToString("|")
        return line.toByteArray(Charsets.UTF_8)
    }

    fun decodeAndVerifyFrame(bytes: ByteArray): MeshMessage? {
        val raw = runCatching { String(bytes, Charsets.UTF_8) }.getOrNull() ?: return null
        val parts = raw.split("|", limit = 10)
        if (parts.size < 10 || parts[0] != PROTOCOL_PREFIX) return null

        val msgId = parts[1]
        val origin = parts[2]
        val sender = parts[3]
        val prio = runCatching { EmergencySeverity.valueOf(parts[4]) }.getOrDefault(EmergencySeverity.HIGH)
        val hop = parts[5].toIntOrNull() ?: return null
        val maxHop = parts[6].toIntOrNull() ?: return null
        val ts = parts[7].toLongOrNull() ?: return null
        val sig = parts[8]
        val payload = parts[9]

        val expectedSig = sign(msgId, origin, ts, payload)
        if (!sig.equals(expectedSig, ignoreCase = true)) return null

        return MeshMessage(
            messageId = msgId,
            originDeviceId = origin,
            senderLabel = sender,
            payloadText = payload,
            priority = prio,
            hopCount = hop + 1,
            maxHops = maxHop,
            signatureHex = sig,
            createdAtEpochMs = ts,
            deliveryStatus = MeshDeliveryStatus.ACK_RECEIVED,
            retryCount = 0,
            isIncoming = true,
            isSimulated = false
        )
    }

    fun shouldRelay(message: MeshMessage, alreadySeen: Boolean, relayOptIn: Boolean): Boolean {
        if (!relayOptIn) return false
        if (alreadySeen) return false
        return message.hopCount < message.maxHops
    }

    fun sign(messageId: String, originDeviceId: String, timestampMs: Long, payload: String): String {
        return PasswordHasher.sha256Hex("$SHARED_FRAME_KEY:$messageId:$originDeviceId:$timestampMs:$payload")
            .take(16)
    }
}
