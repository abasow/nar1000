package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.AudioSpeechManager
import com.example.data.content.AlphabetLetterInfo
import com.example.data.content.CourseAvailability
import com.example.data.content.CourseCatalog
import com.example.data.content.CourseCatalogEntry
import com.example.data.content.PhoneticRuleItem
import com.example.data.content.StarterCoursePack
import com.example.data.content.StarterPhraseItem
import com.example.data.content.StarterWordItem
import com.example.i18n.LearningLanguage
import com.example.ui.components.BulbulSlimProgressBar
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SkyAzure

/**
 * Full-screen "Kurslar" & "Kurs əlavə et" hub matching IMG_2986-2991.
 * Opens cleanly from the top language flag pill in the Learn header.
 */
@Composable
fun CoursesHubDialog(
    activeLearningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    onSelectFullLanguage: (LearningLanguage) -> Unit,
    onDismiss: () -> Unit,
    uiLanguage: com.example.i18n.UiLanguage = com.example.i18n.UiLanguage.AZ
) {
    var showAddCourses by remember { mutableStateOf(false) }
    var activeStarterCourse by remember { mutableStateOf<CourseCatalogEntry?>(null) }
    var activeStructuredCourse by remember { mutableStateOf<CourseCatalogEntry?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)
    ) {
        val structured = activeStructuredCourse
        val starter = activeStarterCourse
        when {
            structured != null -> {
                val data = CourseCatalog.structuredCourseFor(structured.id)
                if (data != null) {
                    StructuredFullCourseScreen(
                        course = structured,
                        data = data,
                        audioManager = audioManager,
                        onBack = { activeStructuredCourse = null },
                        uiLanguage = uiLanguage
                    )
                } else {
                    activeStructuredCourse = null
                }
            }
            starter != null -> {
                val pack = CourseCatalog.starterPackFor(starter.id)
                if (pack != null) {
                    StarterCourseScreen(
                        course = starter,
                        pack = pack,
                        audioManager = audioManager,
                        onBack = { activeStarterCourse = null },
                        uiLanguage = uiLanguage
                    )
                } else {
                    activeStarterCourse = null
                }
            }
            showAddCourses -> {
                AddCourseCatalogScreen(
                    activeLearningLanguage = activeLearningLanguage,
                    onSelectCourse = { entry ->
                        when (entry.availability) {
                            CourseAvailability.FULL_COURSE -> {
                                entry.fullLanguage?.let {
                                    onSelectFullLanguage(it)
                                    onDismiss()
                                }
                            }
                            CourseAvailability.STRUCTURED_FULL -> {
                                activeStructuredCourse = entry
                            }
                            CourseAvailability.STARTER_READY -> {
                                activeStarterCourse = entry
                            }
                            CourseAvailability.COMING_SOON -> Unit
                        }
                    },
                    onBack = { showAddCourses = false },
                    uiLanguage = uiLanguage
                )
            }
            else -> {
                ActiveCoursesScreen(
                    activeLearningLanguage = activeLearningLanguage,
                    onOpenAddCourse = { showAddCourses = true },
                    onSelectFullLanguage = {
                        onSelectFullLanguage(it)
                        onDismiss()
                    },
                    onOpenStructuredCourse = { activeStructuredCourse = it },
                    onOpenStarterCourse = { activeStarterCourse = it },
                    onBack = onDismiss,
                    uiLanguage = uiLanguage
                )
            }
        }
    }
}

@Composable
private fun ActiveCoursesScreen(
    activeLearningLanguage: LearningLanguage,
    onOpenAddCourse: () -> Unit,
    onSelectFullLanguage: (LearningLanguage) -> Unit,
    onOpenStructuredCourse: (CourseCatalogEntry) -> Unit,
    onOpenStarterCourse: (CourseCatalogEntry) -> Unit,
    onBack: () -> Unit,
    uiLanguage: com.example.i18n.UiLanguage = com.example.i18n.UiLanguage.AZ
) {
    BackHandler { onBack() }
    val l = remember(uiLanguage) { com.example.i18n.UiLocalizer.labels(uiLanguage) }

    val activeFull = CourseCatalog.activeFullCourseFor(activeLearningLanguage)
    val structuredCourses = remember {
        CourseCatalog.allCourses.filter { it.availability == CourseAvailability.STRUCTURED_FULL }
    }
    val starterCourses = remember {
        CourseCatalog.allCourses.filter { it.availability == CourseAvailability.STARTER_READY }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Header matching IMG_2986
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("courses_back_button")) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = l.back,
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = l.courses,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(onClick = onOpenAddCourse, modifier = Modifier.testTag("courses_add_button")) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = l.addCourse,
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Active Course Card styled exactly like IMG_2986
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onSelectFullLanguage(activeLearningLanguage) }
                            .testTag("active_course_card"),
                        shape = RoundedCornerShape(22.dp),
                        color = activeFull.bottomColor,
                        contentColor = Color.White,
                        border = BorderStroke(3.dp, activeFull.bottomColor)
                    ) {
                        Column {
                            TwoToneCourseHeader(entry = activeFull, showBadge = false)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color(0xFF151F29))
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                CourseRowItem(title = "${l.alphabet} & ${l.rules}", progress = 0.25f)
                                CourseRowItem(title = "${l.words} - A1", progress = 0.12f)
                                CourseRowItem(title = "${l.sentences} - A1", progress = 0.08f)
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = l.active,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SkyAzure,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                // Other full courses quick switch
                item {
                    Text(
                        text = "${l.fullCourse} (A1–C2)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(
                    CourseCatalog.allCourses.filter {
                        it.availability == CourseAvailability.FULL_COURSE && it.id != activeFull.id
                    },
                    key = { it.id }
                ) { entry ->
                    CourseBannerCard(
                        entry = entry,
                        badgeText = l.fullCourse,
                        badgeColor = EmeraldPrimary,
                        onClick = { entry.fullLanguage?.let(onSelectFullLanguage) }
                    )
                }

                // Phase 1+ Structured Full A1–C2 Courses
                if (structuredCourses.isNotEmpty()) {
                    item {
                        Text(
                            text = l.fullA1C2,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(structuredCourses, key = { it.id }) { entry ->
                        CourseBannerCard(
                            entry = entry,
                            badgeText = l.fullA1C2,
                            badgeColor = EmeraldPrimary,
                            onClick = { onOpenStructuredCourse(entry) }
                        )
                    }
                }

                // Newly researched starter courses (next in queue)
                item {
                    Text(
                        text = "${l.starterReady} — ${l.alphabet}, ${l.rules}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(starterCourses, key = { it.id }) { entry ->
                    CourseBannerCard(
                        entry = entry,
                        badgeText = l.starterReady,
                        badgeColor = AmberGold,
                        onClick = { onOpenStarterCourse(entry) }
                    )
                }

                // CTA to browse all 35 courses
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenAddCourse)
                            .testTag("browse_all_courses_cta"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = SkyAzure.copy(alpha = 0.2f),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Add, null, tint = SkyAzure)
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Bütün dillərə bax",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "${CourseCatalog.allCourses.size} kurs və dil variantı",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }
        }
    }
}


@Composable
private fun CourseRowItem(title: String, progress: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF5F7FA)
            )
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFFF5F7FA).copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp)
            )
        }
        BulbulSlimProgressBar(
            progress = progress,
            color = AmberGold,
            trackColor = Color(0xFF334353),
            height = 7.dp
        )
    }
}

@Composable
private fun AddCourseCatalogScreen(
    activeLearningLanguage: LearningLanguage,
    onSelectCourse: (CourseCatalogEntry) -> Unit,
    onBack: () -> Unit,
    uiLanguage: com.example.i18n.UiLanguage = com.example.i18n.UiLanguage.AZ
) {
    BackHandler { onBack() }
    val l = remember(uiLanguage) { com.example.i18n.UiLocalizer.labels(uiLanguage) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("add_course_back_button")) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = l.back,
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = l.addCourse,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(CourseCatalog.allCourses, key = { it.id }) { entry ->
                    val isCurrent = entry.fullLanguage == activeLearningLanguage && entry.id == CourseCatalog.activeFullCourseFor(activeLearningLanguage).id
                    val (badgeText, badgeColor) = when {
                        isCurrent -> l.active to EmeraldPrimary
                        entry.availability == CourseAvailability.FULL_COURSE -> l.fullCourse to EmeraldPrimary
                        entry.availability == CourseAvailability.STRUCTURED_FULL -> l.fullA1C2 to EmeraldPrimary
                        entry.availability == CourseAvailability.STARTER_READY -> l.starterReady to AmberGold
                        else -> l.comingSoon to Color.White.copy(alpha = 0.85f)
                    }
                    CourseBannerCard(
                        entry = entry,
                        badgeText = badgeText,
                        badgeColor = badgeColor,
                        onClick = { onSelectCourse(entry) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CourseBannerCard(
    entry: CourseCatalogEntry,
    badgeText: String,
    badgeColor: Color,
    onClick: () -> Unit
) {
    val enabled = entry.availability != CourseAvailability.COMING_SOON
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(94.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag("course_card_${entry.id}"),
        shape = RoundedCornerShape(20.dp),
        color = entry.bottomColor,
        contentColor = Color.White
    ) {
        TwoToneCourseHeader(
            entry = entry,
            showBadge = true,
            badgeText = badgeText,
            badgeColor = badgeColor
        )
    }
}

@Composable
private fun TwoToneCourseHeader(
    entry: CourseCatalogEntry,
    showBadge: Boolean,
    badgeText: String = "",
    badgeColor: Color = Color.White
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(94.dp)
    ) {
        // Horizontal two-tone split matching IMG_2986-2991
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(entry.topColor)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(entry.bottomColor)
            )
        }

        // Right cultural emblem accent circle
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp)
                .size(72.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = entry.accentEmoji, fontSize = 38.sp)
        }

        // Left title + flag + optional status pill
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 18.dp, end = 104.dp)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = entry.titleAz,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White.copy(alpha = 0.24f)
                ) {
                    Text(
                        text = entry.flagEmoji,
                        fontSize = 20.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
                if (showBadge && badgeText.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = Color.Black.copy(alpha = 0.28f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (entry.availability != CourseAvailability.COMING_SOON) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = badgeColor,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StarterCourseScreen(
    course: CourseCatalogEntry,
    pack: StarterCoursePack,
    audioManager: AudioSpeechManager,
    onBack: () -> Unit,
    uiLanguage: com.example.i18n.UiLanguage = com.example.i18n.UiLanguage.AZ
) {
    BackHandler { onBack() }
    val l = remember(uiLanguage) { com.example.i18n.UiLocalizer.labels(uiLanguage) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(l.alphabet, l.rules, l.words.replaceFirstChar { it.uppercase() }, l.sentences, l.practice)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Colored header banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(course.topColor)
                    .padding(horizontal = 6.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("starter_course_back")) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = com.example.i18n.UiLocalizer.crosswordBack(uiLanguage),
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Text(
                        text = "${course.flagEmoji} ${course.titleAz}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = Color.Black.copy(alpha = 0.25f),
                        modifier = Modifier.padding(end = 10.dp)
                    ) {
                        Text(
                            text = com.example.i18n.UiLocalizer.starterBadge(uiLanguage),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 8.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = AmberGold,
                indicator = { positions ->
                    if (selectedTab < positions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                            color = AmberGold,
                            height = 3.dp
                        )
                    }
                }
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selectedTab == idx) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (selectedTab == idx) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> StarterAlphabetList(pack.letters, pack.bcp47, audioManager)
                1 -> StarterRulesList(pack.rules, pack.bcp47, audioManager)
                2 -> StarterWordsList(pack.words, pack.bcp47, audioManager)
                3 -> StarterPhrasesList(pack.phrases, pack.bcp47, audioManager)
                4 -> StarterQuizView(pack.words, pack.phrases, pack.bcp47, audioManager)
            }
        }
    }
}

@Composable
private fun StarterAlphabetList(
    letters: List<AlphabetLetterInfo>,
    bcp47: String,
    audioManager: AudioSpeechManager
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(letters, key = { it.letter }) { info ->
            val example = info.examples.firstOrNull()
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        audioManager.speakWithBcp47(example?.word ?: info.upper, bcp47, 0.92f)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (info.isVowel) Color(0xFF3E2D10) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${info.upper}${info.lower}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (info.isVowel) AmberGold else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(info.nameAz, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                            Text(info.ipa, style = MaterialTheme.typography.labelMedium, color = SkyAzure, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(info.tipAz, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (example != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${example.emoji} ${example.word} — ${example.translationAz} ${example.ipa}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    IconButton(onClick = { audioManager.speakWithBcp47(example?.word ?: info.upper, bcp47, 0.9f) }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Dinlə", tint = SkyAzure)
                    }
                }
            }
        }
    }
}

@Composable
private fun StarterRulesList(
    rules: List<PhoneticRuleItem>,
    bcp47: String,
    audioManager: AudioSpeechManager
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(rules, key = { it.id }) { rule ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "/${rule.ipa}/",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rule.titleAz, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                            Text("Qrup: ${rule.groupKey}", style = MaterialTheme.typography.labelSmall, color = AmberGold)
                        }
                    }
                    Text(
                        text = rule.explanationAz,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    rule.examples.forEach { ex ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { audioManager.speakWithBcp47(ex.word, bcp47, 0.92f) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ex.emoji, fontSize = 20.sp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ex.word, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${ex.translationAz}  ${ex.ipa}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Dinlə", tint = SkyAzure, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StarterWordsList(
    words: List<StarterWordItem>,
    bcp47: String,
    audioManager: AudioSpeechManager
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(words, key = { it.word }) { w ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { audioManager.speakWithBcp47(w.word, bcp47, 0.92f) }
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(w.emoji, fontSize = 28.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(w.word, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Text("${w.translationAz}  •  ${w.ipa}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Text(
                            text = w.categoryAz,
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(onClick = { audioManager.speakWithBcp47(w.word, bcp47, 0.92f) }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Dinlə", tint = SkyAzure)
                    }
                }
            }
        }
    }
}

@Composable
private fun StarterPhrasesList(
    phrases: List<StarterPhraseItem>,
    bcp47: String,
    audioManager: AudioSpeechManager
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(phrases, key = { it.phrase }) { p ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { audioManager.speakWithBcp47(p.phrase, bcp47, 0.9f) }
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(p.emoji, fontSize = 28.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.phrase, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Text(p.translationAz, style = MaterialTheme.typography.bodyMedium, color = SkyAzure, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Text("${p.ipa}  •  ${p.noteAz}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { audioManager.speakWithBcp47(p.phrase, bcp47, 0.9f) }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Dinlə", tint = SkyAzure)
                    }
                }
            }
        }
    }
}

private data class StarterQuizQuestion(
    val promptText: String,
    val emoji: String,
    val ipa: String,
    val correctAnswer: String,
    val options: List<String>,
    val spokenText: String
)

@Composable
private fun StarterQuizView(
    words: List<StarterWordItem>,
    phrases: List<StarterPhraseItem>,
    bcp47: String,
    audioManager: AudioSpeechManager
) {
    var roundSeed by remember { mutableIntStateOf(0) }
    val questions = remember(words, phrases, roundSeed) {
        val wordQs = words.mapNotNull { w ->
            val distractors = words
                .filter { it.translationAz != w.translationAz }
                .map { it.translationAz }
                .distinct()
                .shuffled()
                .take(3)
            if (distractors.size < 3) return@mapNotNull null
            StarterQuizQuestion(
                promptText = w.word,
                emoji = w.emoji,
                ipa = w.ipa,
                correctAnswer = w.translationAz,
                options = (distractors + w.translationAz).shuffled(),
                spokenText = w.word
            )
        }
        val phraseQs = phrases.mapNotNull { p ->
            val distractors = phrases
                .filter { it.translationAz != p.translationAz }
                .map { it.translationAz }
                .distinct()
                .shuffled()
                .take(3)
            if (distractors.size < 3) return@mapNotNull null
            StarterQuizQuestion(
                promptText = p.phrase,
                emoji = p.emoji,
                ipa = p.ipa,
                correctAnswer = p.translationAz,
                options = (distractors + p.translationAz).shuffled(),
                spokenText = p.phrase
            )
        }
        (wordQs.shuffled().take(6) + phraseQs.shuffled().take(4)).shuffled()
    }

    var currentIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var selectedOption by remember(roundSeed) { mutableStateOf<String?>(null) }
    var score by remember(roundSeed) { mutableIntStateOf(0) }
    var finished by remember(roundSeed) { mutableStateOf(false) }

    if (questions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                text = "Bu kurs üçün məşq sualları hazırlanır.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    if (finished) {
        val percent = ((score * 100f) / questions.size).toInt()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(if (percent >= 70) "🎉" else "💪", fontSize = 56.sp)
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (percent >= 70) "Əla nəticə!" else "Yaxşı cəhd!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "$score / ${questions.size} düzgün ($percent%)",
                style = MaterialTheme.typography.titleMedium,
                color = if (percent >= 70) EmeraldPrimary else AmberGold,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { roundSeed++ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("starter_quiz_restart"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SkyAzure, contentColor = Color.White)
            ) {
                Text("Yenidən Məşq Et", fontWeight = FontWeight.ExtraBold)
            }
        }
        return
    }

    val q = questions[currentIndex.coerceIn(0, questions.lastIndex)]
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sual ${currentIndex + 1} / ${questions.size}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Xal: $score",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = EmeraldPrimary
                )
            }
            Spacer(Modifier.height(6.dp))
            BulbulSlimProgressBar(
                progress = (currentIndex + 1).toFloat() / questions.size.toFloat(),
                color = AmberGold,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                height = 7.dp
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(q.emoji, fontSize = 40.sp)
                    Text(
                        text = q.promptText,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (q.ipa.isNotBlank()) {
                        Text(
                            text = q.ipa,
                            style = MaterialTheme.typography.labelMedium,
                            color = SkyAzure,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    OutlinedButton(
                        onClick = { audioManager.speakWithBcp47(q.spokenText, bcp47, 0.9f) },
                        modifier = Modifier.height(48.dp).testTag("starter_quiz_listen"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Dinlə", tint = SkyAzure)
                        Spacer(Modifier.width(8.dp))
                        Text("Dinlə", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(q.options, key = { "${currentIndex}_$it" }) { opt ->
            val answered = selectedOption != null
            val isCorrect = opt == q.correctAnswer
            val isSelected = opt == selectedOption
            val bgColor = when {
                !answered -> MaterialTheme.colorScheme.surface
                isCorrect -> EmeraldPrimary.copy(alpha = 0.22f)
                isSelected -> Color(0xFFE53935).copy(alpha = 0.22f)
                else -> MaterialTheme.colorScheme.surface
            }
            val borderColor = when {
                !answered -> MaterialTheme.colorScheme.outline
                isCorrect -> EmeraldPrimary
                isSelected -> Color(0xFFE53935)
                else -> MaterialTheme.colorScheme.outline
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bgColor,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(if (answered && (isCorrect || isSelected)) 2.dp else 1.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !answered) {
                        selectedOption = opt
                        if (opt == q.correctAnswer) score++
                        audioManager.speakWithBcp47(q.spokenText, bcp47, 0.92f)
                    }
                    .testTag("starter_quiz_option")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (answered && isCorrect) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldPrimary)
                    }
                }
            }
        }

        if (selectedOption != null) {
            item {
                Button(
                    onClick = {
                        if (currentIndex + 1 >= questions.size) {
                            finished = true
                        } else {
                            currentIndex++
                            selectedOption = null
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("starter_quiz_next"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SkyAzure, contentColor = Color.White)
                ) {
                    Text(
                        text = if (currentIndex + 1 >= questions.size) "Nəticəni gör" else "Növbəti sual",
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
