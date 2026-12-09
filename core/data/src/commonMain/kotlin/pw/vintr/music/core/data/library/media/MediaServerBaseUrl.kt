package pw.vintr.music.core.data.library.media

interface MediaServerBaseUrlProvider {
    fun get(): String
}

class MediaServerBaseUrlProviderImpl(
    private val baseUrl: String,
) : MediaServerBaseUrlProvider {
    override fun get(): String = baseUrl
}
