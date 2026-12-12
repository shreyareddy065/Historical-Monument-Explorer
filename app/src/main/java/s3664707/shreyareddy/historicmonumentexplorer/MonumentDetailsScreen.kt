package s3664707.shreyareddy.historicmonumentexplorer


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.compose.material3.ExperimentalMaterial3Api
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.withContext
import org.json.JSONObject
import s3664707.shreyareddy.historicmonumentexplorer.searchplaces.FavoriteMonumentEntity
import s3664707.shreyareddy.historicmonumentexplorer.searchplaces.MonumentDatabase
import s3664707.shreyareddy.historicmonumentexplorer.searchplaces.PlannedVisitEntity
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private val DetailInk = Color(0xFF24231F)
private val DetailMuted = Color(0xFF77736B)
private val DetailPaper = Color(0xFFF7F4EE)
private val DetailAccent = Color(0xFFB85D3F)

private data class MonumentArticle(
    val title: String,
    val extract: String,
    val imageUrl: String?,
    val articleUrl: String
)

private enum class VisitDateField { START, END }

/**
 * Details page opened with a monument name from MonumentHomeScreen.
 * Callbacks let the NavHost connect favourites, trip planning, and directions later.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonumentDetailsScreen(
    monumentName: String,
    onBack: () -> Unit,
    monumentLocation: String = "",
    onFavoriteChanged: (Boolean) -> Unit = {},
    onDirections: (monumentName:String) -> Unit = {}
) {
    var article by remember(monumentName) { mutableStateOf<MonumentArticle?>(null) }
    var isLoading by remember(monumentName) { mutableStateOf(true) }
    var loadFailed by remember(monumentName) { mutableStateOf(false) }
    var isFavorite by remember(monumentName) { mutableStateOf(false) }
    var showPlanDialog by remember(monumentName) { mutableStateOf(false) }
    var startDateMillis by remember(monumentName) { mutableStateOf<Long?>(null) }
    var endDateMillis by remember(monumentName) { mutableStateOf<Long?>(null) }
    var visitNotes by remember(monumentName) { mutableStateOf("") }
    var datePickerTarget by remember { mutableStateOf<VisitDateField?>(null) }
    val datePickerState = rememberDatePickerState()
    val context = LocalContext.current
    val database = remember(context) { MonumentDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(monumentName) {
        isLoading = true
        loadFailed = false
        try {
            article = fetchMonumentArticle(monumentName)
            loadFailed = article == null
        } catch (_: Exception) {
            loadFailed = true
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(monumentName, article?.title) {
        isFavorite = database.monumentDao().isFavorite(article?.title ?: monumentName)
    }

    LaunchedEffect(datePickerTarget) {
        datePickerState.selectedDateMillis = when (datePickerTarget) {
            VisitDateField.START -> startDateMillis
            VisitDateField.END -> endDateMillis
            null -> null
        }
    }

    val uriHandler = LocalUriHandler.current
    Surface(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
        color = DetailPaper
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("←", modifier = Modifier.clickable(onClick = onBack).padding(end = 18.dp), color = DetailInk, fontSize = 26.sp)
                Text("Monument details", modifier = Modifier.weight(1f), color = DetailInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Surface(
                    shape = CircleShape,
                    color = if (isFavorite) Color(0xFFFFE9E7) else Color.White,
                    shadowElevation = 3.dp
                ) {
                    IconButton(onClick = {
                        val savedName = article?.title ?: monumentName
                        scope.launch {
                            if (isFavorite) {
                                database.monumentDao().deleteFavorite(savedName)
                                isFavorite = false
                            } else {
                                database.monumentDao().saveFavorite(
                                    FavoriteMonumentEntity(
                                        monumentName = savedName,
                                        location = monumentLocation,
                                        imageUrl = article?.imageUrl.orEmpty(),
                                        articleUrl = article?.articleUrl.orEmpty()
                                    )
                                )
                                isFavorite = true
                            }
                            onFavoriteChanged(isFavorite)
                        }
                    }) {
                        Text(
                            if (isFavorite) "♥" else "♡",
                            color = if (isFavorite) Color(0xFFC7464D) else DetailAccent,
                            fontSize = 24.sp
                        )
                    }
                }
            }

            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(270.dp)
                        .background(Brush.verticalGradient(listOf(Color(0xFFE4D5C1), Color(0xFFC9B49A))))
                ) {
                    article?.imageUrl?.let { image ->
                        AsyncImage(
                            model = wikipediaImageRequest(image),
                            contentDescription = article?.title ?: monumentName,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC201B17)))).padding(horizontal = 20.dp, vertical = 18.dp)) {
                        Column {
                            Text(article?.title ?: monumentName, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                            Text(monumentLocation.ifBlank { "Historical place" }, color = Color.White.copy(alpha = .9f), fontSize = 13.sp)
                        }
                    }
                }

                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    InfoChip(if (monumentLocation.isNotBlank()) "📍  $monumentLocation" else "HISTORIC PLACE")
                    InfoChip("HISTORY")
                }

                Column(Modifier.padding(horizontal = 20.dp)) {
                    Text("Historical background", color = DetailInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    when {
                        isLoading -> Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = DetailAccent)
                            Text("  Loading article…", color = DetailMuted, fontSize = 13.sp)
                        }
                        article?.extract?.isNotBlank() == true -> Text(article!!.extract, color = DetailMuted, fontSize = 14.sp, lineHeight = 22.sp)
                        loadFailed -> Text("The article could not be loaded. Check your connection and try again.", color = DetailMuted, fontSize = 14.sp, lineHeight = 22.sp)
                    }

                    Spacer(Modifier.height(22.dp))
                    Text("Cultural context", color = DetailInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(7.dp))
                    Text(
                        "Read the source article for additional context, historical details, and references about this place.",
                        color = DetailMuted,
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )
                    article?.articleUrl?.let { url ->
                        Text("Read the Wikipedia article ↗", color = DetailAccent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp).clickable { uriHandler.openUri(url) })
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }

            Row(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = {
                    onDirections.invoke(monumentName)
                }, modifier = Modifier.weight(1f)) { Text("Directions") }
                Button(
                    onClick = {
                        showPlanDialog = true
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Plan a visit") }
            }

            if (showPlanDialog) {
                val validDateRange = startDateMillis != null && endDateMillis != null && endDateMillis!! >= startDateMillis!!
                AlertDialog(
                    onDismissRequest = { showPlanDialog = false },
                    title = { Text("Plan your visit") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Choose the dates for ${article?.title ?: monumentName}.", color = DetailMuted, fontSize = 13.sp)
                            OutlinedButton(
                                onClick = { datePickerTarget = VisitDateField.START },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("From: ${formatVisitDate(startDateMillis)}")
                            }
                            OutlinedButton(
                                onClick = { datePickerTarget = VisitDateField.END },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("To: ${formatVisitDate(endDateMillis)}")
                            }
                            if (startDateMillis != null && endDateMillis != null && endDateMillis!! < startDateMillis!!) {
                                Text("The end date must be the same as or after the start date.", color = Color(0xFFB3261E), fontSize = 12.sp)
                            }
                            OutlinedTextField(
                                value = visitNotes,
                                onValueChange = { visitNotes = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Notes") },
                                placeholder = { Text("Add travel notes or reminders") },
                                minLines = 3,
                                maxLines = 5
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(
                            enabled = validDateRange,
                            onClick = {
                                val savedName = article?.title ?: monumentName
                                scope.launch {
                                    database.monumentDao().savePlannedVisit(
                                        PlannedVisitEntity(
                                            monumentName = savedName,
                                            location = monumentLocation,
                                            startDateMillis = startDateMillis!!,
                                            endDateMillis = endDateMillis!!,
                                            notes = visitNotes.trim(),
                                            imageUrl = article?.imageUrl.orEmpty()
                                        )
                                    )
                                    showPlanDialog = false
                                    startDateMillis = null
                                    endDateMillis = null
                                    visitNotes = ""
                                    Toast.makeText(context, "Visit saved", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) { Text("Save visit") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showPlanDialog = false }) { Text("Cancel") }
                    }
                )
            }

            datePickerTarget?.let { target ->
                DatePickerDialog(
                    onDismissRequest = { datePickerTarget = null },
                    confirmButton = {
                        TextButton(onClick = {
                            datePickerState.selectedDateMillis?.let { selectedDate ->
                                when (target) {
                                    VisitDateField.START -> startDateMillis = selectedDate
                                    VisitDateField.END -> endDateMillis = selectedDate
                                }
                            }
                            datePickerTarget = null
                        }) { Text("Select") }
                    },
                    dismissButton = {
                        TextButton(onClick = { datePickerTarget = null }) { Text("Cancel") }
                    }
                ) {
                    DatePicker(state = datePickerState, showModeToggle = false)
                }
            }
        }
    }
}

@Composable
private fun InfoChip(label: String) {
    Text(
        label,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White).padding(horizontal = 12.dp, vertical = 8.dp),
        color = DetailMuted,
        fontSize = 11.sp,
        maxLines = 1
    )
}

private fun formatVisitDate(dateMillis: Long?): String {
    if (dateMillis == null) return "Select date"
    val formatter = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(dateMillis))
}

private suspend fun fetchMonumentArticle(monumentName: String): MonumentArticle? = withContext(Dispatchers.IO) {
    val encodedTitle = URLEncoder.encode(monumentName.replace(' ', '_'), "UTF-8")
    val apiUrl = "https://en.wikipedia.org/w/api.php?action=query&format=json&formatversion=2&redirects=1" +
            "&prop=pageimages%7Cextracts&piprop=thumbnail&pithumbsize=1200&pilicense=free" +
            "&explaintext=1&exchars=5000&titles=$encodedTitle"
    val connection = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 10_000
        readTimeout = 10_000
        setRequestProperty("User-Agent", "HistoricalMonumentExplorer/1.0 (Android app)")
        setRequestProperty("Accept", "application/json")
    }

    try {
        if (connection.responseCode !in 200..299) error("Wikipedia API returned ${connection.responseCode}")
        val response = connection.inputStream.bufferedReader().use { it.readText() }
        val pages = JSONObject(response).getJSONObject("query").getJSONArray("pages")
        if (pages.length() == 0) return@withContext null
        val page = pages.getJSONObject(0)
        val title = page.optString("title", monumentName)
        val titleForUrl = URLEncoder.encode(title.replace(' ', '_'), "UTF-8")
        MonumentArticle(
            title = title,
            extract = page.optString("extract"),
            imageUrl = page.optJSONObject("thumbnail")?.optString("source")?.takeIf { it.isNotBlank() },
            articleUrl = "https://en.wikipedia.org/wiki/$titleForUrl"
        )
    } finally {
        connection.disconnect()
    }
}
