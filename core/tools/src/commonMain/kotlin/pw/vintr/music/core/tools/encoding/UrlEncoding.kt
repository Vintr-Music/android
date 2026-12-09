package pw.vintr.music.core.tools.encoding

private val URL_UNRESERVED = buildSet {
    for (c in 'a'..'z') add(c.code)
    for (c in 'A'..'Z') add(c.code)
    for (c in '0'..'9') add(c.code)
    add('-'.code)
    add('_'.code)
    add('.'.code)
    add('~'.code)
}

fun String.urlEncode(): String = buildString {
    encodeToByteArray().forEach { byte ->
        val code = byte.toInt() and 0xFF
        if (code in URL_UNRESERVED) {
            append(code.toChar())
        } else {
            append('%')
            append(code.toString(16).uppercase().padStart(2, '0'))
        }
    }
}
