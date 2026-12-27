package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject

object VaultItemSerializer {

    fun encodeRichNote(payload: RichNotePayload): String {
        val root = JSONObject()
        root.put("body", payload.body)
        root.put("fontSizeSp", payload.fontSizeSp)
        root.put("alignment", payload.alignment.name)

        val runsArr = JSONArray()
        payload.formattingRuns.forEach { run ->
            val obj = JSONObject()
            obj.put("start", run.start)
            obj.put("end", run.end)
            obj.put("bold", run.bold)
            obj.put("italic", run.italic)
            obj.put("underline", run.underline)
            obj.put("strikethrough", run.strikethrough)
            if (run.highlightHex != null) obj.put("highlightHex", run.highlightHex)
            if (run.textColorHex != null) obj.put("textColorHex", run.textColorHex)
            obj.put("headingLevel", run.headingLevel)
            runsArr.put(obj)
        }
        root.put("formattingRuns", runsArr)

        val linksArr = JSONArray()
        payload.links.forEach { link ->
            val obj = JSONObject()
            obj.put("label", link.label)
            obj.put("url", link.url)
            linksArr.put(obj)
        }
        root.put("links", linksArr)
        return root.toString()
    }

    fun decodeRichNote(json: String): RichNotePayload {
        if (json.isBlank()) return RichNotePayload()
        return runCatching {
            val root = JSONObject(json)
            val runs = mutableListOf<FormattingRun>()
            val runsArr = root.optJSONArray("formattingRuns")
            if (runsArr != null) {
                for (i in 0 until runsArr.length()) {
                    val o = runsArr.getJSONObject(i)
                    runs.add(
                        FormattingRun(
                            start = o.optInt("start", 0),
                            end = o.optInt("end", 0),
                            bold = o.optBoolean("bold", false),
                            italic = o.optBoolean("italic", false),
                            underline = o.optBoolean("underline", false),
                            strikethrough = o.optBoolean("strikethrough", false),
                            highlightHex = o.optString("highlightHex").takeIf { it.isNotBlank() },
                            textColorHex = o.optString("textColorHex").takeIf { it.isNotBlank() },
                            headingLevel = o.optInt("headingLevel", 0)
                        )
                    )
                }
            }
            val links = mutableListOf<NoteLink>()
            val linksArr = root.optJSONArray("links")
            if (linksArr != null) {
                for (i in 0 until linksArr.length()) {
                    val o = linksArr.getJSONObject(i)
                    links.add(NoteLink(o.optString("label"), o.optString("url")))
                }
            }
            val align = runCatching {
                TextAlignOption.valueOf(root.optString("alignment", TextAlignOption.START.name))
            }.getOrDefault(TextAlignOption.START)
            RichNotePayload(
                body = root.optString("body", ""),
                fontSizeSp = root.optInt("fontSizeSp", 16),
                alignment = align,
                formattingRuns = runs,
                links = links
            )
        }.getOrElse { RichNotePayload(body = json) }
    }

    fun encodeCode(payload: CodePayload): String {
        val root = JSONObject()
        root.put("language", payload.language.name)
        root.put("code", payload.code)
        root.put("collection", payload.collection)
        return root.toString()
    }

    fun decodeCode(json: String): CodePayload {
        if (json.isBlank()) return CodePayload()
        return runCatching {
            val root = JSONObject(json)
            CodePayload(
                language = CodeLanguage.fromName(root.optString("language", CodeLanguage.KOTLIN.name)),
                code = root.optString("code", ""),
                collection = root.optString("collection", "General")
            )
        }.getOrElse { CodePayload(code = json) }
    }

    fun encodeSecure(payload: SecurePayload): String {
        val root = JSONObject()
        root.put("serviceName", payload.serviceName)
        root.put("username", payload.username)
        root.put("passwordOrSecret", payload.passwordOrSecret)
        root.put("apiEndpoint", payload.apiEndpoint)
        root.put("pinValue", payload.pinValue)
        root.put("websiteUrl", payload.websiteUrl)
        root.put("notes", payload.notes)

        val customArr = JSONArray()
        payload.customFields.forEach { pair ->
            customArr.put(
                JSONObject().apply {
                    put("id", pair.id)
                    put("key", pair.key)
                    put("value", pair.value)
                    put("comment", pair.comment)
                }
            )
        }
        root.put("customFields", customArr)

        val envArr = JSONArray()
        payload.envPairs.forEach { pair ->
            envArr.put(
                JSONObject().apply {
                    put("id", pair.id)
                    put("key", pair.key)
                    put("value", pair.value)
                    put("comment", pair.comment)
                }
            )
        }
        root.put("envPairs", envArr)
        return root.toString()
    }

    fun decodeSecure(json: String): SecurePayload {
        if (json.isBlank()) return SecurePayload()
        return runCatching {
            val root = JSONObject(json)
            val customFields = parsePairs(root.optJSONArray("customFields"))
            val envPairs = parsePairs(root.optJSONArray("envPairs"))
            SecurePayload(
                serviceName = root.optString("serviceName", ""),
                username = root.optString("username", ""),
                passwordOrSecret = root.optString("passwordOrSecret", ""),
                apiEndpoint = root.optString("apiEndpoint", ""),
                pinValue = root.optString("pinValue", ""),
                websiteUrl = root.optString("websiteUrl", ""),
                notes = root.optString("notes", ""),
                customFields = customFields,
                envPairs = envPairs
            )
        }.getOrElse { SecurePayload(notes = json) }
    }

    private fun parsePairs(array: JSONArray?): List<EnvPair> {
        if (array == null) return emptyList()
        val result = mutableListOf<EnvPair>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                EnvPair(
                    id = obj.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                    key = obj.optString("key", ""),
                    value = obj.optString("value", ""),
                    comment = obj.optString("comment", "")
                )
            )
        }
        return result
    }

    fun encodeMedia(payload: MediaPayload): String {
        return JSONObject().apply {
            put("localRelativePath", payload.localRelativePath)
            put("originalFileName", payload.originalFileName)
            put("mimeType", payload.mimeType)
            put("sizeBytes", payload.sizeBytes)
            put("width", payload.width)
            put("height", payload.height)
            put("durationMs", payload.durationMs)
        }.toString()
    }

    fun decodeMedia(json: String): MediaPayload {
        if (json.isBlank()) return MediaPayload()
        return runCatching {
            val root = JSONObject(json)
            MediaPayload(
                localRelativePath = root.optString("localRelativePath", ""),
                originalFileName = root.optString("originalFileName", ""),
                mimeType = root.optString("mimeType", ""),
                sizeBytes = root.optLong("sizeBytes", 0L),
                width = root.optInt("width", 0),
                height = root.optInt("height", 0),
                durationMs = root.optLong("durationMs", 0L)
            )
        }.getOrElse { MediaPayload() }
    }

    fun formatEnvPairs(pairs: List<EnvPair>): String = buildString {
        pairs.filter { it.key.isNotBlank() }.forEach { pair ->
            if (pair.comment.isNotBlank()) {
                appendLine("# ${pair.comment.trim()}")
            }
            val safeValue = if (pair.value.contains(' ') || pair.value.contains('#')) {
                "\"${pair.value.replace("\"", "\\\"")}\""
            } else {
                pair.value
            }
            appendLine("${pair.key.trim()}=$safeValue")
        }
    }.trimEnd()

    fun parseEnvText(raw: String): List<EnvPair> {
        val result = mutableListOf<EnvPair>()
        var pendingComment = ""
        raw.lines().forEach { line ->
            val trimmed = line.trim()
            when {
                trimmed.isEmpty() -> Unit
                trimmed.startsWith("#") -> {
                    pendingComment = trimmed.removePrefix("#").trim()
                }
                trimmed.contains("=") -> {
                    val idx = trimmed.indexOf('=')
                    val key = trimmed.substring(0, idx).trim()
                    var value = trimmed.substring(idx + 1).trim()
                    if ((value.startsWith("\"") && value.endsWith("\"")) ||
                        (value.startsWith("'") && value.endsWith("'"))
                    ) {
                        if (value.length >= 2) {
                            value = value.substring(1, value.length - 1).replace("\\\"", "\"")
                        }
                    }
                    if (key.isNotBlank()) {
                        result.add(EnvPair(key = key, value = value, comment = pendingComment))
                    }
                    pendingComment = ""
                }
            }
        }
        return result
    }

    fun encodeTags(tags: List<String>): String =
        JSONArray(tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct()).toString()

    fun decodeTags(json: String): List<String> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { i -> arr.optString(i) }.filter { it.isNotBlank() }
        }.getOrElse {
            json.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        }
    }
}
