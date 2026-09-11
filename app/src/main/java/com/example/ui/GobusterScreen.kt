package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scan.ScanResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GobusterScreen(viewModel: GobusterViewModel = viewModel(), modifier: Modifier = Modifier) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = { TopAppBar(title = { Text("Gobuster") }) },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.padding(innerPadding)
          .padding(horizontal = 16.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        "Directory / file enumeration. Only scan systems you are authorized to test.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      OutlinedTextField(
        value = state.targetUrl,
        onValueChange = viewModel::onTargetUrlChange,
        label = { Text("Target URL") },
        placeholder = { Text("https://example.com") },
        singleLine = true,
        enabled = !state.isScanning,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
        modifier = Modifier.fillMaxWidth(),
      )

      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = state.extensions,
          onValueChange = viewModel::onExtensionsChange,
          label = { Text("Extensions") },
          placeholder = { Text("php,html,js") },
          singleLine = true,
          enabled = !state.isScanning,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = state.threads,
          onValueChange = viewModel::onThreadsChange,
          label = { Text("Threads") },
          singleLine = true,
          enabled = !state.isScanning,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(0.6f),
        )
      }

      OutlinedTextField(
        value = state.statusCodesToExclude,
        onValueChange = viewModel::onExcludeStatusChange,
        label = { Text("Exclude status codes") },
        placeholder = { Text("404") },
        singleLine = true,
        enabled = !state.isScanning,
        modifier = Modifier.fillMaxWidth(),
      )

      Row(verticalAlignment = Alignment.CenterVertically) {
        Switch(
          checked = state.followRedirects,
          onCheckedChange = viewModel::onFollowRedirectsChange,
          enabled = !state.isScanning,
        )
        Spacer(Modifier.height(0.dp))
        Text("  Follow redirects", style = MaterialTheme.typography.bodyMedium)
      }

      OutlinedTextField(
        value = state.wordlist,
        onValueChange = viewModel::onWordlistChange,
        label = { Text("Wordlist (one entry per line)") },
        enabled = !state.isScanning,
        modifier = Modifier.fillMaxWidth().height(140.dp),
      )

      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
          onClick = viewModel::startScan,
          enabled = state.canStart,
          modifier = Modifier.weight(1f),
        ) {
          Text("Start scan")
        }
        OutlinedButton(
          onClick = viewModel::stopScan,
          enabled = state.isScanning,
          modifier = Modifier.weight(1f),
        ) {
          Text("Stop")
        }
      }

      if (state.isScanning || state.total > 0) {
        val progress = if (state.total > 0) state.completed.toFloat() / state.total else 0f
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        Text(
          "${state.completed} / ${state.total} requests",
          style = MaterialTheme.typography.labelMedium,
        )
      }

      state.message?.let {
        Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
      }

      Text(
        "Results (${state.results.size})",
        style = MaterialTheme.typography.titleMedium,
      )
      ResultsList(state.results)
      Spacer(Modifier.height(16.dp))
    }
  }
}

@Composable
private fun ResultsList(results: List<ScanResult>) {
  LazyColumn(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    items(results) { result ->
      Card(modifier = Modifier.fillMaxWidth()) {
        Text(
          result.displayLine,
          modifier = Modifier.padding(10.dp),
          fontFamily = FontFamily.Monospace,
          style = MaterialTheme.typography.bodySmall,
        )
      }
    }
  }
}
