package com.karan.gallery

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.karan.gallery.data.GalleryPhoto
import com.karan.gallery.data.MediaStoreRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KaranGalleryApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KaranGalleryApp() {
    val context = LocalContext.current
    var darkMode by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableStateOf("Photos") }
    var photos by remember { mutableStateOf(emptyList<GalleryPhoto>()) }
    var hasPermission by remember { mutableStateOf(false) }
    val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES
        else Manifest.permission.READ_EXTERNAL_STORAGE
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
        if (granted) photos = MediaStoreRepository(context).loadImages()
    }

    LaunchedEffect(Unit) {
        hasPermission = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) photos = MediaStoreRepository(context).loadImages()
    }

    val scheme = if (darkMode) darkColorScheme(
        primary = Color(0xFFB9A5FF), background = Color(0xFF101014), surface = Color(0xFF1B1B22)
    ) else lightColorScheme(primary = Color(0xFF6750A4))

    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Column { Text("Karan Gallery", fontWeight = FontWeight.Bold); Text("Your photos, your privacy", style = MaterialTheme.typography.labelSmall) } },
                    actions = { IconButton(onClick = { darkMode = !darkMode }) { Icon(if (darkMode) Icons.Default.LightMode else Icons.Default.DarkMode, "Toggle theme") } }
                )
            },
            bottomBar = {
                NavigationBar {
                    listOf("Photos", "Albums", "Vault", "Settings").forEach { tab ->
                        NavigationBarItem(selected = selectedTab == tab, onClick = { selectedTab = tab },
                            icon = { Icon(when(tab) { "Photos" -> Icons.Default.PhotoLibrary; "Albums" -> Icons.Default.Folder; "Vault" -> Icons.Default.Lock; else -> Icons.Default.Settings }, tab) },
                            label = { Text(tab) })
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 14.dp)) {
                when (selectedTab) {
                    "Photos" -> {
                        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("All Photos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("${photos.size} items", style = MaterialTheme.typography.labelMedium)
                        }
                        if (!hasPermission) EmptyState("Allow photo access", "Karan Gallery needs permission to show photos on your device.") {
                            launcher.launch(permission)
                        } else if (photos.isEmpty()) EmptyState("No photos found", "Photos on your device will appear here.") { photos = MediaStoreRepository(context).loadImages() }
                        else LazyVerticalGrid(columns = GridCells.Fixed(3), contentPadding = PaddingValues(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            items(photos, key = { it.id }) { photo ->
                                AsyncImage(model = photo.uri, contentDescription = photo.name,
                                    modifier = Modifier.aspectRatio(1f).background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp)))
                            }
                        }
                    }
                    "Albums" -> EmptyState("Albums", "Album grouping and sorting are coming in the next build.") {}
                    "Vault" -> EmptyState("Private Vault", "Encrypted vault foundation is included. The secure setup and move/restore workflow is the next milestone.") {}
                    else -> {
                        Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 18.dp))
                        ListItem(headlineContent = { Text("Appearance") }, supportingContent = { Text(if (darkMode) "Dark mode" else "Light mode") }, leadingContent = { Icon(Icons.Default.Palette, null) }, trailingContent = { Switch(checked = darkMode, onCheckedChange = { darkMode = it }) })
                        ListItem(headlineContent = { Text("Security") }, supportingContent = { Text("Fingerprint, pattern, PIN and password setup – next milestone") }, leadingContent = { Icon(Icons.Default.Security, null) })
                        ListItem(headlineContent = { Text("Storage") }, supportingContent = { Text("Local device storage · No cloud upload") }, leadingContent = { Icon(Icons.Default.PhoneAndroid, null) })
                        ListItem(headlineContent = { Text("Version") }, supportingContent = { Text("1.0.0 · Development build") }, leadingContent = { Icon(Icons.Default.Info, null) })
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, message: String, action: (() -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.PhotoLibrary, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(46.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (action != null) { Spacer(Modifier.height(14.dp)); Button(onClick = action) { Text("Continue") } }
    }
}
