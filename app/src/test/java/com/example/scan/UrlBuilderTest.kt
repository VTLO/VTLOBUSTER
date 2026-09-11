package com.example.scan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlBuilderTest {

  @Test
  fun normalizeBaseUrl_addsSchemeAndTrimsSlash() {
    assertEquals("https://example.com", UrlBuilder.normalizeBaseUrl("example.com/"))
    assertEquals("http://example.com", UrlBuilder.normalizeBaseUrl("  http://example.com  "))
    assertEquals("https://example.com", UrlBuilder.normalizeBaseUrl("https://example.com"))
  }

  @Test
  fun parseWords_skipsBlanksAndComments() {
    val words = UrlBuilder.parseWords("admin\n\n# a comment\n  login  \n")
    assertEquals(listOf("admin", "login"), words)
  }

  @Test
  fun parseExtensions_handlesDotsAndSeparators() {
    assertEquals(listOf("php", "html", "js"), UrlBuilder.parseExtensions(".php, html js"))
    assertTrue(UrlBuilder.parseExtensions("  ").isEmpty())
  }

  @Test
  fun candidatesFor_expandsWordAndExtensions() {
    val urls = UrlBuilder.candidatesFor("https://example.com", "admin", listOf("php", "html"))
    assertEquals(
      listOf(
        "https://example.com/admin",
        "https://example.com/admin.php",
        "https://example.com/admin.html",
      ),
      urls,
    )
  }

  @Test
  fun candidatesFor_stripsLeadingSlashAndSkipsEmpty() {
    assertEquals(listOf("https://example.com/admin"), UrlBuilder.candidatesFor("https://example.com", "/admin", emptyList()))
    assertTrue(UrlBuilder.candidatesFor("https://example.com", "   ", emptyList()).isEmpty())
  }

  @Test
  fun scanConfig_matchesRespectsIncludeAndExclude() {
    val excludeOnly = ScanConfig(baseUrl = "https://x", words = emptyList())
    assertFalse(excludeOnly.matches(404))
    assertTrue(excludeOnly.matches(200))

    val includeSpecific =
      ScanConfig(baseUrl = "https://x", words = emptyList(), includeStatusCodes = setOf(200, 301))
    assertTrue(includeSpecific.matches(301))
    assertFalse(includeSpecific.matches(500))
  }
}
