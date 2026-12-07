package pw.vintr.music.core.network.client

import io.ktor.client.HttpClientConfig

expect fun HttpClientConfig<*>.installContentNegotiation()
