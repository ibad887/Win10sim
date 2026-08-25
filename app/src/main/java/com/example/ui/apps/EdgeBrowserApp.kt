package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.WindowsDesktopViewModel

data class BrowserTab(
    val id: String,
    val title: String,
    val url: String
)

@Composable
fun EdgeBrowserApp(
    viewModel: WindowsDesktopViewModel,
    modifier: Modifier = Modifier
) {
    var tabs by remember {
        mutableStateOf(
            listOf(
                BrowserTab("t1", "New Tab", "https://www.bing.com"),
                BrowserTab("t2", "AI Studio", "https://ai.studio")
            )
        )
    }
    var activeTabId by remember { mutableStateOf("t1") }
    var addressInput by remember { mutableStateOf("https://www.bing.com") }
    var currentWebPage by remember { mutableStateOf("bing") }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val activeTab = tabs.find { it.id == activeTabId } ?: tabs.first()

    fun navigateTo(url: String) {
        addressInput = url
        val clean = url.lowercase()
        when {
            clean.contains("ai.studio") || clean.contains("aistudio") -> {
                currentWebPage = "aistudio"
                tabs = tabs.map { if (it.id == activeTabId) it.copy(title = "Google AI Studio", url = url) else it }
            }
            clean.contains("wiki") -> {
                currentWebPage = "wikipedia"
                tabs = tabs.map { if (it.id == activeTabId) it.copy(title = "Wikipedia - The Free Encyclopedia", url = url) else it }
            }
            clean.contains("news") -> {
                currentWebPage = "news"
                tabs = tabs.map { if (it.id == activeTabId) it.copy(title = "MSN Tech News", url = url) else it }
            }
            clean.contains("search") || clean.contains("bing") || clean.contains("google") -> {
                currentWebPage = "search"
                tabs = tabs.map { if (it.id == activeTabId) it.copy(title = "Search: $searchQuery", url = url) else it }
            }
            else -> {
                currentWebPage = "search"
                searchQuery = url
                tabs = tabs.map { if (it.id == activeTabId) it.copy(title = url, url = "https://www.bing.com/search?q=$url") else it }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF2B2B36))
    ) {
        // Tab Bar
        Surface(
            color = Color(0xFF1E1E28),
            modifier = Modifier.fillMaxWidth().height(32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(tabs) { tab ->
                        val isActive = tab.id == activeTabId
                        Surface(
                            color = if (isActive) Color(0xFF2B2B36) else Color(0xFF181820),
                            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp),
                            modifier = Modifier
                                .width(130.dp)
                                .fillMaxHeight()
                                .clickable {
                                    activeTabId = tab.id
                                    addressInput = tab.url
                                    navigateTo(tab.url)
                                }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Public, contentDescription = null, tint = Color(0xFF0078D7), modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tab.title, color = Color.White, fontSize = 10.sp, maxLines = 1)
                                }
                                if (tabs.size > 1) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Close tab",
                                        tint = Color.Gray,
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clickable {
                                                tabs = tabs.filter { it.id != tab.id }
                                                if (activeTabId == tab.id) activeTabId = tabs.first().id
                                            }
                                    )
                                }
                            }
                        }
                    }
                }

                // New tab button
                IconButton(
                    onClick = {
                        val newTab = BrowserTab("t_${System.currentTimeMillis()}", "New Tab", "https://www.bing.com")
                        tabs = tabs + newTab
                        activeTabId = newTab.id
                        addressInput = newTab.url
                        currentWebPage = "bing"
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New Tab", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Omnibox Navigation Toolbar
        Surface(
            color = Color(0xFF262632),
            modifier = Modifier.fillMaxWidth().height(38.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navigateTo("https://www.bing.com") }, modifier = Modifier.size(26.dp)) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = {}, modifier = Modifier.size(26.dp)) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "Forward", tint = Color.Gray, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = { navigateTo(addressInput) }, modifier = Modifier.size(26.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = { navigateTo("https://www.bing.com") }, modifier = Modifier.size(26.dp)) {
                    Icon(Icons.Default.Home, contentDescription = "Home", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Omnibox URL / Search input
                Surface(
                    color = Color(0xFF181822),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF81C784), modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        BasicTextField(
                            value = addressInput,
                            onValueChange = { addressInput = it },
                            textStyle = TextStyle(color = Color.White, fontSize = 11.sp),
                            cursorBrush = SolidColor(Color.White),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(onGo = { navigateTo(addressInput) }),
                            modifier = Modifier.weight(1f).testTag("edge_omnibox")
                        )
                        IconButton(onClick = { navigateTo(addressInput) }, modifier = Modifier.size(20.dp)) {
                            Icon(Icons.Default.ArrowForward, contentDescription = "Go", tint = Color(0xFF0078D7), modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        // Favorites Bar
        Surface(
            color = Color(0xFF22222E),
            modifier = Modifier.fillMaxWidth().height(26.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BookmarkItem("Bing Search") { navigateTo("https://www.bing.com") }
                BookmarkItem("AI Studio") { navigateTo("https://ai.studio") }
                BookmarkItem("Wikipedia") { navigateTo("https://wikipedia.org") }
                BookmarkItem("Tech News") { navigateTo("https://msn.com/news") }
            }
        }

        // Web Page Content View
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.White)
        ) {
            when (currentWebPage) {
                "bing" -> {
                    // Bing / Edge Homepage
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF0B192C))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Microsoft Edge",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Search Input
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search the web or type a URL...", color = Color.Gray, fontSize = 11.sp) },
                            trailingIcon = {
                                IconButton(onClick = { navigateTo(searchQuery) }) {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF0078D7))
                                }
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF1E2A38),
                                unfocusedContainerColor = Color(0xFF1E2A38),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Quick Links Tiles
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            QuickLinkTile("AI Studio", Icons.Default.AutoAwesome) { navigateTo("https://ai.studio") }
                            QuickLinkTile("Wikipedia", Icons.Default.MenuBook) { navigateTo("https://wikipedia.org") }
                            QuickLinkTile("Tech News", Icons.Default.Feed) { navigateTo("https://msn.com/news") }
                            QuickLinkTile("Weather", Icons.Default.WbSunny) { navigateTo("https://weather.com") }
                        }
                    }
                }

                "aistudio" -> {
                    // AI Studio portal
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF13131A))
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Google AI Studio", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Build next-generation applications powered by Gemini models.",
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = Color(0xFF1E1E28),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Active Project: Windows 10 Simulator", color = Color(0xFF81C784), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Platform: Android Compose\nControl Mode: Separated Virtual Trackpad Pointer", color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                }

                "wikipedia" -> {
                    // Wikipedia reader
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White)
                            .padding(16.dp)
                    ) {
                        item {
                            Text("Windows 10", color = Color.Black, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Divider(color = Color.LightGray, modifier = Modifier.padding(vertical = 6.dp))
                            Text(
                                text = "From Wikipedia, the free encyclopedia\n\nWindows 10 is a major release of the Microsoft Windows operating system that was released on July 29, 2015. It was the successor to Windows 8.1, released nearly two years earlier.\n\nWindows 10 introduces the Universal Windows Platform (UWP), a refined Start menu, virtual desktop system known as Task View, the Microsoft Edge web browser, and seamless support for keyboard and mouse alongside touch controls.",
                                color = Color(0xFF333333),
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                else -> {
                    // Search Results
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text("Results for \"$searchQuery\"", color = Color(0xFF0078D7), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        item {
                            SearchResultCard(
                                title = "Windows 10 Overview and Features",
                                url = "https://microsoft.com/windows10",
                                desc = "Explore Windows 10 features, security tools, and productivity applications designed for modern computing."
                            )
                        }
                        item {
                            SearchResultCard(
                                title = "Virtual Mouse & Pointer Control Systems",
                                url = "https://tech-portal.org/pointer-controller",
                                desc = "How separated touch trackpad controllers provide pinpoint accuracy for desktop operating systems simulated on touch devices."
                            )
                        }
                        item {
                            SearchResultCard(
                                title = "Jetpack Compose Modern UI Architecture",
                                url = "https://developer.android.com/compose",
                                desc = "Declarative UI framework for building beautiful, responsive Android desktop and mobile interfaces."
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookmarkItem(title: String, onClick: () -> Unit) {
    Text(
        text = title,
        color = Color.LightGray,
        fontSize = 10.sp,
        modifier = Modifier.clickable { onClick() }
    )
}

@Composable
private fun QuickLinkTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Surface(
        color = Color(0xFF1E2A38),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .size(70.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, color = Color.White, fontSize = 9.5.sp, maxLines = 1)
        }
    }
}

@Composable
private fun SearchResultCard(title: String, url: String, desc: String) {
    Surface(
        color = Color(0xFFF8F9FA),
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(text = url, color = Color(0xFF2E7D32), fontSize = 9.sp)
            Text(text = title, color = Color(0xFF1A0DAB), fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = desc, color = Color(0xFF4D5156), fontSize = 10.sp, lineHeight = 13.sp)
        }
    }
}
