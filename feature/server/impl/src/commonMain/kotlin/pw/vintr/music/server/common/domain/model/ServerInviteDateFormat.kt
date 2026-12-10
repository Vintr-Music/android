package pw.vintr.music.server.common.domain.model

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime

private const val INPUT_DATE_PATTERN_PARTS = 3

internal fun parseInviteExpiryToMillis(expiry: String?): Long? {
    if (expiry.isNullOrBlank()) return null

  return runCatching {
        val parts = expiry.split("-")
        if (parts.size != INPUT_DATE_PATTERN_PARTS) return null

        LocalDate(parts[2].toInt(), parts[1].toInt(), parts[0].toInt())
            .atStartOfDayIn(TimeZone.currentSystemDefault())
            .toEpochMilliseconds()
    }.getOrNull()
}

internal fun formatInviteExpiryMillis(millis: Long): String {
    val date = Instant.fromEpochMilliseconds(millis)
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .date

    val day = date.dayOfMonth.toString().padStart(2, '0')
    val month = date.monthNumber.toString().padStart(2, '0')

    return "$day.$month.${date.year}"
}