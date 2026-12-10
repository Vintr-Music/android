package pw.vintr.music.core.data.pagination

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PageDto<T>(
    @SerialName("data")
    val data: List<T> = emptyList(),
    @SerialName("count")
    val count: Int = 0,
)
