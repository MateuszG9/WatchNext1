package com.example.playnext.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.playnext.data.local.GameEntity
import com.example.playnext.data.remote.RemoteGame
import com.example.playnext.ui.theme.LightGrayText
import com.example.playnext.ui.theme.StatusCompleted
import com.example.playnext.ui.theme.StatusPlanned
import com.example.playnext.ui.theme.StatusPlaying
import com.example.playnext.ui.viewmodel.GameViewModel

@Composable
fun GameStatusCard(
    game: GameEntity,
    accentColor: Color,
    subtitleText: String,
    onMoveForward: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val posterUrl = game.backgroundImage?.let { "https://image.tmdb.org/t/p/w500$it" }

            AsyncImage(
                model = posterUrl,
                contentDescription = null,
                modifier = Modifier.size(60.dp).clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    text = game.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = subtitleText,
                    color = LightGrayText,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (game.status < 2) {
                IconButton(onClick = onMoveForward) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = accentColor)
                }
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = LightGrayText)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BacklogScreen(viewModel: GameViewModel, onNavigateToSearch: () -> Unit) {
    val rawGames by viewModel.backlogGames.collectAsState()
    var selectedFilter by remember { mutableStateOf("Wszystkie") }
    val currentSortOrder = viewModel.sortOrder.value
    var isSortMenuExpanded by remember { mutableStateOf(false) } // Stan otwarcia menu sortowania

    // NOWE: Logika sortowania listy w locie przed wyświetleniem
    val allGames = when (currentSortOrder) {
        "Alfabetycznie" -> rawGames.sortedBy { it.title.lowercase() }
        "Od najnowszych" -> rawGames.sortedByDescending { it.releaseDate ?: "" }
        else -> rawGames // "Brak" - zachowuje kolejność z bazy danych
    }

    val plannedGames = allGames.filter { it.status == 0 }
    val playingGames = allGames.filter { it.status == 1 }
    val completedGames = allGames.filter { it.status == 2 }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "WatchNext",
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                // NOWE: Dodanie przycisku sortowania w TopBar po prawej stronie
                actions = {
                    Box {
                        IconButton(onClick = { isSortMenuExpanded = true }) {
                            Icon(Icons.Default.Menu, contentDescription = "Sortuj", tint = MaterialTheme.colorScheme.onBackground)
                        }
                        DropdownMenu(
                            expanded = isSortMenuExpanded,
                            onDismissRequest = { isSortMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Domyślnie (Brak)") },
                                onClick = { viewModel.changeSortOrder("Brak"); isSortMenuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Alfabetycznie") },
                                onClick = { viewModel.changeSortOrder("Alfabetycznie"); isSortMenuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Od najnowszych") },
                                onClick = { viewModel.changeSortOrder("Od najnowszych"); isSortMenuExpanded = false }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToSearch,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf("Wszystkie", "W trakcie", "Obejrzane", "Zaplanowane")
                items(filters) { filterName ->
                    val isSelected = selectedFilter == filterName

                    val chipColor = when (filterName) {
                        "W trakcie" -> StatusPlaying
                        "Obejrzane" -> StatusCompleted
                        "Zaplanowane" -> StatusPlanned
                        else -> MaterialTheme.colorScheme.onBackground
                    }

                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilter = filterName },
                        label = { Text(filterName) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = LightGrayText,
                            selectedContainerColor = chipColor.copy(alpha = 0.2f),
                            selectedLabelColor = chipColor
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color.DarkGray,
                            selectedBorderColor = chipColor
                        )
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                item { Spacer(modifier = Modifier.height(4.dp)) }

                if (playingGames.isNotEmpty() && (selectedFilter == "Wszystkie" || selectedFilter == "W trakcie")) {
                    item { Text("W trakcie oglądania:", color = StatusPlaying, style = MaterialTheme.typography.titleSmall) }
                    items(playingGames) { game ->
                        GameStatusCard(
                            game = game,
                            accentColor = StatusPlaying,
                            subtitleText = "Premiera: ${game.releaseDate ?: "Nieznana"}",
                            onMoveForward = { viewModel.updateGameStatus(game, 2) },
                            onDelete = { viewModel.removeGameFromBacklog(game) }
                        )
                    }
                }

                if (completedGames.isNotEmpty() && (selectedFilter == "Wszystkie" || selectedFilter == "Obejrzane")) {
                    if (selectedFilter == "Wszystkie") item { Spacer(modifier = Modifier.height(20.dp)) }
                    item { Text("Obejrzane:", color = StatusCompleted, style = MaterialTheme.typography.titleSmall) }
                    items(completedGames) { game ->
                        GameStatusCard(
                            game = game,
                            accentColor = StatusCompleted,
                            subtitleText = "Obejrzano: ${game.completedAt ?: "Brak danych"}",
                            onMoveForward = {},
                            onDelete = { viewModel.removeGameFromBacklog(game) }
                        )
                    }
                }

                if (plannedGames.isNotEmpty() && (selectedFilter == "Wszystkie" || selectedFilter == "Zaplanowane")) {
                    if (selectedFilter == "Wszystkie") item { Spacer(modifier = Modifier.height(20.dp)) }
                    item { Text("Zaplanowane do obejrzenia:", color = StatusPlanned, style = MaterialTheme.typography.titleSmall) }
                    items(plannedGames) { game ->
                        GameStatusCard(
                            game = game,
                            accentColor = StatusPlanned,
                            subtitleText = "Premiera: ${game.releaseDate ?: "Nieznana"}",
                            onMoveForward = { viewModel.updateGameStatus(game, 1) },
                            onDelete = { viewModel.removeGameFromBacklog(game) }
                        )
                    }
                }
            }
        }
    }
}

// ZMODYFIKOWANA: Karta wyszukiwania reaguje na to, czy element został już dodany
@Composable
fun SearchGameRow(
    game: RemoteGame,
    onAddClick: () -> Unit
) {
    // Dynamiczny dobór koloru obramowania – zielony dla dodanych, szary dla reszty
    val borderColor = if (game.isAlreadyAdded) StatusCompleted else Color.Gray.copy(alpha = 0.3f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val posterUrl = game.backgroundImage?.let { "https://image.tmdb.org/t/p/w500$it" }

            AsyncImage(
                model = posterUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = game.displayName,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Premiera: ${game.displayReleaseDate ?: "Nieznana"}",
                    color = LightGrayText,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Dynamiczny przycisk – zmienia tekst na "Dodano", wyłącza się i zmienia kolor na zielony
            Button(
                onClick = onAddClick,
                enabled = !game.isAlreadyAdded, // Blokada ponownego kliknięcia
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (game.isAlreadyAdded) StatusCompleted else MaterialTheme.colorScheme.primary,
                    disabledContainerColor = StatusCompleted // Utrzymuje zielony kolor, gdy przycisk jest nieaktywny
                )
            ) {
                Text(
                    text = if (game.isAlreadyAdded) "Dodano" else "Dodaj",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(viewModel: GameViewModel, onNavigateBack: () -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    val results = viewModel.searchResults.value

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "PlayNext",
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Wstecz",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Wpisz tytuł...") },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Gray
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { viewModel.searchGames(searchQuery) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Szukaj")
                }
            }

            LazyColumn {
                items(results) { game ->
                    SearchGameRow(
                        game = game,
                        onAddClick = {
                            viewModel.addGameToBacklog(game)
                        }
                    )
                }
            }
        }
    }
}