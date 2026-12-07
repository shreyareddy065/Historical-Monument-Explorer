package s3664707.shreyareddy.historicmonumentexplorer
//
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Home
//import androidx.compose.material.icons.filled.Search
//import androidx.compose.material.icons.filled.Explore
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import coil.compose.AsyncImage
//
//// COLORS
//
//val Brown = Color(0xFF795548)
//val Background = Color(0xFFF8F6F2)
//
//
//
//// SAMPLE DATA
//
//val featuredMonument =  Monument("Konark Sun Temple", "Konark, Odisha", "13th century", "Temple", "☀️", Color(0xFFE2C38A), "A monumental stone chariot dedicated to the Sun God.")
//
//
//// MAIN SCREEN
//
//@Composable
//fun MonumentHomeScreenOld(
//    onMonumentClick: (Monument) -> Unit = {},
//    onHomeClick: () -> Unit = {},
//    onExploreClick: () -> Unit = {}
//) {
//
//    var searchText by remember { mutableStateOf("") }
//
//    var selectedCategory by remember {
//        mutableStateOf("All")
//    }
//
//    val categories = listOf(
//        "All",
//        "Forts",
//        "Temples",
//        "Palaces"
//    )
//
//    val filteredList = sampleMonuments.filter {
//
//        val matchesCategory =
//            selectedCategory == "All" ||
//                    it.category == selectedCategory
//
//        val matchesSearch =
//            it.name.contains(searchText, ignoreCase = true) ||
//                    it.location.contains(searchText, ignoreCase = true)
//
//        matchesCategory && matchesSearch
//    }
//
//    Scaffold(
//
//        containerColor = Background,
//
//        bottomBar = {
//
//            NavigationBar(
//                containerColor = Color.White
//            ) {
//
//                NavigationBarItem(
//                    selected = true,
//                    onClick = onHomeClick,
//                    icon = {
//                        Icon(Icons.Default.Home, null)
//                    },
//                    label = {
//                        Text("Home")
//                    }
//                )
//
//                NavigationBarItem(
//                    selected = false,
//                    onClick = onExploreClick,
//                    icon = {
//                        Icon(Icons.Default.Explore, null)
//                    },
//                    label = {
//                        Text("Explore")
//                    }
//                )
//            }
//        }
//
//    ) { padding ->
//
//        LazyColumn(
//
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(padding)
//                .padding(16.dp),
//
//            verticalArrangement = Arrangement.spacedBy(16.dp)
//
//        ) {
//
//            // APP TITLE
//
//            item {
//
//                Column {
//
//                    Text(
//                        text = "Monument Explorer",
//                        fontSize = 25.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = Brown
//                    )
//
//                    Text(
//                        text = "Discover India's historical heritage",
//                        fontSize = 13.sp,
//                        color = Color.Gray
//                    )
//                }
//            }
//
//            // SEARCH BAR
//
//            item {
//
//                OutlinedTextField(
//
//                    value = searchText,
//
//                    onValueChange = {
//                        searchText = it
//                    },
//
//                    modifier = Modifier.fillMaxWidth(),
//
//                    placeholder = {
//                        Text("Search monuments...")
//                    },
//
//                    leadingIcon = {
//                        Icon(
//                            Icons.Default.Search,
//                            contentDescription = "Search"
//                        )
//                    },
//
//                    singleLine = true,
//
//                    shape = RoundedCornerShape(12.dp)
//
//                )
//            }
//
//            // CATEGORY FILTER
//
//            item {
//
//                Text(
//                    "Categories",
//                    fontSize = 18.sp,
//                    fontWeight = FontWeight.Bold
//                )
//
//                Spacer(Modifier.height(8.dp))
//
//                Row(
//                    horizontalArrangement = Arrangement.spacedBy(6.dp)
//                ) {
//
//                    categories.forEach { category ->
//
//                        FilterChip(
//
//                            selected = selectedCategory == category,
//
//                            onClick = {
//                                selectedCategory = category
//                            },
//
//                            label = {
//                                Text(category)
//                            }
//
//                        )
//                    }
//                }
//            }
//
//            // FEATURED MONUMENT
//
//            item {
//
//                Text(
//                    "Featured Monument",
//                    fontSize = 18.sp,
//                    fontWeight = FontWeight.Bold
//                )
//
//                Spacer(Modifier.height(8.dp))
//
//                Card(
//
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .clickable {
//                            onMonumentClick(featuredMonument)
//                        },
//
//                    shape = RoundedCornerShape(15.dp),
//
//                    colors = CardDefaults.cardColors(
//                        containerColor = Color.White
//                    )
//
//                ) {
//
//                    Column {
//
//                        AsyncImage(
//
//                            model = featuredMonument.imageUrl,
//
//                            contentDescription = featuredMonument.name,
//
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .height(180.dp),
//
//                            contentScale = ContentScale.Crop
//
//                        )
//
//                        Column(
//                            modifier = Modifier.padding(14.dp)
//                        ) {
//
//                            Text(
//                                featuredMonument.name,
//                                fontSize = 19.sp,
//                                fontWeight = FontWeight.Bold
//                            )
//
//                            Spacer(Modifier.height(5.dp))
//
//                            Text(
//                                featuredMonument.location,
//                                fontSize = 13.sp,
//                                color = Color.Gray
//                            )
//                        }
//                    }
//                }
//            }
//
//            // POPULAR MONUMENTS
//
//            item {
//
//                Text(
//                    "Popular Monuments",
//                    fontSize = 18.sp,
//                    fontWeight = FontWeight.Bold
//                )
//            }
//
//            if (filteredList.isEmpty()) {
//
//                item {
//
//                    Text(
//                        "No monuments found.",
//                        color = Color.Gray
//                    )
//                }
//
//            } else {
//
//                items(filteredList) { monument ->
//
//                    MonumentItem(
//                        monument = monument,
//                        onClick = {
//                            onMonumentClick(monument)
//                        }
//                    )
//                }
//            }
//
//            // RECENTLY VIEWED
//
//            item {
//
//                Text(
//                    "Recently Viewed",
//                    fontSize = 18.sp,
//                    fontWeight = FontWeight.Bold
//                )
//            }
//
//            item {
//
//                MonumentItem(
//                    monument = featuredMonument,
//                    onClick = {
//                        onMonumentClick(featuredMonument)
//                    }
//                )
//            }
//        }
//    }
//}
//
//// MONUMENT ITEM
//
//@Composable
//fun MonumentItem(
//    monument: Monument,
//    onClick: () -> Unit
//) {
//
//    Card(
//
//        modifier = Modifier
//            .fillMaxWidth()
//            .clickable {
//                onClick()
//            },
//
//        shape = RoundedCornerShape(12.dp),
//
//        colors = CardDefaults.cardColors(
//            containerColor = Color.White
//        )
//
//    ) {
//
//        Row(
//
//            modifier = Modifier.padding(10.dp),
//
//            verticalAlignment = Alignment.CenterVertically
//
//        ) {
//
//            AsyncImage(
//
//                model = monument.imageUrl,
//
//                contentDescription = monument.name,
//
//                modifier = Modifier
//                    .size(80.dp),
//
//                contentScale = ContentScale.Crop
//
//            )
//
//            Spacer(Modifier.width(12.dp))
//
//            Column {
//
//                Text(
//                    monument.name,
//                    fontSize = 15.sp,
//                    fontWeight = FontWeight.Bold
//                )
//
//                Spacer(Modifier.height(5.dp))
//
//                Text(
//                    monument.location,
//                    fontSize = 12.sp,
//                    color = Color.Gray
//                )
//
//                Spacer(Modifier.height(5.dp))
//
//                Text(
//                    monument.category,
//                    fontSize = 11.sp,
//                    color = Brown
//                )
//            }
//        }
//    }
//}
//
//// PREVIEW
//
//@Preview(
//    showBackground = true,
//    showSystemUi = true
//)
//@Composable
//fun MonumentHomePreview() {
//
//    MaterialTheme {
//
//        MonumentHomeScreen()
//
//    }
//}
