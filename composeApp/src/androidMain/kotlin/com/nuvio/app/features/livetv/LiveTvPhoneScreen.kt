package com.nuvio.app.features.livetv

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.nuvio.app.features.iptv.IptvPlaylist
import com.nuvio.app.features.iptv.IptvPlaylistType
import com.nuvio.app.features.livescores.LiveCompetition
import com.nuvio.app.features.livescores.LiveMatch
import com.nuvio.app.features.livescores.LiveTeam
import com.nuvio.app.features.livescores.MatchPhase
import com.nuvio.app.features.player.PlayerLaunch
import com.nuvio.livetv.core.LiveChannel
import com.nuvio.livetv.core.MatchedGuide
import com.nuvio.livetv.core.Programme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * The phone's Live TV tab: three tabs (Guide, Sports, Sources) built for touch.
 * Guide is a channel list with what's on now and next; tap to watch, star to keep at the top.
 * Sports lists the day's matches in the chosen leagues with live scores and the channels showing them.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveTvPhoneScreen(modifier: Modifier = Modifier, onPlay: (PlayerLaunch) -> Unit) {
    val vm: LiveTvGuideViewModel = viewModel { LiveTvGuideViewModel() }
    val tab by vm.tab.collectAsState()
    val notice by vm.notice.collectAsState()
    val play: (String) -> Unit = { id -> vm.play(id, onPlay) }

    LaunchedEffect(notice) {
        if (notice?.error == true) {
            delay(6_000)
            vm.dismissNotice()
        }
    }

    Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            PrimaryTabRow(selectedTabIndex = tab.ordinal) {
                LiveTvTab.entries.forEach { t ->
                    Tab(
                        selected = t == tab,
                        onClick = { vm.selectTab(t) },
                        text = { Text(t.label, fontWeight = if (t == tab) FontWeight.SemiBold else FontWeight.Normal) },
                    )
                }
            }
            when (tab) {
                LiveTvTab.Guide -> GuideTab(vm, play)
                LiveTvTab.Sports -> SportsTab(vm, play)
                LiveTvTab.Sources -> SourcesTab(vm)
            }
        }
        notice?.let { n ->
            Snackbar(
                modifier = Modifier.align(Alignment.BottomCenter).padding(start = 16.dp, end = 16.dp, bottom = 96.dp),
                containerColor = if (n.error) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.inverseSurface,
                contentColor = if (n.error) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.inverseOnSurface,
                action = if (n.error) ({ TextButton(onClick = vm::dismissNotice) { Text("OK") } }) else null,
            ) { Text(n.text) }
        }
    }
}

// region Guide

private val CLOCK: DateTimeFormatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)

private fun clock(ms: Long): String = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalTime().format(CLOCK)

@Composable
private fun GuideTab(vm: LiveTvGuideViewModel, play: (String) -> Unit) {
    val state by vm.uiState.collectAsState()
    when (val load = state.load) {
        LiveTvLoadState.NotConfigured -> Unit // the Sources tab shows instead
        LiveTvLoadState.Loading -> CenterNote("Loading your channels…", "This takes a moment the first time.", loading = true)
        is LiveTvLoadState.Failed -> CenterNote(
            "Couldn't load your channels",
            load.message,
            action = "Try again" to { vm.refresh(); Unit },
        )
        is LiveTvLoadState.Ready -> {
            var query by remember { mutableStateOf("") }
            var expanded by remember { mutableStateOf<String?>(null) }
            val guide = load.snapshot.guide
            val shown = remember(state.channels, query) {
                val q = query.trim()
                if (q.isEmpty()) state.channels
                else state.channels.filter { c ->
                    c.name.contains(q, ignoreCase = true) ||
                        guide.nowNext(c, state.nowMs).first?.title?.contains(q, ignoreCase = true) == true
                }
            }
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        placeholder = { Text("Search channels or shows") },
                    )
                    IconButton(onClick = { vm.refresh() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh channels and listings")
                    }
                }
                FilterRow(state.filter, state.groups, state.favorites.isNotEmpty(), vm::selectFilter)
                if (load.refreshing) LinearProgressIndicator(Modifier.fillMaxWidth())
                load.snapshot.guideError?.let {
                    Text(
                        "Listings didn't load: $it",
                        Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (shown.isEmpty()) {
                    CenterNote(
                        if (query.isNotBlank()) "Nothing matches \"${query.trim()}\"" else "No channels here",
                        if (state.filter == ChannelFilter.Favorites) "Tap the star on a channel to add it to Favourites." else "Try another group.",
                    )
                } else {
                    LazyColumn(contentPadding = PaddingValues(bottom = 120.dp)) {
                        items(shown, key = { it.id }) { channel ->
                            ChannelRow(
                                channel = channel,
                                nowMs = state.nowMs,
                                nowNext = guide.nowNext(channel, state.nowMs),
                                upcoming = if (expanded == channel.id) {
                                    (guide as? MatchedGuide)?.index?.all(channel.id).orEmpty()
                                        .filter { it.endMs > state.nowMs }.take(8)
                                } else {
                                    emptyList()
                                },
                                favourite = channel.id in state.favorites,
                                onPlay = { play(channel.id) },
                                onToggleFavourite = { vm.toggleFavorite(channel.id) },
                                onToggleExpand = { expanded = if (expanded == channel.id) null else channel.id },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterRow(
    selected: ChannelFilter,
    groups: List<String>,
    hasFavourites: Boolean,
    onSelect: (ChannelFilter) -> Unit,
) {
    val filters = buildList {
        add(ChannelFilter.All)
        if (hasFavourites) add(ChannelFilter.Favorites)
        groups.forEach { add(ChannelFilter.Group(it)) }
    }
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(filters, key = { it.toString() }) { f ->
            FilterChip(
                selected = f == selected,
                onClick = { onSelect(f) },
                label = {
                    Text(
                        when (f) {
                            ChannelFilter.All -> "All"
                            ChannelFilter.Favorites -> "★ Favourites"
                            is ChannelFilter.Group -> f.name
                        },
                        maxLines = 1,
                    )
                },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChannelRow(
    channel: LiveChannel,
    nowMs: Long,
    nowNext: Pair<Programme?, Programme?>,
    upcoming: List<Programme>,
    favourite: Boolean,
    onPlay: () -> Unit,
    onToggleFavourite: () -> Unit,
    onToggleExpand: () -> Unit,
) {
    val (now, next) = nowNext
    Column(
        Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onPlay, onLongClick = onToggleExpand)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                if (channel.logoUrl != null) {
                    AsyncImage(model = channel.logoUrl, contentDescription = null, modifier = Modifier.fillMaxSize().padding(4.dp))
                } else {
                    Text(channel.name.take(2).uppercase(Locale.getDefault()), style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    listOfNotNull(channel.number?.toString(), channel.name).joinToString("  "),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    now?.title ?: "No listings",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (now != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (now != null && now.endMs > now.startMs) {
                    LinearProgressIndicator(
                        progress = { ((nowMs - now.startMs).toFloat() / (now.endMs - now.startMs)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).height(3.dp),
                    )
                }
                next?.let {
                    Text(
                        "Next ${clock(it.startMs)}  ${it.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(onClick = onToggleFavourite) {
                Icon(
                    if (favourite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = if (favourite) "Remove from favourites" else "Add to favourites",
                    tint = if (favourite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (upcoming.isNotEmpty()) {
            Column(Modifier.padding(start = 60.dp, top = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                upcoming.forEach { p ->
                    Text(
                        "${clock(p.startMs)}  ${p.title}",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

// endregion

// region Sports

private val SHORT_DAY: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE d", Locale.getDefault())

private fun dayLabel(day: LocalDate, today: LocalDate): String = when (day) {
    today -> "Today"
    today.minusDays(1) -> "Yesterday"
    today.plusDays(1) -> "Tomorrow"
    else -> day.format(SHORT_DAY)
}

private fun LiveMatch.isLive() = phase == MatchPhase.Live || phase == MatchPhase.HalfTime

private fun LiveMatch.statusText(): String = when (phase) {
    MatchPhase.Live -> clock?.takeIf { it.isNotBlank() } ?: "Live"
    MatchPhase.HalfTime -> "Half-time"
    MatchPhase.Finished -> "Full time"
    MatchPhase.Postponed -> "Postponed"
    MatchPhase.Before -> startEpochMs?.let { clock(it) } ?: "Time to be confirmed"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SportsTab(vm: LiveTvGuideViewModel, play: (String) -> Unit) {
    val state by vm.sportsState.collectAsState()
    val s = state ?: run {
        CenterNote("Loading sports…", "", loading = true)
        return
    }
    var picking by remember { mutableStateOf(false) }
    val favouriteKeys = remember(s.favouriteTeams) { s.favouriteTeams.map { it.sport to it.id }.toSet() }

    Column(Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(s.days, key = { it.toEpochDay() }) { day ->
                FilterChip(
                    selected = day == s.day,
                    onClick = { vm.selectSportsDay(day) },
                    label = { Text(dayLabel(day, s.today)) },
                )
            }
            item {
                OutlinedButton(onClick = { picking = true }) { Text("Leagues (${s.leagueKeys.size})") }
            }
        }
        val result = s.result
        when {
            s.leagueKeys.isEmpty() -> CenterNote(
                "No leagues picked",
                "Pick the leagues you follow and their matches show here with live scores.",
                action = "Pick leagues" to { picking = true },
            )
            result == null -> CenterNote("Loading matches…", "", loading = true)
            result.sections.isEmpty() && result.loading -> CenterNote("Loading matches…", "", loading = true)
            result.sections.isEmpty() -> CenterNote(
                "Nothing on ${dayLabel(s.day, s.today).lowercase(Locale.getDefault())}",
                "No matches in your leagues that day. Try another day or add leagues.",
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                result.sections.forEach { section ->
                    item(key = "h:" + section.title) {
                        Text(
                            "${section.title} · ${section.matches.size}",
                            Modifier.padding(top = 12.dp, bottom = 2.dp),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items(section.matches, key = { section.title + ":" + it.match.feed + ":" + it.match.id }) { m ->
                        MatchCard(m, favouriteKeys, play, vm::toggleFavouriteTeam)
                    }
                }
                if (result.loading) item { LinearProgressIndicator(Modifier.fillMaxWidth().padding(8.dp)) }
            }
        }
    }

    if (picking) {
        ModalBottomSheet(onDismissRequest = { picking = false }) {
            LeaguePicker(s.allLeagues, s.leagueKeys) { keys ->
                vm.setLeagues(keys)
                picking = false
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MatchCard(
    item: SportMatch,
    favouriteKeys: Set<Pair<Any, String>>,
    play: (String) -> Unit,
    onToggleTeam: (LiveTeam) -> Unit,
) {
    val m = item.match
    val showScore = m.phase != MatchPhase.Before && m.homeScore != null && m.awayScore != null
    val best = item.channels.firstOrNull()
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (m.isLive()) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant)
            .then(if (best != null) Modifier.clickable { play(best.channelId) } else Modifier)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (m.isLive()) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.error))
                Spacer(Modifier.width(6.dp))
            }
            Text(
                listOfNotNull(m.competitionName, m.statusText()).joinToString(" · "),
                style = MaterialTheme.typography.labelMedium,
                color = if (m.isLive()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (m.headline != null && m.home.name.isBlank()) {
            Text(m.headline, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        } else {
            TeamLine(m.home, if (showScore) m.homeScore else null, favouriteKeys, onToggleTeam)
            TeamLine(m.away, if (showScore) m.awayScore else null, favouriteKeys, onToggleTeam)
        }
        val where = when {
            item.channels.isNotEmpty() -> null
            m.phase == MatchPhase.Finished || m.phase == MatchPhase.Postponed -> m.result
            m.broadcasts.isNotEmpty() -> "On ${m.broadcasts.joinToString(", ")} · not found in your channels"
            else -> "Not found in your channels"
        }
        where?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        if (item.channels.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                item.channels.take(3).forEachIndexed { i, ch ->
                    val label = (if (i == 0) "▶ Watch on " else "") + ch.name + (if (ch.maybe) " (maybe)" else "")
                    if (i == 0) Button(onClick = { play(ch.channelId) }) { Text(label, maxLines = 1) }
                    else OutlinedButton(onClick = { play(ch.channelId) }) { Text(label, maxLines = 1) }
                }
            }
        }
    }
}

@Composable
private fun TeamLine(team: LiveTeam, score: Int?, favouriteKeys: Set<Pair<Any, String>>, onToggle: (LiveTeam) -> Unit) {
    val on = (team.sport to team.id) in favouriteKeys
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            team.name,
            Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        score?.let { Text(it.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        if (team.id.isNotBlank()) {
            IconButton(onClick = { onToggle(team) }, modifier = Modifier.size(36.dp)) {
                Icon(
                    if (on) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = if (on) "Stop following ${team.name}" else "Follow ${team.name}",
                    tint = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LeaguePicker(all: List<LiveCompetition>, chosen: Set<String>, onDone: (Set<String>) -> Unit) {
    var picked by remember(chosen) { mutableStateOf(chosen) }
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Your leagues", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text("Tap to add or remove.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(onClick = { onDone(picked) }) { Text("Done (${picked.size})") }
        }
        all.groupBy { it.sport }.forEach { (sport, leagues) ->
            Text(sport.label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                leagues.forEach { c ->
                    val on = c.key in picked
                    FilterChip(
                        selected = on,
                        onClick = { picked = if (on) picked - c.key else picked + c.key },
                        label = { Text(c.name) },
                    )
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

// endregion

// region Sources

@Composable
private fun SourcesTab(vm: LiveTvGuideViewModel) {
    val sources by vm.sources.collectAsState()
    var editing by remember { mutableStateOf<IptvPlaylist?>(null) }
    val blank = IptvPlaylist(id = "", type = IptvPlaylistType.M3u, name = "")

    if (sources.isEmpty() || editing != null) {
        val draft = editing ?: blank
        SourceForm(
            initial = draft,
            firstSource = sources.isEmpty(),
            onSave = { p ->
                if (p.id.isEmpty()) vm.addSource(p) else vm.updateSource(p)
                editing = null
            },
            onCancel = if (sources.isEmpty()) null else ({ editing = null }),
            onTest = vm::test,
        )
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Your TV sources", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Button(onClick = { editing = blank }) { Text("+ Add a source") }
            }
        }
        items(sources, key = { it.playlist.id }) { s ->
            SourceCard(
                status = s,
                onRefresh = { vm.refreshSource(s.playlist.id) },
                onEdit = { editing = s.playlist },
                onRemove = { vm.removeSource(s.playlist.id) },
            )
        }
        item {
            Text(
                "Sources stay on this phone. They are never synced or shared.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun IptvPlaylistType.label(): String = when (this) {
    IptvPlaylistType.M3u -> "M3U link"
    IptvPlaylistType.Xtream -> "Xtream login"
    IptvPlaylistType.Stalker -> "MAC portal"
    IptvPlaylistType.Addon -> "Add-on"
}

@Composable
private fun SourceCard(
    status: LiveTvRepository.SourceStatus,
    onRefresh: () -> Unit,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
) {
    var confirmRemove by remember(status.playlist.id) { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(status.playlist.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            listOfNotNull(
                status.playlist.type.label(),
                when {
                    status.loading -> "loading…"
                    status.channelCount != null -> "${status.channelCount} channels"
                    else -> null
                },
            ).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        status.error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = onRefresh) { Text("Refresh") }
            if (status.playlist.type != IptvPlaylistType.Addon) TextButton(onClick = onEdit) { Text("Edit") }
            TextButton(onClick = { if (confirmRemove) onRemove() else confirmRemove = true }) {
                Text(if (confirmRemove) "Tap again to remove" else "Remove", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

private fun hostOf(link: String): String? =
    runCatching { java.net.URI(link.trim()).host }.getOrNull()?.removePrefix("www.")?.takeIf { it.isNotBlank() }

@Composable
private fun SourceForm(
    initial: IptvPlaylist,
    firstSource: Boolean,
    onSave: (IptvPlaylist) -> Unit,
    onCancel: (() -> Unit)?,
    onTest: suspend (IptvPlaylist) -> Pair<Boolean, String>,
) {
    var type by remember(initial) { mutableStateOf(initial.type.takeIf { it != IptvPlaylistType.Addon } ?: IptvPlaylistType.M3u) }
    var name by remember(initial) { mutableStateOf(initial.name) }
    var url by remember(initial) { mutableStateOf(initial.url.orEmpty()) }
    var server by remember(initial) { mutableStateOf(initial.server.orEmpty()) }
    var username by remember(initial) { mutableStateOf(initial.username.orEmpty()) }
    var password by remember(initial) { mutableStateOf(initial.password.orEmpty()) }
    var epg by remember(initial) { mutableStateOf(initial.epgUrl.orEmpty()) }
    var testLine by remember(initial) { mutableStateOf<Pair<Boolean, String>?>(null) }
    var testing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun draft(): IptvPlaylist {
        val fallbackName = (if (type == IptvPlaylistType.M3u) hostOf(url) else hostOf(server)) ?: "My channels"
        return initial.copy(
            type = type,
            name = name.trim().ifBlank { fallbackName },
            url = url.trim().takeIf { type == IptvPlaylistType.M3u && it.isNotEmpty() },
            server = server.trim().takeIf { type != IptvPlaylistType.M3u && it.isNotEmpty() },
            username = username.trim().takeIf { type != IptvPlaylistType.M3u && it.isNotEmpty() },
            password = password.takeIf { type == IptvPlaylistType.Xtream && it.isNotEmpty() },
            epgUrl = epg.trim().ifBlank { null },
        )
    }
    val complete = when (type) {
        IptvPlaylistType.M3u -> url.isNotBlank()
        IptvPlaylistType.Xtream -> server.isNotBlank() && username.isNotBlank() && password.isNotBlank()
        else -> server.isNotBlank() && username.isNotBlank()
    }
    val clearTest = { testLine = null }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).padding(bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            when {
                firstSource -> "Set up Live TV"
                initial.id.isEmpty() -> "Add a source"
                else -> "Change ${initial.name}"
            },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            "Pick what your IPTV provider gave you, fill it in, then tap Check. It stays on this phone.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(IptvPlaylistType.M3u, IptvPlaylistType.Xtream, IptvPlaylistType.Stalker).forEach { t ->
                FilterChip(selected = t == type, onClick = { type = t; clearTest() }, label = { Text(t.label()) })
            }
        }
        when (type) {
            IptvPlaylistType.M3u ->
                Field("Playlist link", url, { url = it; clearTest() }, "http://provider.example/get.php?username=…", secret = true)
            IptvPlaylistType.Xtream -> {
                Field("Server address", server, { server = it; clearTest() }, "http://provider.example:8080")
                Field("Username", username, { username = it; clearTest() }, "", keyboard = KeyboardType.Text)
                Field("Password", password, { password = it; clearTest() }, "", secret = true, keyboard = KeyboardType.Password)
            }
            else -> {
                Field("Portal address", server, { server = it; clearTest() }, "http://portal.example/c/")
                Field("MAC address", username, { username = it; clearTest() }, "00:1A:79:…", keyboard = KeyboardType.Text)
            }
        }
        Field("Name (optional)", name, { name = it }, "Shown on the Sources tab", keyboard = KeyboardType.Text)
        Field("Guide link (optional)", epg, { epg = it }, "Leave empty to use the provider's own guide", secret = true)
        testLine?.let { (ok, text) ->
            Text(text, color = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                enabled = complete && !testing,
                onClick = {
                    testing = true
                    testLine = null
                    scope.launch {
                        testLine = onTest(draft())
                        testing = false
                    }
                },
            ) { Text(if (testing) "Checking…" else "Check") }
            Button(enabled = complete, onClick = { onSave(draft()) }) { Text("Save") }
            if (onCancel != null) TextButton(onClick = onCancel) { Text("Cancel") }
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    secret: Boolean = false,
    keyboard: KeyboardType = KeyboardType.Uri,
) {
    var reveal by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        placeholder = { if (placeholder.isNotEmpty()) Text(placeholder, maxLines = 1) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard, autoCorrectEnabled = false),
        visualTransformation = if (secret && !reveal) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = if (secret) ({ TextButton(onClick = { reveal = !reveal }) { Text(if (reveal) "Hide" else "Show") } }) else null,
    )
}

// endregion

@Composable
private fun CenterNote(title: String, body: String, loading: Boolean = false, action: Pair<String, () -> Unit>? = null) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (loading) LinearProgressIndicator(Modifier.width(160.dp).padding(bottom = 16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (body.isNotBlank()) {
            Text(body, Modifier.padding(top = 6.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        action?.let { (label, onClick) -> Button(onClick = onClick, modifier = Modifier.padding(top = 16.dp)) { Text(label) } }
    }
}
