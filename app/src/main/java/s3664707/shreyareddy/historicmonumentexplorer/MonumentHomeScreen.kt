package s3664707.shreyareddy.historicmonumentexplorer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import android.util.Log
import androidx.compose.foundation.layout.PaddingValues
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import s3664707.shreyareddy.historicmonumentexplorer.searchplaces.SearchMonument
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private val Ink = Color(0xFF24231F)
private val MutedInk = Color(0xFF77736B)
private val Paper = Color(0xFFF7F4EE)
private val Terracotta = Color(0xFFB85D3F)
private val Forest = Color(0xFF456653)

private data class Monument(
    val name: String,
    val location: String,
    val period: String,
    val category: String,
    val imageUrl: String,
    val tint: Color,
    val description: String,
    val articleUrl: String? = null
)

private data class MonumentSeed(
    val name: String,
    val location: String,
    val period: String,
    val category: String,
    val tint: Color,
    val fallbackDescription: String
)

private val popularMonumentSeeds = listOf(
    MonumentSeed("Taj Mahal", "Agra, Uttar Pradesh", "17th century", "Mughal", Color(0xFFE7D7C3), "A marble mausoleum and enduring symbol of love."),
    MonumentSeed("Red Fort", "Delhi", "17th century", "Fort", Color(0xFFD7A18C), "A red sandstone citadel at the heart of Old Delhi."),
    MonumentSeed("Hawa Mahal", "Jaipur, Rajasthan", "18th century", "Palace", Color(0xFFE7B8A6), "Jaipur’s famous Palace of Winds."),
    MonumentSeed("Meenakshi Temple", "Madurai, Tamil Nadu", "17th century", "Temple", Color(0xFFD8C5A8), "A renowned temple complex known for its sculpted towers."),
    MonumentSeed("Mysore Palace", "Mysuru, Karnataka", "20th century", "Palace", Color(0xFFE7D7C3), "A royal residence famed for its Indo-Saracenic architecture."),
    MonumentSeed("Qutb Minar", "Delhi", "12th century", "Fort", Color(0xFFD8C5A8), "A soaring landmark from the Delhi Sultanate."),
    MonumentSeed("Ajanta Caves", "Maharashtra", "2nd century BCE", "Cave", Color(0xFFC9B5A1), "Rock-cut Buddhist caves known for ancient murals."),
    MonumentSeed("Konark Sun Temple", "Konark, Odisha", "13th century", "Temple", Color(0xFFE2C38A), "A monumental stone chariot dedicated to the Sun God."),
    MonumentSeed("Hampi", "Vijayanagara, Karnataka", "14th century", "Temple", Color(0xFFD9B994), "The celebrated ruins of the Vijayanagara Empire.")
)

private val sampleMonuments = listOf(
    Monument("Taj Mahal", "Agra, Uttar Pradesh", "17th century", "Mughal", "https://images.unsplash.com/photo-1564507592333-c60657eea523?w=1000&auto=format&fit=crop&q=85", Color(0xFFE7D7C3), "A marble mausoleum and enduring symbol of love."),
    Monument("Hampi", "Vijayanagara, Karnataka", "14th century", "Temple", "https://images.unsplash.com/photo-1606293926075-69a00dbfde81?w=1000&auto=format&fit=crop&q=85", Color(0xFFD9B994), "The celebrated ruins of the Vijayanagara Empire."),
    Monument("Qutub Minar", "Delhi", "12th century", "Fort", "https://images.unsplash.com/photo-1587474260584-136574528ed5?w=1000&auto=format&fit=crop&q=85", Color(0xFFD8C5A8), "A soaring landmark from the Delhi Sultanate."),
    Monument("Ajanta Caves", "Aurangabad, Maharashtra", "2nd century BCE", "Cave", "https://images.unsplash.com/photo-1606293926075-69a00dbfde81?w=1000&auto=format&fit=crop&q=85", Color(0xFFC9B5A1), "Rock-cut Buddhist caves known for ancient murals."),
    Monument("Red Fort", "Delhi", "17th century", "Fort", "https://images.unsplash.com/photo-1599661046827-dacff0c0f09a?w=1000&auto=format&fit=crop&q=85", Color(0xFFD7A18C), "A red sandstone citadel at the heart of Old Delhi."),
    Monument("Konark Sun Temple", "Konark, Odisha", "13th century", "Temple", "https://images.unsplash.com/photo-1606293926075-69a00dbfde81?w=1000&auto=format&fit=crop&q=85", Color(0xFFE2C38A), "A monumental stone chariot dedicated to the Sun God."),
    Monument("Hawa Mahal", "Jaipur, Rajasthan", "18th century", "Palace", "https://images.unsplash.com/photo-1603262110263-fb0112e7cc33?w=1000&auto=format&fit=crop&q=85", Color(0xFFE7B8A6), "Jaipur’s five-storey Palace of Winds, built with a honeycomb facade."),
    Monument("Meenakshi Temple", "Madurai, Tamil Nadu", "17th century", "Temple", "https://images.unsplash.com/photo-1606293926075-69a00dbfde81?w=1000&auto=format&fit=crop&q=85", Color(0xFFD8C5A8), "A renowned temple complex known for its colorful sculpted towers."),
    Monument("Mysore Palace", "Mysuru, Karnataka", "20th century", "Palace", "https://images.unsplash.com/photo-1600100397608-f0108e7f9a23?w=1000&auto=format&fit=crop&q=85", Color(0xFFE7D7C3), "A royal residence famed for its Indo-Saracenic architecture.")
)

@Composable
fun MonumentHomeScreen(
    onMonumentClick: (String) -> Unit = {},
    onSeeAllClick: (String) -> Unit = {},
    onExploreClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onSavedClick: () -> Unit = {},
    onNearbyClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onMonumentsLoaded: (List<SearchMonument>) -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var popularMonuments by remember { mutableStateOf(emptyList<Monument>()) }
    var isLoadingPopular by remember { mutableStateOf(true) }
    var popularLoadFailed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            popularMonuments = fetchPopularMonuments()
            popularLoadFailed = popularMonuments.isEmpty()
        } catch (error: Exception) {
            Log.e("MonumentAPI", "Failed to load popular monuments", error)
            popularLoadFailed = true
        } finally {
            isLoadingPopular = false
        }
    }

    val monuments = popularMonuments.ifEmpty { sampleMonuments }

    // Keep the NavHost's Search screen supplied with the latest monument list.
    LaunchedEffect(monuments) {
        onMonumentsLoaded(
            monuments.map { monument ->
                SearchMonument(
                    name = monument.name,
                    location = monument.location,
                    period = monument.period,
                    category = monument.category,
                    imageUrl = monument.imageUrl,
                    description = monument.description
                )
            }
        )
    }

    val categories = listOf("All", "Fort", "Temple", "Mughal", "Cave", "Palace")
    val filtered = monuments.filter { monument ->
        val matchesQuery =
            query.isBlank() ||
                    monument.name.contains(query, true) ||
                    monument.location.contains(query, true)
        val matchesCategory =
            selectedCategory == "All" || monument.category == selectedCategory

        matchesQuery && matchesCategory
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Paper) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 12.dp)
            ) {
                HomeHeader(onProfileClick)
                SearchField(query = query, onQueryChange = { query = it })
                CategoryRow(categories, selectedCategory) {
                    selectedCategory = it
                }

                if (query.isBlank() && selectedCategory == "All") {
                    SectionHeading("Featured this week", "Editor’s pick")
                    val featured = monuments.first()
                    FeaturedMonumentCard(featured) {
                        onMonumentClick(featured.name)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Forest)
                            .clickable(onClick = onNearbyClick)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📍", fontSize = 25.sp)
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        ) {
                            Text(
                                "Explore near you",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                "Find historic places around your location",
                                color = Color(0xFFDDE6DC),
                                fontSize = 12.sp
                            )
                        }
                        Text("→", color = Color.White, fontSize = 22.sp)
                    }

                    SectionHeading("Recently viewed", "See all") {
                        onSeeAllClick("recent")
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(monuments.take(3)) { monument ->
                            CompactMonumentCard(monument) {
                                onMonumentClick(monument.name)
                            }
                        }
                    }

                    SectionHeading("Popular places", "See all") {
                        onSeeAllClick("popular")
                    }

                    if (isLoadingPopular) {
                        Text(
                            "Loading popular monuments…",
                            color = MutedInk,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                        )
                    } else if (popularLoadFailed) {
                        Text(
                            "Couldn’t load places right now. Showing sample monuments.",
                            color = MutedInk,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                        )
                    }
                } else {
                    SectionHeading(
                        if (query.isBlank()) "$selectedCategory monuments" else "Search results",
                        "${filtered.size} places"
                    )
                }

                if (filtered.isEmpty()) {
                    Text(
                        "No monuments found. Try another name or category.",
                        color = MutedInk,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)
                    )
                } else {
                    filtered.forEach { monument ->
                        MonumentListCard(monument) {
                            onMonumentClick(monument.name)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
            }

            MonumentBottomNavigationBar(
                selectedTab = MonumentTab.EXPLORE,
                onExploreClick = onExploreClick,
                onSearchClick = onSearchClick,
                onSavedClick = onSavedClick,
                onNearbyClick = onNearbyClick,
                onProfileClick = onProfileClick
            )
        }
    }
}

private suspend fun fetchPopularMonuments(): List<Monument> = withContext(Dispatchers.IO) {
    val titles = popularMonumentSeeds.joinToString("|") { it.name.replace(' ', '_') }
    val encodedTitles = URLEncoder.encode(titles, "UTF-8")
    val apiUrl = "https://en.wikipedia.org/w/api.php?action=query&format=json&formatversion=2&redirects=1" +
            "&prop=pageimages%7Cextracts&piprop=thumbnail%7Coriginal&pithumbsize=800&pilicense=free" +
            "&exintro=1&explaintext=1&exsentences=2&titles=$encodedTitles"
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
        val pagesByTitle = buildMap {
            for (index in 0 until pages.length()) {
                val page = pages.getJSONObject(index)
                put(normalizeMonumentTitle(page.optString("title")), page)
            }
        }
        Log.d("MonumentAPI", "Returned page titles: ${pagesByTitle.keys}")

        popularMonumentSeeds.mapNotNull { seed ->
            val page = pagesByTitle[normalizeMonumentTitle(seed.name)]
            if (page == null) {
                Log.w("MonumentAPI", "No Wikipedia page matched '${seed.name}'")
                return@mapNotNull null
            }
            val imageUrl = page.optJSONObject("thumbnail")?.optString("source").orEmpty()
                .ifBlank { page.optJSONObject("original")?.optString("source").orEmpty() }
            Log.d("MonumentAPI", "${seed.name}: title=${page.optString("title")}, imageUrl=$imageUrl")
            if (imageUrl.isBlank()) return@mapNotNull null
            val pageTitle = page.optString("title", seed.name).replace(' ', '_')
            Monument(
                name = page.optString("title", seed.name),
                location = seed.location,
                period = seed.period,
                category = seed.category,
                imageUrl = imageUrl,
                tint = seed.tint,
                description = page.optString("extract").takeIf { it.isNotBlank() } ?: seed.fallbackDescription,
                articleUrl = "https://en.wikipedia.org/wiki/$pageTitle"
            )
        }
    } finally {
        connection.disconnect()
    }
}

private fun normalizeMonumentTitle(title: String): String =
    title.replace('_', ' ').trim().lowercase()

@Composable
private fun HomeHeader(onProfileClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("HISTORY, WITHIN REACH", color = Terracotta, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
            Text("Discover the past", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFFE9E2D6)).clickable(onClick = onProfileClick),
            contentAlignment = Alignment.Center
        ) { Text("👤", fontSize = 20.sp) }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).clip(RoundedCornerShape(14.dp)).background(Color.White).padding(horizontal = 15.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("⌕", fontSize = 23.sp, color = MutedInk)
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(color = Ink, fontSize = 14.sp),
            decorationBox = { inner ->
                Box {
                    if (query.isEmpty()) Text("Search monuments or places", color = MutedInk, fontSize = 14.sp)
                    inner()
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CategoryRow(categories: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        categories.forEach { category ->
            val active = category == selected
            Box(
                modifier = Modifier.clip(RoundedCornerShape(50)).background(if (active) Ink else Color.White).clickable { onSelect(category) }.padding(horizontal = 16.dp, vertical = 9.dp)
            ) { Text(category, color = if (active) Color.White else MutedInk, fontSize = 12.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal) }
        }
    }
}

@Composable
private fun SectionHeading(title: String, action: String, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(action, modifier = Modifier.clickable(onClick = onAction), color = Terracotta, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun FeaturedMonumentCard(monument: Monument, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = monument.tint),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(205.dp).background(Brush.verticalGradient(listOf(monument.tint, monument.tint.copy(alpha = .72f))))) {
            AsyncImage(
                model = wikipediaImageRequest(monument.imageUrl),
                contentDescription = monument.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onError = { state -> Log.e("MonumentImage", "Failed to load ${monument.imageUrl}", state.result.throwable) }
            )
            Text("FEATURED", modifier = Modifier.align(Alignment.TopStart).padding(14.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = .88f)).padding(horizontal = 10.dp, vertical = 6.dp), color = Terracotta, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC201B17)))).padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(monument.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text("${monument.location}  ·  ${monument.period}", color = Color.White.copy(alpha = .88f), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun CompactMonumentCard(monument: Monument, onClick: () -> Unit) {
    Column(Modifier.width(142.dp).clip(RoundedCornerShape(16.dp)).background(Color.White).clickable(onClick = onClick)) {
        Box(Modifier.fillMaxWidth().height(94.dp).background(monument.tint)) {
            AsyncImage(
                model = wikipediaImageRequest(monument.imageUrl),
                contentDescription = monument.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onError = { state -> Log.e("MonumentImage", "Failed to load ${monument.imageUrl}", state.result.throwable) }
            )
        }
        Column(Modifier.padding(11.dp)) {
            Text(monument.name, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(monument.location, color = MutedInk, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun MonumentListCard(monument: Monument, onClick: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp).clip(RoundedCornerShape(16.dp)).background(Color.White).clickable(onClick = onClick).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(70.dp).clip(RoundedCornerShape(12.dp)).background(monument.tint)) {
            AsyncImage(
                model = wikipediaImageRequest(monument.imageUrl),
                contentDescription = monument.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onError = { state -> Log.e("MonumentImage", "Failed to load ${monument.imageUrl}", state.result.throwable) }
            )
        }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(monument.name, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(monument.location, color = MutedInk, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(monument.description, color = MutedInk, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
            monument.articleUrl?.let { url ->
                Text("Wikipedia source ↗", color = Terracotta, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp).clickable { uriHandler.openUri(url) })
            }
        }
        Text("→", color = Terracotta, fontSize = 21.sp, modifier = Modifier.padding(horizontal = 5.dp))
    }
}

@Composable
internal fun wikipediaImageRequest(imageUrl: String): ImageRequest {
    val context = LocalContext.current
    return remember(imageUrl) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(true)
            .addHeader("User-Agent", "HistoricalMonumentExplorer/1.0 (Android app)")
            .addHeader("Referer", "https://en.wikipedia.org/")
            .build()
    }
}

@Composable
private fun BottomNavigationBar(onNearbyClick: () -> Unit, onProfileClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 24.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        BottomNavItem("⌂", "Explore", selected = true, onClick = {})
        BottomNavItem("⌕", "Search", selected = false, onClick = {})
        BottomNavItem("♡", "Saved", selected = false, onClick = {})
        BottomNavItem("⌖", "Nearby", selected = false, onClick = onNearbyClick)
        BottomNavItem("○", "Profile", selected = false, onClick = onProfileClick)
    }
}

@Composable
private fun BottomNavItem(icon: String, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(Modifier.clickable(onClick = onClick).padding(horizontal = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, color = if (selected) Terracotta else MutedInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text(label, color = if (selected) Terracotta else MutedInk, fontSize = 9.sp)
    }
}

