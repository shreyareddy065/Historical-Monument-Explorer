package s3664707.shreyareddy.historicmonumentexplorer.searchplaces

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import s3664707.shreyareddy.historicmonumentexplorer.wikipediaImageRequest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val VisitsPaper = Color(0xFFF7F4EE)
private val VisitsInk = Color(0xFF24231F)
private val VisitsMuted = Color(0xFF77736B)
private val VisitsAccent = Color(0xFFB85D3F)

@Composable
fun PlannedVisitsScreen(
    onBack: () -> Unit,
    onMonumentClick: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val database = remember(context) { MonumentDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableStateOf(0) }
    val visits by database.monumentDao().observePlannedVisits()
        .collectAsState(initial = emptyList())
    val displayedVisits = visits.filter { it.isVisited == (selectedTab == 1) }

    Surface(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
        color = VisitsPaper
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "←",
                    modifier = Modifier.clickable(onClick = onBack).padding(end = 16.dp),
                    color = VisitsInk,
                    fontSize = 26.sp
                )
                Column {
                    Text("Planned visits", color = VisitsInk, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("${visits.count { !it.isVisited }} upcoming · ${visits.count { it.isVisited }} visited", color = VisitsMuted, fontSize = 12.sp)
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Upcoming (${visits.count { !it.isVisited }})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Visited (${visits.count { it.isVisited }})") })
            }

            if (displayedVisits.isEmpty()) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(if (selectedTab == 0) "🗓" else "✓", fontSize = 44.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        if (selectedTab == 0) "No upcoming visits" else "No visited places yet",
                        color = VisitsInk,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (selectedTab == 0) "Plan a visit from a monument’s details page." else "Mark a trip as visited when you complete it.",
                        color = VisitsMuted,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(displayedVisits, key = { it.id }) { visit ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White)
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier.size(82.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(Color(0xFFE7D7C3))
                                    .clickable { onMonumentClick(visit.monumentName) }
                            ) {
                                if (visit.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = wikipediaImageRequest(visit.imageUrl),
                                        contentDescription = visit.monumentName,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f)
                                    .clickable { onMonumentClick(visit.monumentName) }
                                    .padding(start = 12.dp, end = 4.dp)
                            ) {
                                Text(
                                    visit.monumentName,
                                    color = VisitsInk,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (visit.location.isNotBlank()) {
                                    Text(visit.location, color = VisitsMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(
                                    "${formatPlannedDate(visit.startDateMillis)} – ${formatPlannedDate(visit.endDateMillis)}",
                                    color = VisitsAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                                if (visit.notes.isNotBlank()) {
                                    Text(
                                        visit.notes,
                                        color = VisitsMuted,
                                        fontSize = 12.sp,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            database.monumentDao().updatePlannedVisitStatus(
                                                visitId = visit.id,
                                                isVisited = !visit.isVisited
                                            )
                                        }
                                    },
                                    modifier = Modifier.padding(start = 0.dp, top = 2.dp)
                                ) {
                                    Text(
                                        if (visit.isVisited) "Move to upcoming" else "Mark as visited",
                                        color = VisitsAccent,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            IconButton(onClick = {
                                scope.launch { database.monumentDao().deletePlannedVisit(visit.id) }
                            }) {
                                Text("×", color = VisitsAccent, fontSize = 26.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatPlannedDate(dateMillis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(dateMillis))
}
