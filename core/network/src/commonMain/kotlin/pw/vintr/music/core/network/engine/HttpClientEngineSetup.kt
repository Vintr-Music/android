package pw.vintr.music.core.network.engine

import io.ktor.client.HttpClientConfig

/**
 * Optional platform hook to configure the Ktor engine (e.g. share a prebuilt OkHttpClient).
 */
fun interface HttpClientEngineSetup {
    fun apply(config: HttpClientConfig<*>)
}

object NoOpHttpClientEngineSetup : HttpClientEngineSetup {
    override fun apply(config: HttpClientConfig<*>) = Unit
}
