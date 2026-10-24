package io.github.stivengjekaj.zettastream.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.stivengjekaj.zettastream.ui.theme.Accent
import io.github.stivengjekaj.zettastream.ui.theme.Corner
import io.github.stivengjekaj.zettastream.ui.theme.OnAccent
import io.github.stivengjekaj.zettastream.ui.theme.Surface
import io.github.stivengjekaj.zettastream.ui.theme.TextPrimary
import io.github.stivengjekaj.zettastream.ui.theme.TextSecondary
import io.github.stivengjekaj.zettastream.player.VlcPlayer

/** One track that the viewer can choose: "Off", a track of the stream, or a subtitle file of an addon. */
sealed interface TrackChoice {
    val label: String

    data object Off : TrackChoice { override val label = "Off" }
    data class Stream(val id: Int, override val label: String) : TrackChoice
    data class File(val url: String, override val label: String) : TrackChoice
}

/** One row of the options panel. Left and Right change the value. OK runs [onSelect] when it is set. */
data class OptionRow(
    val label: String,
    val value: String,
    val onPrevious: () -> Unit = {},
    val onNext: () -> Unit = {},
    val onSelect: (() -> Unit)? = null,
)

object TrackChoices {
    /** Off, the subtitle tracks of the stream, then the subtitle files of the addons. */
    fun subtitles(player: VlcPlayer, files: List<Pair<String, String>>): List<TrackChoice> =
        listOf(TrackChoice.Off) +
            player.subtitleTracks().map { TrackChoice.Stream(it.id, it.label) } +
            files.map { (url, label) -> TrackChoice.File(url, label) }

    fun audio(player: VlcPlayer): List<TrackChoice> = player.audioTracks().map { TrackChoice.Stream(it.id, it.label) }

    fun currentSubtitle(player: VlcPlayer, choices: List<TrackChoice>): Int {
        val id = player.subtitleTrack()
        if (id < 0) return 0
        val i = choices.indexOfFirst { (it is TrackChoice.Stream && it.id == id) || (it is TrackChoice.File && player.addedTrack(it.url) == id) }
        return if (i >= 0) i else 0
    }

    fun currentAudio(player: VlcPlayer, choices: List<TrackChoice>): Int =
        choices.indexOfFirst { it is TrackChoice.Stream && it.id == player.audioTrack() }.coerceAtLeast(0)

    fun selectSubtitle(player: VlcPlayer, choice: TrackChoice) = when (choice) {
        TrackChoice.Off -> player.subtitlesOff()
        is TrackChoice.Stream -> player.selectSubtitle(choice.id)
        is TrackChoice.File -> player.addSubtitle(choice.url)
    }

    fun selectAudio(player: VlcPlayer, choice: TrackChoice) {
        if (choice is TrackChoice.Stream) player.selectAudio(choice.id)
    }
}

/** The options panel on the right side of the player. */
@Composable
fun PlayerOptionsPanel(rows: List<OptionRow>, focused: Int, modifier: Modifier = Modifier, onClick: (Int) -> Unit = {}) {
    Column(
        modifier
            .fillMaxHeight()
            .width(440.dp)
            .background(Color.Black.copy(alpha = 0.88f))
            .padding(horizontal = 24.dp, vertical = 40.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Options", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Up and Down: choose. Left and Right: change. Enter: select. Esc: close. A click changes a row.", color = TextSecondary, fontSize = 12.sp)
        Spacer(Modifier.padding(4.dp))
        // A list that scrolls, so that each row can come into view on a small screen.
        val list = rememberLazyListState()
        LaunchedEffect(focused) {
            val visible = list.layoutInfo.visibleItemsInfo
            val first = visible.firstOrNull()?.index ?: 0
            val last = visible.lastOrNull()?.index ?: 0
            if (focused <= first || focused >= last) list.animateScrollToItem((focused - 2).coerceAtLeast(0))
        }
        LazyColumn(state = list, verticalArrangement = Arrangement.spacedBy(8.dp), userScrollEnabled = false) {
            itemsIndexed(rows) { i, row ->
                val on = i == focused
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(Corner)
                        .background(if (on) Accent else Surface)
                        .border(1.dp, if (on) Accent else Color(0xFF2E2E2E), Corner)
                        .clickable { onClick(i); row.onSelect?.invoke() ?: row.onNext() }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(row.label, color = if (on) OnAccent else TextSecondary, fontSize = 15.sp, modifier = Modifier.width(150.dp))
                    Text(
                        if (row.onSelect != null) row.value else "‹  ${row.value}  ›",
                        color = if (on) OnAccent else TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
