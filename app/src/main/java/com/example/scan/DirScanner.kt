package com.example.scan

import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Runs a directory/file enumeration against an HTTP server, mirroring gobuster's `dir` mode:
 * every wordlist entry (plus its extensions) is requested and the ones whose status code is a
 * "hit" are emitted as [ScanEvent.Hit].
 */
class DirScanner(client: OkHttpClient? = null) {

  private val baseClient: OkHttpClient =
    client
      ?: OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

  fun scan(config: ScanConfig): Flow<ScanEvent> =
    callbackFlow {
        val client =
          baseClient.newBuilder().followRedirects(config.followRedirects).followSslRedirects(config.followRedirects).build()

        val candidates =
          config.words.flatMap { word ->
            UrlBuilder.candidatesFor(config.baseUrl, word, config.extensions)
          }
        val total = candidates.size
        trySend(ScanEvent.Started(total))

        if (total == 0) {
          trySend(ScanEvent.Finished)
          close()
          return@callbackFlow
        }

        val semaphore = Semaphore(config.concurrency.coerceAtLeast(1))
        val completed = AtomicInteger(0)

        coroutineScope {
          for (url in candidates) {
            launch {
              semaphore.withPermit {
                ensureActive()
                requestOne(client, url, config)?.let { trySend(ScanEvent.Hit(it)) }
                val done = completed.incrementAndGet()
                trySend(ScanEvent.Progress(done, total))
              }
            }
          }
        }

        trySend(ScanEvent.Finished)
        close()
        awaitClose {}
      }
      .buffer()
      .flowOn(Dispatchers.IO)

  private fun requestOne(client: OkHttpClient, url: String, config: ScanConfig): ScanResult? {
    val request =
      Request.Builder().url(url).header("User-Agent", config.userAgent).get().build()
    return try {
      client.newCall(request).execute().use { response ->
        if (!config.matches(response.code)) return null
        val path = request.url.encodedPath
        val length = response.body?.contentLength() ?: -1L
        val location = response.header("Location")
        ScanResult(
          path = path,
          statusCode = response.code,
          contentLength = length,
          redirectLocation = location,
        )
      }
    } catch (_: IOException) {
      // Unreachable host / DNS failure / timeout for this word: treat as a miss.
      null
    } catch (_: IllegalArgumentException) {
      // Malformed URL produced by an odd wordlist entry.
      null
    }
  }
}
