package com.example.scan

/** A single wordlist entry that produced a response worth showing. */
data class ScanResult(
  val path: String,
  val statusCode: Int,
  val contentLength: Long,
  val redirectLocation: String? = null,
) {
  val displayLine: String
    get() =
      buildString {
        append(path)
        append("  (Status: ")
        append(statusCode)
        append(")")
        if (contentLength >= 0) {
          append(" [Size: ")
          append(contentLength)
          append("]")
        }
        if (!redirectLocation.isNullOrBlank()) {
          append(" -> ")
          append(redirectLocation)
        }
      }
}

/** Configuration for a directory/file enumeration run. */
data class ScanConfig(
  val baseUrl: String,
  val words: List<String>,
  /** File extensions to append to each word, e.g. ["php", "html"]. */
  val extensions: List<String> = emptyList(),
  /** HTTP status codes that count as a hit. Empty means "everything except the blacklist". */
  val includeStatusCodes: Set<Int> = emptySet(),
  /** HTTP status codes to always ignore. */
  val excludeStatusCodes: Set<Int> = setOf(404),
  val concurrency: Int = 10,
  val followRedirects: Boolean = false,
  val userAgent: String = "gobuster-android/1.0",
) {
  fun matches(statusCode: Int): Boolean {
    if (statusCode in excludeStatusCodes) return false
    if (includeStatusCodes.isEmpty()) return true
    return statusCode in includeStatusCodes
  }
}

/** Progress and lifecycle events emitted while a scan runs. */
sealed interface ScanEvent {
  data class Started(val totalRequests: Int) : ScanEvent

  data class Hit(val result: ScanResult) : ScanEvent

  data class Progress(val completed: Int, val total: Int) : ScanEvent

  data class Failed(val message: String) : ScanEvent

  data object Finished : ScanEvent
}
