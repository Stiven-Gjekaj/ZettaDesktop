package io.github.stivengjekaj.zettastream.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.stivengjekaj.zettastream.addon.Addon
import io.github.stivengjekaj.zettastream.source.Source
import io.github.stivengjekaj.zettastream.source.SourceKind
import io.github.stivengjekaj.zettastream.source.SourceList
import io.github.stivengjekaj.zettastream.ui.AppState
import io.github.stivengjekaj.zettastream.ui.components.PageTitle
import io.github.stivengjekaj.zettastream.ui.components.Sizes
import io.github.stivengjekaj.zettastream.ui.components.ZButton
import io.github.stivengjekaj.zettastream.ui.theme.Corner
import io.github.stivengjekaj.zettastream.ui.theme.Accent
import io.github.stivengjekaj.zettastream.ui.theme.Danger
import io.github.stivengjekaj.zettastream.ui.theme.SurfaceHigh
import io.github.stivengjekaj.zettastream.ui.theme.TextPrimary
import io.github.stivengjekaj.zettastream.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun SourcesScreen(app: AppState) {
    val c = app.container
    val tv = app.isTv
    val scope = rememberCoroutineScope()
    val sources by c.sources.sources.collectAsState()
    val addons by c.addons.addons.collectAsState()
    val live by c.live.live.collectAsState()
    var received by remember { mutableStateOf<Int?>(null) }
    var draft by remember(sources) { mutableStateOf(SourceList.format(sources)) }

    fun status(source: Source): Pair<String, Boolean> = when (source.kind) {
        SourceKind.Addon -> {
            val url = Addon.normalizeManifestUrl(source.url)
            addons.addons.firstOrNull { it.manifestUrl == url }?.let {
                ("Addon: ${it.name}" + (if (it.manifest.configurationRequired) " (needs configuration)" else "")) to true
            }
                ?: addons.failures[source.url]?.let { "Addon does not answer: $it" to false }
                ?: ("Addon: loading" to true)
        }
        SourceKind.Playlist -> live.failures[source.url]?.let { "Playlist does not load: $it" to false } ?: ("Playlist" to true)
        SourceKind.Guide -> live.failures[source.url]?.let { "Guide does not load: $it" to false } ?: ("TV guide" to true)
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = if (tv) 32.dp else 16.dp)) {
        item {
            PageTitle("Sources", tv)
        }
        item {
                Column(Modifier.padding(Sizes.gutter(tv))) {
                    Text("Paste one URL on each line: a Stremio addon manifest.json, an M3U playlist, or an XMLTV guide.",
                        color = TextSecondary, fontSize = 14.sp)
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = TextPrimary),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, autoCorrectEnabled = false),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp).padding(vertical = 10.dp),
                    )
                    ZButton(onClick = { scope.launch { received = c.sources.replace(draft).size } }, tv = tv, primary = true) {
                        Text("Save")
                    }
                    received?.let { Text("Saved $it sources.", color = Accent, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp)) }
                }
        }
        item {
            Text("Current list (${sources.size})", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = Sizes.gutter(tv), vertical = 8.dp))
        }
        items(sources, key = { it.url }) { source ->
            val (text, ok) = status(source)
            Column(
                Modifier.fillMaxWidth().padding(horizontal = Sizes.gutter(tv), vertical = 4.dp)
                    .clip(Corner).background(SurfaceHigh).padding(12.dp),
            ) {
                Text(text, color = if (ok) TextPrimary else Danger, fontSize = 15.sp)
                // Hide the path: a configured addon URL can hold a key.
                Text(source.url.substringBefore("://") + "://" + source.url.substringAfter("://").substringBefore('/') + "/...",
                    color = TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
