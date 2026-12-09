package pw.vintr.music.core.data.pagination

/**
 * Gson binds [data]/[count] by field name. Keep those names in release via ProGuard
 * (`PageDto` has no `@SerializedName` because this type lives in commonMain).
 */
data class PageDto<T>(
    val data: List<T>,
    val count: Int,
)
