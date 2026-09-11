package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scan.DirScanner
import com.example.scan.ScanConfig
import com.example.scan.ScanEvent
import com.example.scan.ScanResult
import com.example.scan.UrlBuilder
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** UI state for the directory-enumeration screen. */
data class GobusterUiState(
  val targetUrl: String = "",
  val wordlist: String = GobusterViewModel.DEFAULT_WORDLIST,
  val extensions: String = "",
  val threads: String = "10",
  val statusCodesToExclude: String = "404",
  val followRedirects: Boolean = false,
  val isScanning: Boolean = false,
  val completed: Int = 0,
  val total: Int = 0,
  val results: List<ScanResult> = emptyList(),
  val message: String? = null,
) {
  val canStart: Boolean
    get() = !isScanning && targetUrl.isNotBlank() && wordlist.isNotBlank()
}

class GobusterViewModel(private val scanner: DirScanner = DirScanner()) : ViewModel() {

  private val _uiState = MutableStateFlow(GobusterUiState())
  val uiState: StateFlow<GobusterUiState> = _uiState.asStateFlow()

  private var scanJob: Job? = null

  fun onTargetUrlChange(value: String) = _uiState.update { it.copy(targetUrl = value) }

  fun onWordlistChange(value: String) = _uiState.update { it.copy(wordlist = value) }

  fun onExtensionsChange(value: String) = _uiState.update { it.copy(extensions = value) }

  fun onThreadsChange(value: String) =
    _uiState.update { it.copy(threads = value.filter { c -> c.isDigit() }.take(3)) }

  fun onExcludeStatusChange(value: String) =
    _uiState.update { it.copy(statusCodesToExclude = value) }

  fun onFollowRedirectsChange(value: Boolean) =
    _uiState.update { it.copy(followRedirects = value) }

  fun startScan() {
    val state = _uiState.value
    if (!state.canStart) return

    val config =
      ScanConfig(
        baseUrl = UrlBuilder.normalizeBaseUrl(state.targetUrl),
        words = UrlBuilder.parseWords(state.wordlist),
        extensions = UrlBuilder.parseExtensions(state.extensions),
        excludeStatusCodes = parseStatusCodes(state.statusCodesToExclude),
        concurrency = state.threads.toIntOrNull()?.coerceIn(1, 200) ?: 10,
        followRedirects = state.followRedirects,
      )

    if (config.words.isEmpty()) {
      _uiState.update { it.copy(message = "Wordlist is empty.") }
      return
    }

    _uiState.update {
      it.copy(isScanning = true, results = emptyList(), completed = 0, total = 0, message = null)
    }

    scanJob =
      viewModelScope.launch {
        scanner.scan(config).collect { event ->
          when (event) {
            is ScanEvent.Started -> _uiState.update { it.copy(total = event.totalRequests) }
            is ScanEvent.Hit ->
              _uiState.update { it.copy(results = it.results + event.result) }
            is ScanEvent.Progress ->
              _uiState.update { it.copy(completed = event.completed, total = event.total) }
            is ScanEvent.Failed ->
              _uiState.update { it.copy(message = event.message) }
            ScanEvent.Finished ->
              _uiState.update {
                it.copy(
                  isScanning = false,
                  message = "Done. ${it.results.size} hit(s) from ${it.total} request(s).",
                )
              }
          }
        }
      }
  }

  fun stopScan() {
    scanJob?.cancel()
    scanJob = null
    _uiState.update { it.copy(isScanning = false, message = "Scan cancelled.") }
  }

  override fun onCleared() {
    super.onCleared()
    scanJob?.cancel()
  }

  private fun parseStatusCodes(raw: String): Set<Int> =
    raw.split(',', ' ').mapNotNull { it.trim().toIntOrNull() }.toSet()

  companion object {
    val DEFAULT_WORDLIST =
      listOf(
          "admin",
          "administrator",
          "login",
          "index",
          "home",
          "dashboard",
          "api",
          "images",
          "img",
          "css",
          "js",
          "assets",
          "static",
          "uploads",
          "upload",
          "files",
          "backup",
          "backups",
          "test",
          "tmp",
          "temp",
          "config",
          "conf",
          "db",
          "database",
          "logs",
          "log",
          "private",
          "public",
          "secret",
          "old",
          "new",
          "dev",
          "staging",
          "wp-admin",
          "wp-content",
          "phpmyadmin",
          "server-status",
          "robots.txt",
          ".git",
          ".env",
        )
        .joinToString("\n")
  }
}
