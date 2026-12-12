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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** A result returned by the global Wikipedia search. */
data class SearchMonument(
    val name: String,
    val location: String,
    val period: String,
    val category: String,
    val imageUrl: String,
    val description: String
)

private val SearchPaper = Color(0xFFF7F4EE)
private val SearchInk = Color(0xFF24231F)
private val SearchMuted = Color(0xFF77736B)
private val SearchAccent = Color(0xFFB85D3F)

@Composable
fun MonumentSearchScreen(
    onBack: () -> Unit,
    onMonumentClick: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var locationQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("All types") }
    var results by remember { mutableStateOf(emptyList<SearchMonument>()) }
    var isLoading by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    val types = listOf("All types", "Monument", "Temple", "Palace", "Fort", "Castle", "Archaeological site", "Historic landmark")

    LaunchedEffect(query, locationQuery, selectedType) {
        val searchText = listOf(
            query.trim(),
            locationQuery.trim(),
            selectedType.takeUnless { it == "All types" }.orEmpty()
        ).filter { it.isNotBlank() }.joinToString(" ")

        if (searchText.isBlank()) {
            results = emptyList()
            loadError = null
            isLoading = false
        } else {
            delay(350)
            isLoading = true
            loadError = null
            try {
                results = searchWikipediaMonuments(searchText)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                results = emptyList()
                loadError = error.message ?: "Could not reach Wikipedia. Check your connection and try again."
            } finally {
                isLoading = false
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = SearchPaper) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("←", modifier = Modifier.clickable(onClick = onBack).padding(end = 16.dp), color = SearchInk, fontSize = 26.sp)
                Column {
                    Text("Find a monument", color = SearchInk, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Search historic places worldwide", color = SearchMuted, fontSize = 12.sp)
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                placeholder = { Text("Try Eiffel Tower, Colosseum, or Petra") },
                leadingIcon = { Text("⌕", fontSize = 22.sp) }
            )

            OutlinedTextField(
                value = locationQuery,
                onValueChange = { locationQuery = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 10.dp),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                placeholder = { Text("Optional: country, city, or region") },
                leadingIcon = { Text("⌖", fontSize = 20.sp) }
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterDropdown(
                    label = selectedType,
                    options = types,
                    modifier = Modifier.fillMaxWidth(),
                    onSelected = { selectedType = it }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (isLoading) "Searching worldwide…" else "${results.size} places",
                    modifier = Modifier.weight(1f),
                    color = SearchMuted,
                    fontSize = 13.sp
                )
                if (query.isNotBlank() || locationQuery.isNotBlank() || selectedType != "All types") {
                    Text(
                        "Clear filters",
                        modifier = Modifier.clip(CircleShape).clickable {
                            query = ""
                            locationQuery = ""
                            selectedType = "All types"
                        }.padding(horizontal = 10.dp, vertical = 6.dp),
                        color = SearchAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            when {
                isLoading -> Column(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = SearchAccent)
                    Spacer(Modifier.height(12.dp))
                    Text("Searching Wikipedia worldwide…", color = SearchMuted, fontSize = 13.sp)
                }
                loadError != null -> Column(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Search unavailable", color = SearchInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(loadError.orEmpty(), color = SearchMuted, fontSize = 13.sp)
                }
                query.isBlank() && locationQuery.isBlank() && selectedType == "All types" -> Column(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Explore beyond borders", color = SearchInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Search monuments anywhere in the world by name, place, or type.", color = SearchMuted, fontSize = 13.sp)
                }
                results.isEmpty() -> Column(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No monuments found", color = SearchInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Try another name, location, or type.", color = SearchMuted, fontSize = 13.sp)
                }
                else -> LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(results, key = { it.name }) { monument ->
                        SearchResultCard(monument) { onMonumentClick(monument.name) }
                    }
                }
            }
        }
    }
}

private suspend fun searchWikipediaMonuments(searchText: String): List<SearchMonument> = withContext(Dispatchers.IO) {
    val encodedQuery = URLEncoder.encode(searchText, "UTF-8")
    val apiUrl = "https://en.wikipedia.org/w/api.php?action=query&format=json&formatversion=2" +
            "&generator=search&gsrnamespace=0&gsrlimit=30&gsrsearch=$encodedQuery" +
            "&prop=pageimages%7Cextracts&piprop=thumbnail&pithumbsize=640&pilicense=free" +
            "&exintro=1&explaintext=1&exsentences=3&redirects=1"
    val connection = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 10_000
        readTimeout = 10_000
        setRequestProperty("User-Agent", "HistoricalMonumentExplorer/1.0 (Android app)")
        setRequestProperty("Accept", "application/json")
    }

    try {
        if (connection.responseCode !in 200..299) error("Wikipedia returned HTTP ${connection.responseCode}")
        val response = connection.inputStream.bufferedReader().use { it.readText() }
        val pages = JSONObject(response).optJSONObject("query")?.optJSONArray("pages") ?: return@withContext emptyList()
        buildList {
            for (index in 0 until pages.length()) {
                val page = pages.getJSONObject(index)
                val imageUrl = page.optJSONObject("thumbnail")?.optString("source").orEmpty()
                if (imageUrl.isBlank()) continue
                val title = page.optString("title")
                if (title.isBlank()) continue
                add(
                    SearchMonument(
                        name = title,
                        location = "",
                        period = "",
                        category = "Historic place",
                        imageUrl = imageUrl,
                        description = page.optString("extract").ifBlank { "Open the article to learn more about this place." }
                    )
                )
            }
        }
    } finally {
        connection.disconnect()
    }
}

@Composable
private fun FilterDropdown(
    label: String,
    options: List<String>,
    modifier: Modifier = Modifier,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color.White)
                .clickable { expanded = true }.padding(horizontal = 12.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, modifier = Modifier.weight(1f), color = SearchInk, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("⌄", color = SearchMuted, fontSize = 18.sp)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SearchResultCard(monument: SearchMonument, onClick: () -> Unit) {
    val context = LocalContext.current
    val metadata = listOf(monument.location, monument.period)
        .filter { it.isNotBlank() }
        .joinToString(" · ")
        .ifBlank { "Worldwide Wikipedia result" }
    val imageRequest = remember(monument.imageUrl) {
        ImageRequest.Builder(context)
            .data(monument.imageUrl)
            .crossfade(true)
            .addHeader("User-Agent", "HistoricalMonumentExplorer/1.0 (Android app)")
            .addHeader("Referer", "https://en.wikipedia.org/")
            .build()
    }

    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White)
            .clickable(onClick = onClick).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = imageRequest,
            contentDescription = monument.name,
            modifier = Modifier.size(92.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFFE7D7C3)),
            contentScale = ContentScale.Crop
        )
        Column(Modifier.weight(1f).padding(start = 12.dp, end = 4.dp)) {
            Text(monument.name, color = SearchInk, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(metadata, color = SearchMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 3.dp))
            Text(monument.description, color = SearchMuted, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 5.dp))
            Text(monument.category, color = SearchAccent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 5.dp))
        }
        Text("›", color = SearchMuted, fontSize = 24.sp)
    }
}
