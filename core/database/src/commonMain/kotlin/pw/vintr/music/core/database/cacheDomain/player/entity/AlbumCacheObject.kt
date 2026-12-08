package pw.vintr.music.core.database.cacheDomain.player.entity

/**
 * Embedded album fields on [PlayerSessionCacheObject].
 */
data class AlbumCacheObject(
    val name: String? = null,
    val artist: String = "",
    val year: Int? = null,
)
