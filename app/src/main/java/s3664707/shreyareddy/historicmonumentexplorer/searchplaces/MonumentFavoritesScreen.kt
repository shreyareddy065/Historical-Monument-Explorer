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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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

private val FavoritesPaper = Color(0xFFF7F4EE)
private val FavoritesInk = Color(0xFF24231F)
private val FavoritesMuted = Color(0xFF77736B)
private val FavoritesAccent = Color(0xFFB85D3F)

@Composable
fun MonumentFavoritesScreen(
    onBack: () -> Unit,
    onMonumentClick: (String) -> Unit
) {
    val context = LocalContext.current
    val database = remember(context) { MonumentDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    val favorites by database.monumentDao().observeFavorites().collectAsState(initial = emptyList())

    Surface(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
        color = FavoritesPaper
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("←", modifier = Modifier.clickable(onClick = onBack).padding(end = 16.dp), color = FavoritesInk, fontSize = 26.sp)
                Column {
                    Text("Saved monuments", color = FavoritesInk, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("${favorites.size} saved", color = FavoritesMuted, fontSize = 12.sp)
                }
            }

            if (favorites.isEmpty()) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("♡", color = FavoritesAccent, fontSize = 46.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("No saved monuments yet", color = FavoritesInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Tap the heart on a monument to save it here.", color = FavoritesMuted, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(favorites, key = { it.monumentName }) { favorite ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White).padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(78.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFFE7D7C3))
                                    .clickable { onMonumentClick(favorite.monumentName) }
                            ) {
                                if (favorite.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = wikipediaImageRequest(favorite.imageUrl),
                                        contentDescription = favorite.monumentName,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f).clickable { onMonumentClick(favorite.monumentName) }
                                    .padding(horizontal = 12.dp)
                            ) {
                                Text(favorite.monumentName, color = FavoritesInk, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (favorite.location.isNotBlank()) {
                                    Text(favorite.location, color = FavoritesMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
                                }
                            }
                            IconButton(onClick = {
                                scope.launch { database.monumentDao().deleteFavorite(favorite.monumentName) }
                            }) {
                                Text("×", color = FavoritesAccent, fontSize = 25.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
