package dev.linkora.community.sample.subdomain

import android.app.Service
import android.content.Intent
import android.os.IBinder
import top.linkora.module.contract.ILinkoraModule

class SampleSubdomainModuleService : Service() {
    private val binder = object : ILinkoraModule.Stub() {
        override fun protocolVersion(): Int = PROTOCOL_VERSION

        override fun descriptor(): String = DESCRIPTOR

        override fun call(request: String): String = SampleSubdomainProtocol.handle(request)
    }

    override fun onBind(intent: Intent?): IBinder = binder

    private companion object {
        const val PROTOCOL_VERSION = 1
        val DESCRIPTOR = SampleSubdomainProtocol.encode(
            linkedMapOf(
                "id" to "dev.linkora.community.subdomain-sample",
                "name" to "Community Subdomain Sample",
                "kind" to "extension",
                "version" to "0.1.0",
                "hostApi.min" to "1",
                "hostApi.max" to "1",
                "optional" to "true",
                "capabilities" to "network.hostname.provision,network.tunnel.control",
            ),
        )
    }
}

internal object SampleSubdomainProtocol {
    private const val HEADER = "linkora-module/1"
    private const val MAX_PAYLOAD_CHARS = 32 * 1024

    fun handle(request: String): String {
        val fields = decode(request) ?: return error("invalid_request")
        return when (fields["action"]) {
            "status" -> encode(
                linkedMapOf(
                    "ok" to "true",
                    "provider" to "sample",
                    "network" to "disabled",
                    "message" to "Demo provider; no external request is made.",
                ),
            )
            "hostname.preview" -> encode(
                linkedMapOf(
                    "ok" to "true",
                    "hostname" to "${sanitizeLabel(fields["label"])}.community.invalid",
                    "reserved" to "false",
                ),
            )
            else -> error("unsupported_action")
        }
    }

    fun encode(fields: Map<String, String>): String = buildString {
        append(HEADER)
        fields.forEach { (key, value) ->
            append('\n').append(key).append('=').append(escape(value))
        }
    }

    private fun decode(payload: String): Map<String, String>? {
        if (payload.length > MAX_PAYLOAD_CHARS || payload.contains('\r')) return null
        val lines = payload.split('\n')
        if (lines.firstOrNull() != HEADER) return null
        val fields = linkedMapOf<String, String>()
        for (line in lines.drop(1).filter(String::isNotEmpty)) {
            val separator = line.indexOf('=')
            if (separator <= 0) return null
            val key = line.substring(0, separator)
            if (!KEY_PATTERN.matches(key) || fields.containsKey(key)) return null
            fields[key] = unescape(line.substring(separator + 1)) ?: return null
        }
        return fields
    }

    private fun sanitizeLabel(raw: String?): String = raw
        .orEmpty()
        .lowercase()
        .replace(Regex("[^a-z0-9-]"), "-")
        .trim('-')
        .take(40)
        .ifBlank { "linkora-demo" }

    private fun error(code: String): String = encode(mapOf("ok" to "false", "error" to code))

    private fun escape(value: String): String = value
        .replace("\\", "\\\\")
        .replace("\n", "\\n")
        .replace("=", "\\=")

    private fun unescape(value: String): String? {
        val result = StringBuilder(value.length)
        var index = 0
        while (index < value.length) {
            if (value[index] != '\\') {
                result.append(value[index++])
                continue
            }
            if (index + 1 >= value.length) return null
            when (value[index + 1]) {
                '\\' -> result.append('\\')
                'n' -> result.append('\n')
                '=' -> result.append('=')
                else -> return null
            }
            index += 2
        }
        return result.toString()
    }

    private val KEY_PATTERN = Regex("[A-Za-z][A-Za-z0-9]*(?:[._-][A-Za-z0-9]+)*")
}
