package pw.vintr.music.core.network.engine

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.java.Java

actual fun platformHttpClientEngineFactory(): HttpClientEngineFactory<*> = Java
