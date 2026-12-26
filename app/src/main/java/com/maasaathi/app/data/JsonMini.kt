package com.maasaathi.app.data

/**
 * Minimal, dependency-free JSON reader/writer (pure Kotlin, JVM-testable).
 *
 * Bloom deliberately ships no JSON library and the Android `org.json`
 * classes are stubs in JVM unit tests, so backup/transfer code uses this
 * small strict parser instead. It implements RFC 8259 values only:
 * object, array, string, number, boolean, null. Numbers keep their raw
 * text so integer/double validation in the transfer layer stays exact.
 * Duplicate object keys: last wins (matches org.json / Gson behaviour).
 */
sealed interface JsonValue {
    data class Obj(val fields: Map<String, JsonValue>) : JsonValue {
        operator fun get(key: String): JsonValue? = fields[key]
    }
    data class Arr(val items: List<JsonValue>) : JsonValue
    data class Str(val value: String) : JsonValue
    data class Num(val raw: String) : JsonValue {
        fun asLong(): Long? = raw.toLongOrNull()
            ?: raw.toDoubleOrNull()?.takeIf { it.isFinite() && it == Math.floor(it) }
                ?.let { if (it in -9.0e18..9.0e18) it.toLong() else null }
        fun asDouble(): Double? = raw.toDoubleOrNull()?.takeIf { it.isFinite() }
        fun asInt(): Int? = asLong()?.takeIf { it in Int.MIN_VALUE..Int.MAX_VALUE }?.toInt()
    }
    data class Bool(val value: Boolean) : JsonValue
    data object Null : JsonValue
}

class JsonParseException(message: String) : Exception(message)

object JsonMini {
    /** Hard caps so a hostile backup file cannot exhaust memory. */
    const val MAX_DEPTH = 64
    const val MAX_NODES = 2_000_000

    fun parse(text: String): JsonValue {
        val p = Parser(text)
        p.skipWs()
        val value = p.value(0)
        p.skipWs()
        if (!p.atEnd()) throw JsonParseException("Trailing content at ${p.pos}")
        return value
    }

    fun stringify(value: JsonValue, indent: Int = 2): String {
        val sb = StringBuilder()
        write(sb, value, 0, indent)
        return sb.toString()
    }

    private fun write(sb: StringBuilder, v: JsonValue, depth: Int, indent: Int) {
        when (v) {
            is JsonValue.Null -> sb.append("null")
            is JsonValue.Bool -> sb.append(if (v.value) "true" else "false")
            is JsonValue.Num -> sb.append(v.raw)
            is JsonValue.Str -> writeString(sb, v.value)
            is JsonValue.Arr -> {
                if (v.items.isEmpty()) { sb.append("[]"); return }
                sb.append('[')
                v.items.forEachIndexed { i, item ->
                    if (i > 0) sb.append(',')
                    newline(sb, depth + 1, indent)
                    write(sb, item, depth + 1, indent)
                }
                newline(sb, depth, indent)
                sb.append(']')
            }
            is JsonValue.Obj -> {
                if (v.fields.isEmpty()) { sb.append("{}"); return }
                sb.append('{')
                var first = true
                for ((k, item) in v.fields) {
                    if (!first) sb.append(',')
                    first = false
                    newline(sb, depth + 1, indent)
                    writeString(sb, k)
                    sb.append(if (indent > 0) ": " else ":")
                    write(sb, item, depth + 1, indent)
                }
                newline(sb, depth, indent)
                sb.append('}')
            }
        }
    }

    private fun newline(sb: StringBuilder, depth: Int, indent: Int) {
        if (indent <= 0) return
        sb.append('\n')
        repeat(depth * indent) { sb.append(' ') }
    }

    private fun writeString(sb: StringBuilder, s: String) {
        sb.append('"')
        for (c in s) {
            when (c) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                else -> if (c < ' ') sb.append("\\u%04x".format(c.code)) else sb.append(c)
            }
        }
        sb.append('"')
    }

    private class Parser(private val text: String) {
        var pos = 0
        private var nodes = 0

        fun atEnd(): Boolean = pos >= text.length

        fun skipWs() {
            while (pos < text.length && text[pos] in " \t\n\r") pos++
        }

        private fun fail(msg: String): Nothing =
            throw JsonParseException("$msg at $pos")

        fun value(depth: Int): JsonValue {
            if (depth > MAX_DEPTH) fail("Nesting too deep")
            if (++nodes > MAX_NODES) fail("Too many values")
            if (atEnd()) fail("Unexpected end")
            return when (val c = text[pos]) {
                '{' -> obj(depth)
                '[' -> arr(depth)
                '"' -> JsonValue.Str(string())
                't' -> literal("true", JsonValue.Bool(true))
                'f' -> literal("false", JsonValue.Bool(false))
                'n' -> literal("null", JsonValue.Null)
                '-', in '0'..'9' -> number()
                else -> fail("Unexpected '$c'")
            }
        }

        private fun literal(word: String, v: JsonValue): JsonValue {
            if (!text.startsWith(word, pos)) fail("Bad literal")
            pos += word.length
            return v
        }

        private fun obj(depth: Int): JsonValue {
            pos++ // {
            val fields = LinkedHashMap<String, JsonValue>()
            skipWs()
            if (!atEnd() && text[pos] == '}') { pos++; return JsonValue.Obj(fields) }
            while (true) {
                skipWs()
                if (atEnd() || text[pos] != '"') fail("Expected object key")
                val key = string()
                skipWs()
                if (atEnd() || text[pos] != ':') fail("Expected ':'")
                pos++
                skipWs()
                fields[key] = value(depth + 1)
                skipWs()
                if (atEnd()) fail("Unterminated object")
                when (text[pos]) {
                    ',' -> pos++
                    '}' -> { pos++; return JsonValue.Obj(fields) }
                    else -> fail("Expected ',' or '}'")
                }
            }
        }

        private fun arr(depth: Int): JsonValue {
            pos++ // [
            val items = ArrayList<JsonValue>()
            skipWs()
            if (!atEnd() && text[pos] == ']') { pos++; return JsonValue.Arr(items) }
            while (true) {
                skipWs()
                items.add(value(depth + 1))
                skipWs()
                if (atEnd()) fail("Unterminated array")
                when (text[pos]) {
                    ',' -> pos++
                    ']' -> { pos++; return JsonValue.Arr(items) }
                    else -> fail("Expected ',' or ']'")
                }
            }
        }

        private fun string(): String {
            pos++ // opening quote
            val sb = StringBuilder()
            while (true) {
                if (atEnd()) fail("Unterminated string")
                val c = text[pos++]
                when (c) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (atEnd()) fail("Unterminated escape")
                        when (val e = text[pos++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> sb.append(unicodeEscape())
                            else -> fail("Bad escape '\\$e'")
                        }
                    }
                    else -> {
                        if (c < ' ') fail("Control character in string")
                        sb.append(c)
                    }
                }
            }
        }

        private fun unicodeEscape(): String {
            val hi = hex4()
            // Combine a surrogate pair when present; lone surrogates pass
            // through (lenient read, like org.json/Gson).
            if (hi in 0xD800..0xDBFF && pos + 1 < text.length &&
                text[pos] == '\\' && text[pos + 1] == 'u'
            ) {
                val save = pos
                pos += 2
                val lo = hex4()
                if (lo in 0xDC00..0xDFFF) {
                    val cp = 0x10000 + ((hi - 0xD800) shl 10) + (lo - 0xDC00)
                    return String(Character.toChars(cp))
                }
                pos = save
            }
            return hi.toChar().toString()
        }

        private fun hex4(): Int {
            if (pos + 4 > text.length) fail("Bad \\u escape")
            var v = 0
            repeat(4) {
                val d = text[pos++].digitToIntOrNull(16) ?: fail("Bad \\u escape")
                v = v * 16 + d
            }
            return v
        }

        private fun number(): JsonValue {
            val start = pos
            if (text[pos] == '-') pos++
            if (atEnd()) fail("Bad number")
            when {
                text[pos] == '0' -> pos++
                text[pos] in '1'..'9' -> while (!atEnd() && text[pos].isDigit()) pos++
                else -> fail("Bad number")
            }
            if (!atEnd() && text[pos] == '.') {
                pos++
                if (atEnd() || !text[pos].isDigit()) fail("Bad number")
                while (!atEnd() && text[pos].isDigit()) pos++
            }
            if (!atEnd() && (text[pos] == 'e' || text[pos] == 'E')) {
                pos++
                if (!atEnd() && (text[pos] == '+' || text[pos] == '-')) pos++
                if (atEnd() || !text[pos].isDigit()) fail("Bad number")
                while (!atEnd() && text[pos].isDigit()) pos++
            }
            return JsonValue.Num(text.substring(start, pos))
        }
    }
}

// Small builders so transfer code reads declaratively.
fun jObj(vararg pairs: Pair<String, JsonValue?>): JsonValue.Obj =
    JsonValue.Obj(linkedMapOf<String, JsonValue>().apply {
        for ((k, v) in pairs) if (v != null) put(k, v)
    })

fun jArr(items: List<JsonValue>): JsonValue.Arr = JsonValue.Arr(items)
fun jStr(v: String): JsonValue = JsonValue.Str(v)
fun jBool(v: Boolean): JsonValue = JsonValue.Bool(v)
fun jNum(v: Long): JsonValue = JsonValue.Num(v.toString())
fun jNum(v: Int): JsonValue = JsonValue.Num(v.toString())
fun jNum(v: Double): JsonValue {
    require(v.isFinite()) { "Non-finite number cannot be written as JSON" }
    // Integral doubles write without a fraction (65.0 -> "65.0" kept for
    // .apt Float fields is handled by callers that need it).
    return JsonValue.Num(
        if (v == Math.floor(v) && Math.abs(v) < 1e15) v.toLong().toString()
        else v.toString()
    )
}
fun jNumOrNull(v: Double?): JsonValue = v?.let { jNum(it) } ?: JsonValue.Null
fun jNumOrNull(v: Long?): JsonValue = v?.let { jNum(it) } ?: JsonValue.Null
fun jNumOrNull(v: Int?): JsonValue = v?.let { jNum(it) } ?: JsonValue.Null
