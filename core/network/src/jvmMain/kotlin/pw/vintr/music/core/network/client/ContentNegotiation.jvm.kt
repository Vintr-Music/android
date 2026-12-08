package pw.vintr.music.core.network.client

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.gson.gson

actual fun HttpClientConfig<*>.installContentNegotiation() {
    install(ContentNegotiation) { gson() }
}
