package pw.vintr.music.core.tools.random

import kotlin.random.Random

fun generateRandomString(length: Int): String {
    val charPool: List<Char> = ('a'..'z') + ('A'..'Z') + ('0'..'9')

    return (1..length)
        .map { Random.nextInt(from = 0, until = charPool.size) }
        .map(charPool::get)
        .joinToString("")
}
