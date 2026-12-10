package pw.vintr.music.playlist.common.data.source

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import pw.vintr.music.playlist.common.data.dto.PlaylistCreateDto
import pw.vintr.music.playlist.common.data.dto.PlaylistDto
import pw.vintr.music.playlist.common.data.dto.PlaylistUpdateDto
import pw.vintr.music.playlist.common.data.dto.PlaylistUpdateRecordsDto
import pw.vintr.music.playlist.common.data.dto.record.PlaylistRecordCreateDto
import pw.vintr.music.playlist.common.data.dto.record.PlaylistRecordDto

internal class PlaylistRemoteDataSource(private val client: HttpClient) {

    suspend fun getPlaylists(containsTrackId: String? = null): List<PlaylistDto> = client.get {
        url("api/playlist/list")
        containsTrackId?.let { parameter("withTrack", it) }
    }.body()

    suspend fun getPlaylistById(playlistId: String): PlaylistDto = client.get {
        url("api/playlist/by-id")
        parameter("id", playlistId)
    }.body()

    suspend fun createPlaylist(dto: PlaylistCreateDto): PlaylistDto = client.post {
        url("api/playlist")
        setBody(dto)
    }.body()

    suspend fun updatePlaylist(dto: PlaylistUpdateDto): PlaylistDto = client.patch {
        url("api/playlist")
        setBody(dto)
    }.body()

    suspend fun removePlaylist(playlistId: String) = client.delete {
        url("api/playlist")
        parameter("id", playlistId)
    }

    suspend fun getPlaylistTracks(playlistId: String): List<PlaylistRecordDto> = client.get {
        url("api/playlist/tracks/list")
        parameter("id", playlistId)
    }.body()

    suspend fun addPlaylistTrack(dto: PlaylistRecordCreateDto): PlaylistRecordDto = client.post {
        url("api/playlist/tracks")
        setBody(dto)
    }.body()

    suspend fun removePlaylistTrack(playlistId: String, recordId: String) = client.delete {
        url("api/playlist/tracks")
        parameter("playlistId", playlistId)
        parameter("recordId", recordId)
    }

    suspend fun updatePlaylistTracks(
        dto: PlaylistUpdateRecordsDto,
    ): List<PlaylistRecordDto> = client.patch {
        url("api/playlist/tracks")
        setBody(dto)
    }.body()
}
