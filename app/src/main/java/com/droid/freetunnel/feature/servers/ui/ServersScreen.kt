package com.droid.freetunnel.feature.servers.ui

import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.tooling.preview.Preview
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme
import com.droid.freetunnel.provider.Server
import com.droid.freetunnel.R
import androidx.compose.ui.res.stringResource
import com.droid.freetunnel.feature.servers.viewmodel.ServersUiEvent
import com.droid.freetunnel.feature.servers.viewmodel.ServersUiState
import com.droid.freetunnel.core.designsystem.components.ServerRow
import android.text.format.DateUtils
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.droid.freetunnel.core.designsystem.theme.OG

@Composable
fun ServersScreen(
    ui: ServersUiState,
    onEvent: (ServersUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val onSearch = { query: String -> onEvent(ServersUiEvent.Search(query)) }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = ui.query, onValueChange = onSearch,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.search_country)) },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            singleLine = true, shape = RoundedCornerShape(14.dp),
        )
        val countries = ui.servers.map { it.countryName }.distinct().take(6)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = ui.query.isBlank(), onClick = { onSearch("") }, label = { Text(stringResource(R.string.fastest)) })
            countries.take(3).forEach { c ->
                FilterChip(selected = ui.query == c, onClick = { onSearch(c) }, label = { Text(c) })
            }
        }
        val ago = if (ui.updatedAt > 0) DateUtils.getRelativeTimeSpanString(ui.updatedAt) else stringResource(R.string.never)
        Text(pluralStringResource(R.plurals.servers_updated, ui.servers.size, ui.servers.size, ago), color = OG.TextMuted, fontSize = 12.sp)

        if (ui.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (ui.error != null) Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.servers_load_failed, ui.error),
                color = OG.Danger, fontSize = 13.sp, modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { onEvent(ServersUiEvent.Refresh) }) { Text(stringResource(R.string.retry)) }
        } else if (!ui.loading && ui.filtered.isEmpty() && ui.updatedAt > 0) {
            Text(stringResource(R.string.servers_none), color = OG.TextMuted, fontSize = 13.sp)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
            items(ui.filtered, key = { it.host + it.ip }) { s -> ServerRow(s, onClick = { onEvent(ServersUiEvent.Select(s)) }) }
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun ServersScreenPreview() {
    FreeTunnelTheme { ServersScreen(ServersUiState(servers = listOf(previewServer)), {}) }
}

private val previewServer = Server(
    host = "jp-01.example.net", ip = "203.0.113.10", pingMs = 24,
    countryName = "Japan", countryCode = "JP", openVpnConfig = "",
)
