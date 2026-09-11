package com.example.scan

/** Pure helpers for turning a base URL + wordlist into candidate paths. */
object UrlBuilder {

  /** Normalizes a user-supplied base URL: adds a scheme if missing, trims a trailing slash. */
  fun normalizeBaseUrl(raw: String): String {
    var url = raw.trim()
    if (url.isEmpty()) return url
    if (!url.startsWith("http://", ignoreCase = true) && !url.startsWith("https://", ignoreCase = true)) {
      url = "https://$url"
    }
    return url.trimEnd('/')
  }

  /** Cleans a single extension token: strips a leading dot and surrounding whitespace. */
  private fun cleanExtension(ext: String): String = ext.trim().removePrefix(".")

  /** Parses a comma/space separated extension string into a clean list. */
  fun parseExtensions(raw: String): List<String> =
    raw.split(',', ' ', '\n').map { cleanExtension(it) }.filter { it.isNotEmpty() }

  /** Parses raw wordlist text into individual words, skipping blanks and comments. */
  fun parseWords(raw: String): List<String> =
    raw.lineSequence()
      .map { it.trim() }
      .filter { it.isNotEmpty() && !it.startsWith("#") }
      .toList()

  /**
   * Expands a base URL, a word, and a set of extensions into the full candidate URLs to request.
   * The bare word is always included; each extension yields "word.ext".
   */
  fun candidatesFor(baseUrl: String, word: String, extensions: List<String>): List<String> {
    val trimmedWord = word.trim().removePrefix("/")
    if (trimmedWord.isEmpty()) return emptyList()
    val paths = buildList {
      add(trimmedWord)
      for (ext in extensions) add("$trimmedWord.$ext")
    }
    return paths.map { "$baseUrl/$it" }
  }
}
