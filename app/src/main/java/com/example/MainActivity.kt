package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.utils.TimeUtils
import com.example.viewmodel.BookmarkedPrediction
import com.example.viewmodel.CosmicTimeState
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.PredictionState

// --- Presets for Timeline of Science-Fiction Predictions ---
data class TimelineEvent(
    val year: Int,
    val title: String,
    val description: String,
    val islamicYear: String,
    val icon: String
)

val PRESET_TIMELINE = listOf(
    TimelineEvent(2029, "Asteroid Apophis Flyby", "Apophis asteroid dharti ke behad kareeb se guzrega bina takraye. Astronomers iska live adhyayan karenge.", "1450 AH", "☄️"),
    TimelineEvent(2030, "Manned Mars Landing", "NASA & Space agencies ke zariye pehla insani kadam Mars ki mitti par padega. Space bases banna shuru honge.", "1451 AH", "🚀"),
    TimelineEvent(2035, "Quantum Grid Supremacy", "Quantum computing networks global scale par security aur extreme calculation systems me integrate ho jayenge.", "1457 AH", "🧠"),
    TimelineEvent(2045, "Technological Singularity", "Computers aur artificial intelligence insani dimaag se bhi lakho guna zyada smart ho jayenge, dunya badal jayegi.", "1467 AH", "🤖"),
    TimelineEvent(2050, "Smart Eco-Planet", "Dunya ki major power wireless solar energy aur nuclear fusion se chalegi, climate shift ko stabilize kiya jayega.", "1472 AH", "🌍"),
    TimelineEvent(2061, "Halley's Comet Return", "Halley ka mushhoor Comet hamari sadi me wapas gujrega, nangi aakhon se aasmaan me chamakta hua dikhega.", "1483 AH", "☄️"),
    TimelineEvent(2075, "Lunar Orbit City", "Chand par permanent colony aur hotels sthapit ho jayenge jahan thousands of space tourists travel kar sakenge.", "1498 AH", "🌙"),
    TimelineEvent(2100, "Deep Space Colonization", "Insaan space me asteroid mining, deep interstellar starships aur Mars ke shehron ko poora baseline bana chuka hoga.", "1524 AH", "🌌"),
    TimelineEvent(3000, "Dyson Swarm Project", "Solar energy ko directly haram karne ke liye suraj ke paas Dyson swarm test structures lagana shuru honge.", "2450 AH", "☀️")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    TimePortalApp(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePortalApp(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel()
) {
    val clockState by viewModel.clockState.collectAsState()
    val futureYear by viewModel.selectedFutureYear.collectAsState()
    val category by viewModel.selectedCategory.collectAsState()
    val customQuery by viewModel.customQuery.collectAsState()
    val predictionState by viewModel.predictionState.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()

    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    var showHistoryDrawer by remember { mutableStateOf(false) }

    // Base background with stellar gradient details
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                // Subtle stellar points or gradient
                val gradient = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF07080E),
                        Color(0xFF0F1226)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )
                drawRect(brush = gradient)
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // APP BANNER & TITLE
            AppTitleHeader(onHistoryToggle = { showHistoryDrawer = !showHistoryDrawer })

            // HIGH TECH RUNNING COSMIC CLOCK (Ticking every 80ms)
            CosmicClockConsole(clockState = clockState)

            // TEMPORAL CONTROLLER (Future Year Selection Slider)
            TemporalYearSelector(
                currentYear = clockState.gregorianYear,
                selectedYear = futureYear,
                onYearSelected = { viewModel.setFutureYear(it) }
            )

            // CATEGORY SELECTOR CHIPS
            PredictionCategoryPicker(
                selectedCategory = category,
                onCategorySelected = { viewModel.setCategory(it) }
            )

            // ORACLE CUSTOM INPUT
            OracleCustomQueryBox(
                query = customQuery,
                onQueryChange = { viewModel.setCustomQuery(it) },
                onClear = { viewModel.clearCustomQuery() }
            )

            // PORTAL TRIGGER BUTTON
            Button(
                onClick = { viewModel.fetchFuturePrediction() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("activate_portal_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "🚀 ACTIVATE TEMPORAL PORTAL",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    )
                }
            }

            // ORACLE SCREEN VAULT
            OracleOutputConsole(
                predictionState = predictionState,
                futureYear = futureYear,
                onSave = {
                    viewModel.bookmarkCurrentPrediction()
                    Toast.makeText(context, "Saved to temporal history archive!", Toast.LENGTH_SHORT).show()
                },
                onCopy = { text ->
                    clipboardManager.setText(AnnotatedString(text))
                    Toast.makeText(context, "Copied timeline projection!", Toast.LENGTH_SHORT).show()
                }
            )

            // CHRONICLES OF DESTINY SECTION
            ScienceChroniclesSection(
                onEventSelected = { event ->
                    viewModel.setFutureYear(event.year)
                    viewModel.clearCustomQuery()
                    viewModel.setCategory("Space")
                    // Auto scroll or prompt
                    Toast.makeText(context, "Selected ${event.year} - Click Portal to expand detail!", Toast.LENGTH_SHORT).show()
                }
            )

            Spacer(modifier = Modifier.height(60.dp))
        }

        // HISTORY PROPHECIES DRAWER OVERLAY
        if (showHistoryDrawer) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.82f))
                    .clickable { showHistoryDrawer = false },
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 32.dp, top = 24.dp)
                        .background(
                            MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp)
                        )
                        .clickable(enabled = false) {}
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🕰️ Persisted Visions",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            )
                            IconButton(onClick = { showHistoryDrawer = false }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close persistent history",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 10.dp))

                        if (bookmarks.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "🌌 No prediction records found.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                                    Text(text = "Try generating predictions and click save!", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f))
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(bookmarks) { bookmark ->
                                    PersistedGoalCard(
                                        bookmark = bookmark,
                                        onDelete = { viewModel.deleteBookmark(bookmark.id) },
                                        onCopy = {
                                            clipboardManager.setText(AnnotatedString(bookmark.response))
                                            Toast.makeText(context, "Copied from archive!", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- SUB-COMPONENTS ---

@Composable
fun AppTitleHeader(
    onHistoryToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "KAALCHAKRA",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            )
            Text(
                text = "Cosmic Clock & AI Future Oracle",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
            )
        }
        
        // Glowing Saved Vault Icon
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable { onHistoryToggle() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.FavoriteBorder,
                contentDescription = "Saved history drawer",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun CosmicClockConsole(clockState: CosmicTimeState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.3.dp,
                Brush.horizontalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
                    )
                ),
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Live clock ticking indicator badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        CircleShape
                    )
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                )
                Text(
                    text = "TEMPORAL FLOW: ACTIVE SECONDS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Time presentation with microseconds run
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${clockState.hours}:${clockState.minutes}:${clockState.seconds}",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground,
                        letterSpacing = (-1.5).sp,
                        fontSize = 52.sp
                    )
                )
                
                // Microsecond flicker rendering high-tech seconds feel
                Text(
                    text = ".${clockState.milliseconds}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                        fontSize = 20.sp
                    ),
                    modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Gregorian Date Info Line
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Gregorian calendar date",
                    tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = clockState.formattedGregorianDate,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Text(
                    text = "(Week ${clockState.weekOfYear})",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ISLAMIC HIJRI ALMANAC PANEL (GOLD BADGE EMBOSSED)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f),
                        RoundedCornerShape(12.dp)
                    ),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "🌙  Islamic Hijri Date: ",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    )
                    Text(
                        text = clockState.hijriFormatted,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun TemporalYearSelector(
    currentYear: Int,
    selectedYear: Int,
    onYearSelected: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "🎯 TARGET FUTURE ERA",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.secondary,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            // Huge Year Readout with corresponding estimated Hijri mapping
            val estimatedHijriFuture = TimeUtils.estimateHijriYearForGregorianYear(selectedYear)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Year $selectedYear",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 32.sp
                    )
                )
                Text(
                    text = "Islamic Hijri counterpart: Approx. $estimatedHijriFuture AH",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
                    )
                )
            }

            // Slider from present calendar year to 3000
            Slider(
                value = selectedYear.toFloat(),
                onValueChange = { onYearSelected(it.toInt()) },
                valueRange = currentYear.toFloat()..(3000f),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("temporal_year_slider")
            )

            // Major Century Jumps Array
            val jumpYears = listOf(2030, 2040, 2050, 2075, 2100, 3000)
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(jumpYears) { target ->
                    val isSelected = selectedYear == target
                    Box(
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .background(
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .border(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { onYearSelected(target) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "$target",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PredictionCategoryPicker(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    val categories = listOf(
        "Space" to "🪐 Space",
        "Tech" to "🧠 Tech",
        "Hijri" to "🌙 Astronomical / Hijri",
        "Civilization" to "🏛️ Civilization"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "📁 PROJECTION SECTOR",
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.secondary,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(categories) { item ->
                val (id, label) = item
                val active = selectedCategory == id
                FilterChip(
                    selected = active,
                    onClick = { onCategorySelected(id) },
                    label = { Text(text = label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                        selectedLabelColor = MaterialTheme.colorScheme.onTertiary,
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.3f),
                        labelColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.testTag("category_chip_$id")
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OracleCustomQueryBox(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "⚡ ASK THE ORACLE ANY MYSTERY (KaalChakra AI)",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            )

            TextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_query_input"),
                placeholder = {
                    Text(
                        text = "E.g., Delhi in 2050 kesa dikhega? Will AI dominate human jobs by 2040?",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                    )
                },
                singleLine = false,
                maxLines = 3,
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = onClear) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear input")
                        }
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.3f),
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(10.dp)
            )
        }
    }
}

@Composable
fun OracleOutputConsole(
    predictionState: PredictionState,
    futureYear: Int,
    onSave: () -> Unit,
    onCopy: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.5.dp,
                if (predictionState is PredictionState.Success) MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.3f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header console title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(
                                    when (predictionState) {
                                        is PredictionState.Idle -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                                        is PredictionState.Loading -> MaterialTheme.colorScheme.primary
                                        is PredictionState.Success -> MaterialTheme.colorScheme.secondary
                                        is PredictionState.Error -> MaterialTheme.colorScheme.error
                                    },
                                    CircleShape
                                )
                        )
                        Text(
                            text = "CHRONOLOGY TRANSMISSION",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    // Secondary visual quick copy icons if success
                    if (predictionState is PredictionState.Success) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = { onCopy(predictionState.predictionText) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share blueprint",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = onSave,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Favorite blueprint",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))

                // State content presentation
                when (predictionState) {
                    is PredictionState.Idle -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "🔮 Portal is awaiting activation.",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "Choose a year, choose a sector, or ask a specific query and ignite the temporal engine!",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                        }
                    }

                    is PredictionState.Loading -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(46.dp)
                            )
                            
                            // Pulse/Fluctuating state indicators
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "CONVERGING TIMELINES FOR $futureYear AH...",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Interpreting cosmic alignments, geopolitical shifts, and Hijri markers...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    is PredictionState.Success -> {
                        // The output predictions parsed beautifully with custom styling
                        MarkdownText(
                            text = predictionState.predictionText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("projection_rendered_body")
                        )
                    }

                    is PredictionState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp)
                                .background(
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "🚨 Portal Fluctuations Detected",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = predictionState.errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScienceChroniclesSection(
    onEventSelected: (TimelineEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "📜 SCIENTIFIC LANDMARKS OF DESTINY",
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.secondary,
                letterSpacing = 1.3.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        // Horizontal scrolling chronicle carousel
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(PRESET_TIMELINE) { event ->
                Card(
                    modifier = Modifier
                        .width(260.dp)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { onEventSelected(event) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = event.icon, fontSize = 20.sp)
                                Text(
                                    text = "Year ${event.year}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                            Text(
                                text = event.islamicYear,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            )
                        }

                        Text(
                            text = event.title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )

                        Text(
                            text = event.description,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                                lineHeight = 16.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PersistedGoalCard(
    bookmark: BookmarkedPrediction,
    onDelete: () -> Unit,
    onCopy: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Proj. ${bookmark.year} [${bookmark.category}]",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.ExtraBold
                    )
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onCopy, modifier = Modifier.size(32.dp)) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Copy text", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                    }
                }
            }

            Text(
                text = bookmark.query,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            )

            Text(
                text = bookmark.response.take(180) + "...",
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)),
                lineHeight = 15.sp
            )
        }
    }
}

// --- SECURE CUSTOM MARKDOWN MULTI-FORMAT COMPILER ---
@Composable
fun MarkdownText(text: String, modifier: Modifier = Modifier) {
    val lines = text.split("\n")
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                continue
            }

            when {
                // Header (H1 # / H2 ## / H3 ###)
                trimmed.startsWith("### ") -> {
                    Text(
                        text = trimmed.substring(4),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontSize = 15.sp,
                            letterSpacing = 0.5.sp
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                trimmed.startsWith("## ") -> {
                    Text(
                        text = trimmed.substring(3),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            fontSize = 17.sp,
                            letterSpacing = 0.5.sp
                        ),
                        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                    )
                }
                trimmed.startsWith("# ") -> {
                    Text(
                        text = trimmed.substring(2),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 20.sp,
                            letterSpacing = 0.8.sp
                        ),
                        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                    )
                }
                // Bullet List rendering
                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, top = 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "•",
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = parseBoldText(trimmed.substring(2)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f),
                            lineHeight = 20.sp
                        )
                    }
                }
                // Standard block / paragraphs
                else -> {
                    Text(
                        text = parseBoldText(trimmed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        lineHeight = 21.sp
                    )
                }
            }
        }
    }
}

@Composable
fun parseBoldText(text: String): AnnotatedString {
    return buildAnnotatedString {
        var start = 0
        while (start < text.length) {
            val boldStart = text.indexOf("**", start)
            if (boldStart == -1) {
                append(text.substring(start))
                break
            }
            append(text.substring(start, boldStart))

            val boldEnd = text.indexOf("**", boldStart + 2)
            if (boldEnd == -1) {
                append(text.substring(boldStart))
                break
            }

            pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary))
            append(text.substring(boldStart + 2, boldEnd))
            pop()

            start = boldEnd + 2
        }
    }
}
