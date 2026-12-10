package com.droid.freetunnel.ui.screens

import com.droid.freetunnel.core.designsystem.ServerRow
import android.text.format.DateUtils
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.droid.freetunnel.data.Server
import com.droid.freetunnel.ui.ServersUi
import com.droid.freetunnel.core.designsystem.theme.OG

@Composable
fun ServersScreen(
    ui: ServersUi,
    onSearch: (String) -> Unit,
    onSelect: (Server) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = ui.query, onValueChange = onSearch,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search country") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            singleLine = true, shape = RoundedCornerShape(14.dp),
        )
        val countries = ui.servers.map { it.countryLong }.distinct().take(6)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = ui.query.isBlank(), onClick = { onSearch("") }, label = { Text("Fastest") })
            countries.take(3).forEach { c ->
                FilterChip(selected = ui.query == c, onClick = { onSearch(c) }, label = { Text(c) })
            }
        }
        val ago = if (ui.updatedAt > 0) DateUtils.getRelativeTimeSpanString(ui.updatedAt) else "never"
        Text("${ui.servers.size} servers · updated $ago", color = OG.TextMuted, fontSize = 12.sp)

        when {
            ui.loading && ui.servers.isEmpty() -> LinearProgressIndicator(Modifier.fillMaxWidth())
            ui.error != null && ui.servers.isEmpty() -> Text(ui.error, color = OG.Danger)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
            items(ui.filtered, key = { it.hostName + it.ip }) { s -> ServerRow(s, onClick = { onSelect(s) }) }
        }
    }
}
