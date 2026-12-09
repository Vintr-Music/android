package pw.vintr.music.core.tools.http

import pw.vintr.music.core.tools.encoding.urlEncode

object MediaUrlBuilder {

    fun player(baseUrl: String, filePath: String) =
        baseUrl + "api/player/?key=${filePath.urlEncode()}"

    fun artworkForTrack(baseUrl: String, filePath: String) =
        baseUrl + "api/library/artworks/track?key=${filePath.urlEncode()}"

    fun artworkForAlbum(baseUrl: String, artist: String, album: String): String {
        val encodedArtistName = artist.urlEncode()
        val encodedAlbumName = album.urlEncode()
        return baseUrl +
            "api/library/artworks/album?artist=$encodedArtistName&album=$encodedAlbumName"
    }

    fun artworkForArtist(baseUrl: String, artist: String) =
        baseUrl + "api/library/artworks/artist?artist=${artist.urlEncode()}"

    fun artworkForPlaylist(baseUrl: String, id: String) =
        baseUrl + "api/library/artworks/playlist?id=${id.urlEncode()}"
}
