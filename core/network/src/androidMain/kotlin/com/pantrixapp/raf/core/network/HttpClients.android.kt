package com.pantrixapp.raf.core.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.engine.okhttp.OkHttpConfig
import okhttp3.Interceptor
import okhttp3.RequestBody
import okio.BufferedSink

internal actual val platformEngine: HttpClientEngineFactory<*> get() = PostingOnce

/**
 * OkHttp, which sends what is posted once. By itself it sends a request again where its connection broke before the
 * answer came, and the server may have had the first one: a payment would be taken twice. The other platforms' do that
 * with what is only asked for.
 */
private object PostingOnce : HttpClientEngineFactory<OkHttpConfig> {
    override fun create(block: OkHttpConfig.() -> Unit): HttpClientEngine = OkHttp.create {
        addInterceptor(PostedOnce)
        block()
    }
}

private val PostedOnce = Interceptor { chain ->
    val request = chain.request()
    val body = request.body
    if (request.method != "POST" || body == null) return@Interceptor chain.proceed(request)
    chain.proceed(request.newBuilder().post(OneShot(body)).build())
}

private class OneShot(private val body: RequestBody) : RequestBody() {
    override fun contentType() = body.contentType()

    override fun contentLength() = body.contentLength()

    override fun writeTo(sink: BufferedSink) = body.writeTo(sink)

    override fun isOneShot() = true
}
