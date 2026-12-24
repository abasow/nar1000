package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.AudioSourceKind
import com.example.core.AudioSpeechManager
import com.example.core.NetworkAndStorageUtils
import com.example.core.StorageStats
import com.example.data.content.CurriculumCatalog
import com.example.data.local.AssessmentResultEntity
import com.example.data.local.DarkModePreference
import com.example.data.local.DownloadedModuleEntity
import com.example.data.local.EnglishAccent
import com.example.data.local.LanguageProgressEntity
import com.example.data.local.LocalAppPrefs
import com.example.data.local.SkillStatEntity
import com.example.data.local.VoiceGender
import com.example.data.remote.AdminModuleDoc
import com.example.data.remote.AdminVideoDoc
import com.example.data.remote.AdminVocabDoc
import com.example.data.remote.AuthManager
import com.example.data.remote.AuthResultState
import com.example.data.remote.CloudLeaderboardEntry
import com.example.data.remote.LeagueTier
import com.example.domain.ModuleDownloadStatus
import com.example.i18n.AppStrings
import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import com.example.ui.components.BulbulCard
import com.example.ui.components.BulbulMascot
import com.example.ui.components.BulbulTactileButton
import com.example.ui.components.MascotEmotion
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.AmberContainerLight
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDark
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.EmeraldContainerLight
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDark
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SkyAzureDark
import com.example.ui.theme.SkyContainerLight
import kotlinx.coroutines.launch

@Composable
fun AvatarCircle(
    avatarBase64: String?,
    displayName: String,
    modifier: Modifier = Modifier,
    sizeDp: Int = 46
) {
    val bitmap = remember(avatarBase64) {
        if (avatarBase64.isNullOrBlank()) null
        else try {
            val bytes = Base64.decode(avatarBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier.size(sizeDp.dp)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "B",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    trailing: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = tint.copy(alpha = 0.14f),
            modifier = Modifier.size(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        if (!trailing.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = tint.copy(alpha = 0.12f)
            ) {
                Text(
                    text = trailing,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = tint,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun IconBadgeBox(
    icon: ImageVector,
    tint: Color,
    sizeDp: Int = 44
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = tint.copy(alpha = 0.14f),
        modifier = Modifier.size(sizeDp.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size((sizeDp * 0.52f).dp))
        }
    }
}

@Composable
fun CompeteTabScreen(
    strings: AppStrings,
    prefs: LocalAppPrefs,
    currentUserId: String?,
    weeklySelected: Boolean,
    entries: List<CloudLeaderboardEntry>,
    onTogglePeriod: (Boolean) -> Unit,
    onClaimReward: (String, Int, Int) -> Unit,
    onUpgradeGoogle: () -> Unit
) {
    data class RewardSpec(
        val id: String,
        val title: String,
        val xpBonus: Int,
        val freezeBonus: Int,
        val current: Int,
        val target: Int,
        val icon: ImageVector,
        val tint: Color
    )
    val rewards = listOf(
        RewardSpec("reward_xp_100", "100+ XP Starter", 50, 0, prefs.totalXp, 100, Icons.Default.Star, AmberGoldDark),
        RewardSpec("reward_silver_500", "500+ XP Gümüş Liqa", 100, 1, prefs.weeklyXp, 500, Icons.Default.MilitaryTech, SkyAzure),
        RewardSpec("reward_gold_1500", "1500+ XP Qızıl Liqa", 200, 1, prefs.weeklyXp, 1500, Icons.Default.WorkspacePremium, FlameOrange),
        RewardSpec("reward_streak_3", "3+ Günlük Seriya", 75, 1, prefs.streak, 3, Icons.Default.LocalFireDepartment, BerryCoral)
    )
    val claimedSet = remember(prefs.rewardsClaimedCsv) {
        prefs.rewardsClaimedCsv.split(",").filter { it.isNotBlank() }.toSet()
    }
    val myLeague = LeagueTier.forXp(prefs.weeklyXp)
    val uiLanguage = remember(prefs.uiLanguage) { UiLanguage.fromCode(prefs.uiLanguage) }
    val (nextLeagueLabel, nextLeagueGoal) = when (myLeague.code) {
        "bronze" -> "Gümüş Liqa" to 500
        "silver" -> "Qızıl Liqa" to 1500
        "gold" -> "Almaz Liqa" to 3000
        else -> "Maksimum Liqa" to maxOf(prefs.weeklyXp, 3000)
    }
    val leagueProgress = (prefs.weeklyXp.toFloat() / nextLeagueGoal.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = if (weeklySelected) 0 else 1,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = weeklySelected,
                onClick = { onTogglePeriod(true) },
                icon = { Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text(strings.weeklyTab, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = !weeklySelected,
                onClick = { onTogglePeriod(false) },
                icon = { Icon(Icons.Default.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text(strings.monthlyTab, fontWeight = FontWeight.Bold) }
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // League Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.5.dp, AmberGold.copy(alpha = 0.65f)),
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        AmberContainerLight.copy(alpha = 0.9f),
                                        MaterialTheme.colorScheme.surface
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BulbulMascot(emotion = MascotEmotion.CELEBRATE, size = 72.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        color = AmberGold.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.MilitaryTech, null, tint = AmberGoldDark, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                com.example.i18n.UiLocalizer.leagueTitle(myLeague.code, uiLanguage),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = AmberGoldDark
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "${prefs.weeklyXp} XP",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        "${strings.monthlyTab}: ${prefs.monthlyXp} XP • 🔥 ${prefs.streak} gün",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Növbəti: $nextLeagueLabel",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = AmberGoldDark
                                    )
                                    Text(
                                        "${prefs.weeklyXp.coerceAtMost(nextLeagueGoal)} / $nextLeagueGoal XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { leagueProgress },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(99.dp)),
                                    color = AmberGold,
                                    trackColor = AmberGold.copy(alpha = 0.2f)
                                )
                            }
                        }
                    }
                }
            }

            // Stats Strip
            item {
                Row(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val miniStats = listOf(
                        Triple(Icons.Default.Star, "${prefs.totalXp}", "Ümumi XP") to AmberGoldDark,
                        Triple(Icons.Default.LocalFireDepartment, "${prefs.streak}", "Seriya") to FlameOrange,
                        Triple(Icons.Default.Shield, "${prefs.streakFreezes}", "Qoruma") to SkyAzure
                    )
                    miniStats.forEach { (triple, tint) ->
                        BulbulCard(
                            modifier = Modifier.weight(1f),
                            borderColor = tint.copy(alpha = 0.35f)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(triple.first, null, tint = tint, modifier = Modifier.size(22.dp))
                                Text(triple.second, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                Text(triple.third, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Leaderboard Section
            item {
                SectionHeaderRow(
                    icon = Icons.Default.EmojiEvents,
                    tint = SkyAzure,
                    title = if (weeklySelected) "${strings.weeklyTab} Liderlər" else "${strings.monthlyTab} Liderlər",
                    trailing = if (entries.isNotEmpty()) "${entries.size} nəfər" else null,
                    modifier = Modifier.widthIn(max = 640.dp)
                )
            }

            if (currentUserId.isNullOrBlank()) {
                item {
                    val l = remember(uiLanguage) { com.example.i18n.UiLocalizer.labels(uiLanguage) }
                    BulbulCard(
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        borderColor = SkyAzure.copy(alpha = 0.6f),
                        containerColor = SkyContainerLight.copy(alpha = 0.35f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadgeBox(Icons.Default.Language, SkyAzure, 46)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(l.globalLeagueOptional, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    l.guestLeagueDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        BulbulTactileButton(
                            text = "Google ilə Qoşul",
                            containerColor = SkyAzure,
                            lipColor = SkyAzureDark,
                            onClick = onUpgradeGoogle,
                            modifier = Modifier.fillMaxWidth().testTag("compete_guest_signin_btn"),
                            leadingIcon = { Icon(Icons.Default.EmojiEvents, null, tint = Color.White) }
                        )
                    }
                }
            } else if (entries.isEmpty()) {
                item {
                    BulbulCard(
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        borderColor = MaterialTheme.colorScheme.outlineVariant
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadgeBox(Icons.Default.EmojiEvents, AmberGold, 44)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Hələ reytinq siyahısı boşdur", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Dərs keçərək XP topla və ilk pilləyə qalx!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(entries, key = { _, e -> e.userId }) { idx, entry ->
                    val isMe = entry.userId == currentUserId
                    val rankTint = when (idx) {
                        0 -> AmberGold
                        1 -> Color(0xFF94A3B8)
                        2 -> Color(0xFFCD7F32)
                        else -> SkyAzure
                    }
                    BulbulCard(
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        borderColor = if (isMe) EmeraldPrimary else rankTint.copy(alpha = 0.28f),
                        containerColor = if (isMe) EmeraldContainerLight.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = if (idx < 3) rankTint.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = when (idx) {
                                            0 -> "🥇"
                                            1 -> "🥈"
                                            2 -> "🥉"
                                            else -> "${idx + 1}"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (idx < 3) rankTint else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            AvatarCircle(entry.avatarThumbBase64, entry.displayName, sizeDp = 42)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${entry.activeLanguage.uppercase()} • ${com.example.i18n.UiLocalizer.leagueTitle(LeagueTier.fromCode(entry.leagueTier).code, uiLanguage)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = EmeraldPrimary.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    "${if (weeklySelected) entry.weeklyXp else entry.monthlyXp} XP",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldDark,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Rewards Section
            item {
                Spacer(Modifier.height(4.dp))
                SectionHeaderRow(
                    icon = Icons.Default.WorkspacePremium,
                    tint = AmberGoldDark,
                    title = strings.rewardsTitle,
                    trailing = "${claimedSet.size}/${rewards.size}",
                    modifier = Modifier.widthIn(max = 640.dp)
                )
            }

            items(rewards, key = { it.id }) { reward ->
                val isClaimed = reward.id in claimedSet
                val eligible = reward.current >= reward.target
                val ratio = (reward.current.toFloat() / reward.target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                BulbulCard(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    borderColor = when {
                        isClaimed -> EmeraldPrimary.copy(alpha = 0.5f)
                        eligible -> reward.tint.copy(alpha = 0.7f)
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadgeBox(reward.icon, reward.tint, 44)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(reward.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "+${reward.xpBonus} XP" + if (reward.freezeBonus > 0) " + ${reward.freezeBonus} Seriya qoruması" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldDark,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (isClaimed) {
                                Surface(
                                    color = EmeraldContainerLight,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.CheckCircle, null, tint = EmeraldDark, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.claimedLabel, style = MaterialTheme.typography.labelMedium, color = EmeraldDark, fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else {
                                Button(
                                    onClick = { onClaimReward(reward.id, reward.xpBonus, reward.freezeBonus) },
                                    enabled = eligible,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = reward.tint,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(strings.claimReward, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(99.dp)),
                            color = if (isClaimed || eligible) EmeraldPrimary else reward.tint,
                            trackColor = reward.tint.copy(alpha = 0.14f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileTabScreen(
    strings: AppStrings,
    prefs: LocalAppPrefs,
    currentUserId: String?,
    isAdmin: Boolean,
    uiLanguage: UiLanguage,
    allProgress: List<LanguageProgressEntity>,
    skillStats: List<SkillStatEntity> = emptyList(),
    assessmentResults: List<AssessmentResultEntity> = emptyList(),
    trackedWordsCount: Int = 0,
    pendingSyncCount: Int,
    isDeletingAccount: Boolean,
    audioManager: AudioSpeechManager? = null,
    onUiLangChanged: (UiLanguage) -> Unit,
    onDarkModeChanged: (DarkModePreference) -> Unit,
    onUpdateVoiceSettings: (EnglishAccent?, VoiceGender?, Boolean?) -> Unit = { _, _, _ -> },
    onPracticeWeakTopics: ((CefrLevel, List<String>) -> Unit)? = null,
    onToggleReminder: (Boolean) -> Unit,
    onUpdateProfile: (String, Uri?) -> Unit,
    onOpenOfflineManager: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignOutOrReset: () -> Unit,
    onDeleteAccount: (Activity?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var editName by remember(prefs.displayName) { mutableStateOf(prefs.displayName) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var cacheSizeBytes by remember(audioManager) { mutableStateOf(audioManager?.edgeCacheSizeBytes() ?: 0L) }

    val audioStatus = audioManager?.audioStatus?.collectAsState()?.value

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateProfile(editName, uri)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onToggleReminder(true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (currentUserId.isNullOrBlank()) {
            item {
                BulbulCard(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    borderColor = AmberGold,
                    containerColor = AmberContainerLight.copy(alpha = 0.45f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadgeBox(Icons.Default.CloudOff, AmberGoldDark, 44)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.guestBannerTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = AmberGoldDark)
                            Text(strings.guestWarningNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    authError?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(it, color = BerryCoral, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(10.dp))
                    BulbulTactileButton(
                        text = strings.upgradeGoogleBtn,
                        onClick = {
                            val act = context as? Activity ?: return@BulbulTactileButton
                            scope.launch {
                                when (val r = AuthManager.signInWithGoogleInteractive(act)) {
                                    is AuthResultState.Error -> authError = r.message
                                    else -> Unit
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("profile_upgrade_google_btn"),
                        leadingIcon = { Icon(Icons.Default.CloudDone, null, tint = Color.White) }
                    )
                }
            }
        }

        // Profile Hero Card
        item {
            if (currentUserId.isNullOrBlank()) {
                BulbulCard(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarCircle(null, prefs.displayName, sizeDp = 64)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prefs.displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                            Text(strings.guestProfileLockedNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(color = SkyContainerLight, shape = RoundedCornerShape(999.dp)) {
                            Text("${prefs.totalXp} XP", color = SkyAzureDark, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                        }
                    }
                }
            } else {
                BulbulCard(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            AvatarCircle(prefs.avatarThumbBase64, prefs.displayName, sizeDp = 74)
                            IconButton(
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.testTag("profile_change_photo_btn")
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = SkyAzure,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.PhotoCamera, contentDescription = strings.changePhotoBtn, tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = editName,
                                onValueChange = { editName = it },
                                label = { Text(strings.profileTitle) },
                                leadingIcon = { Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp)) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoCamera, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.changePhotoBtn)
                        }
                        BulbulTactileButton(
                            text = strings.saveBtn,
                            onClick = { onUpdateProfile(editName, null) },
                            modifier = Modifier.weight(1f).testTag("profile_save_btn")
                        )
                    }
                }
            }
        }

        // Courses & Progress Section
        item {
            SectionHeaderRow(
                icon = Icons.Default.School,
                tint = EmeraldDark,
                title = "Kurs İrəliləyişi (CEFR)",
                trailing = "${allProgress.size} dil",
                modifier = Modifier.widthIn(max = 640.dp)
            )
        }

        item {
            BulbulCard(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    allProgress.forEachIndexed { idx, lp ->
                        val langEnum = LearningLanguage.fromCode(lp.language)
                        val completedIds = lp.completedLessonIdsCsv.split(",").filter { it.isNotBlank() }.toSet()
                        val langChapters = remember(langEnum) { CurriculumCatalog.getChaptersForLanguage(langEnum) }
                        val totalChapters = langChapters.size.coerceAtLeast(1)
                        val chaptersDone = langChapters.count { ch -> ch.chapterTestLesson?.id in completedIds }
                        val ratio = (chaptersDone.toFloat() / totalChapters.toFloat()).coerceIn(0f, 1f)
                        val isActive = lp.language == prefs.activeLearningLang
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconBadgeBox(
                                icon = Icons.AutoMirrored.Filled.MenuBook,
                                tint = if (isActive) EmeraldDark else SkyAzure,
                                sizeDp = 40
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        langEnum.displayName(uiLanguage),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(color = EmeraldContainerLight, shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            "${lp.currentLevel} • ${lp.xp} XP",
                                            color = EmeraldDark,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(
                                    "$chaptersDone / $totalChapters bölmə • ${completedIds.size} dərs",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(99.dp)),
                                    color = if (isActive) EmeraldPrimary else SkyAzure,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                        if (idx < allProgress.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        }
                    }
                }
            }
        }

        // Independent Per-Language 6-Skill Analytics & Assessment History Card
        item {
            val activeLang = LearningLanguage.fromCode(prefs.activeLearningLang)
            val activeProgress = allProgress.firstOrNull { it.language == activeLang.code }
                ?: LanguageProgressEntity(language = activeLang.code)
            val completedIds = activeProgress.completedLessonIdsCsv.split(",").filter { it.isNotBlank() }.toSet()
            val activeChapters = remember(activeLang) { CurriculumCatalog.getChaptersForLanguage(activeLang) }
            val totalActiveChapters = activeChapters.size.coerceAtLeast(1)
            val completedChapters = activeChapters.count { ch -> ch.chapterTestLesson?.id in completedIds }

            val l = remember(uiLanguage) { com.example.i18n.UiLocalizer.labels(uiLanguage) }
            val skillLabels = listOf(
                Triple("vocabulary", l.skillVocabulary, Icons.AutoMirrored.Filled.MenuBook),
                Triple("grammar", l.skillGrammar, Icons.Default.Spellcheck),
                Triple("listening", l.skillListening, Icons.Default.Headphones),
                Triple("reading", l.skillReading, Icons.Default.Translate),
                Triple("speaking", l.skillSpeaking, Icons.Default.RecordVoiceOver),
                Triple("writing", l.skillWriting, Icons.Default.Edit)
            )
            val statsByKey = skillStats.associateBy { it.skillKey }
            val recentWeakTopics = assessmentResults
                .flatMap { it.weakTopicsCsv.split(",") }
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .distinct()

            Column(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeaderRow(
                    icon = Icons.Default.Analytics,
                    tint = SkyAzure,
                    title = "${activeLang.displayName(uiLanguage)} • ${l.skillAnalytics}"
                )
                BulbulCard(
                    modifier = Modifier.fillMaxWidth().testTag("profile_skill_analytics_card"),
                    borderColor = SkyAzure.copy(alpha = 0.5f)
                ) {
                    Text(
                        "${l.completedSummary}: $completedChapters/$totalActiveChapters ${l.chapter.lowercase()} • ${completedIds.size} ${l.subLessonsShort} • $trackedWordsCount ${l.memoryWordsShort}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    skillLabels.forEach { (key, label, sIcon) ->
                        val stat = statsByKey[key]
                        val attempts = stat?.totalCount ?: 0
                        val pct = if (attempts == 0 || stat == null) 0 else (stat.correctCount * 100) / attempts
                        val barColor = when {
                            attempts == 0 -> MaterialTheme.colorScheme.outlineVariant
                            pct >= 75 -> EmeraldPrimary
                            pct >= 50 -> AmberGold
                            else -> BerryCoral
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Icon(sIcon, null, tint = if (attempts == 0) MaterialTheme.colorScheme.onSurfaceVariant else barColor, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(86.dp))
                            LinearProgressIndicator(
                                progress = { pct / 100f },
                                modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(99.dp)),
                                color = barColor
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (attempts == 0) "—" else "$pct%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(38.dp)
                            )
                        }
                    }

                    if (assessmentResults.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        Spacer(Modifier.height(8.dp))
                        Text("Son Yoxlama və İmtahan Nəticələri", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        assessmentResults.take(4).forEach { res ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${res.cefrLevel} • ${res.kind.replace('_', ' ')}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    "${res.scorePercent}% ${if (res.passed) "✓" else "•"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (res.passed) EmeraldDark else BerryCoral
                                )
                            }
                        }
                    }

                    if (recentWeakTopics.isNotEmpty() && onPracticeWeakTopics != null) {
                        Spacer(Modifier.height(10.dp))
                        BulbulTactileButton(
                            text = "Zəif Mövzuları Təkrarla (${recentWeakTopics.size})",
                            containerColor = FlameOrange,
                            lipColor = Color(0xFFC2410C),
                            onClick = {
                                onPracticeWeakTopics(CefrLevel.fromCode(activeProgress.currentLevel), recentWeakTopics)
                            },
                            modifier = Modifier.fillMaxWidth().testTag("profile_practice_weak_topics_btn")
                        )
                    }
                }
            }
        }

        // Natural Human Voice (Live Edge TTS) Settings Section
        item {
            val activeLang = LearningLanguage.fromCode(prefs.activeLearningLang)
            val resolvedVoice = audioManager?.voiceForLang(activeLang.code)
                ?: AudioSpeechManager.EDGE_VOICE_MAP[activeLang.code]
                ?: "en-US-JennyNeural"
            Column(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeaderRow(
                    icon = Icons.Default.GraphicEq,
                    tint = EmeraldDark,
                    title = "Səs Ayarları (Edge Neural TTS)",
                    trailing = if (prefs.preferNeuralVoice) "Aktiv" else "Cihaz TTS"
                )
                BulbulCard(
                    modifier = Modifier.fillMaxWidth().testTag("profile_voice_settings_card"),
                    borderColor = EmeraldPrimary.copy(alpha = 0.6f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        IconBadgeBox(Icons.Default.AutoAwesome, EmeraldDark, 42)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Təbii İnsan Səsi (Edge TTS)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                            Text(
                                "Aktiv səs: $resolvedVoice • Avtomatik MP3 keş + offline TTS dəstəyi",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.preferNeuralVoice,
                            onCheckedChange = { onUpdateVoiceSettings(null, null, it) },
                            modifier = Modifier.testTag("voice_neural_switch")
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Səs tipi", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prefs.voiceGender == VoiceGender.FEMALE,
                            onClick = { onUpdateVoiceSettings(null, VoiceGender.FEMALE, null) },
                            leadingIcon = { Icon(Icons.Default.RecordVoiceOver, null, Modifier.size(16.dp)) },
                            label = { Text("Qadın səsi") },
                            modifier = Modifier.testTag("voice_gender_female")
                        )
                        FilterChip(
                            selected = prefs.voiceGender == VoiceGender.MALE,
                            onClick = { onUpdateVoiceSettings(null, VoiceGender.MALE, null) },
                            leadingIcon = { Icon(Icons.Default.RecordVoiceOver, null, Modifier.size(16.dp)) },
                            label = { Text("Kişi səsi") },
                            modifier = Modifier.testTag("voice_gender_male")
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("İngilis dili aksenti", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prefs.englishAccent == EnglishAccent.US,
                            onClick = { onUpdateVoiceSettings(EnglishAccent.US, null, null) },
                            label = { Text("🇺🇸 US Accent (Amerika)") },
                            modifier = Modifier.testTag("voice_accent_us")
                        )
                        FilterChip(
                            selected = prefs.englishAccent == EnglishAccent.UK,
                            onClick = { onUpdateVoiceSettings(EnglishAccent.UK, null, null) },
                            label = { Text("🇬🇧 UK Accent (Britaniya)") },
                            modifier = Modifier.testTag("voice_accent_uk")
                        )
                    }
                    if (audioManager != null) {
                        Spacer(Modifier.height(10.dp))
                        val sampleText = when (activeLang) {
                            LearningLanguage.EN -> "Hello! Welcome to BÜLBÜL. Edge neural voice is working great."
                            LearningLanguage.DE -> "Hallo! Willkommen bei BÜLBÜL. Die natürliche Stimme funktioniert."
                            LearningLanguage.RU -> "Привет! Добро пожаловать в BÜLBÜL. Естественный голос работает."
                            LearningLanguage.TR -> "Merhaba! BÜLBÜL uygulamasına hoş geldiniz. Doğal ses çalışıyor."
                            LearningLanguage.ES -> "¡Hola! Bienvenido a BÜLBÜL. La voz natural funciona perfectamente."
                            LearningLanguage.IT -> "Ciao! Benvenuto su BÜLBÜL. La voce naturale funziona benissimo."
                            LearningLanguage.EL -> "Γεια σου! Καλώς ήρθες στο BÜLBÜL. Η φυσική φωνή λειτουργεί."
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            BulbulTactileButton(
                                text = if (audioStatus?.isSynthesizing == true) "Səsləndirilir..." else "Səsi Sına",
                                containerColor = EmeraldPrimary,
                                lipColor = EmeraldDark,
                                onClick = {
                                    audioManager.speak(sampleText, activeLang, 1.0f)
                                    cacheSizeBytes = audioManager.edgeCacheSizeBytes()
                                },
                                modifier = Modifier.weight(1f).testTag("voice_test_edge_tts_btn"),
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White) }
                            )
                            OutlinedButton(
                                onClick = {
                                    audioManager.clearEdgeCache()
                                    cacheSizeBytes = 0L
                                },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(NetworkAndStorageUtils.formatBytes(cacheSizeBytes))
                            }
                        }
                        val statusBadge = when (audioStatus?.activeSource) {
                            AudioSourceKind.EDGE_TTS_LIVE -> "Canlı Edge Neural TTS oxudulur..."
                            AudioSourceKind.EDGE_TTS_CACHE -> "Keşlənmiş Edge TTS MP3 oxudulur"
                            AudioSourceKind.LOCAL_ASSET -> "Tətbiq içi MP3 oxudulur"
                            AudioSourceKind.DEVICE_TTS -> "Offline Cihaz TTS istifadə olunur"
                            else -> null
                        }
                        if (statusBadge != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(statusBadge, style = MaterialTheme.typography.labelSmall, color = EmeraldDark, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // App Appearance & Preferences Section
        item {
            Column(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeaderRow(
                    icon = Icons.Default.Tune,
                    tint = RoyalPurpleDark,
                    title = "Tətbiq Ayarları"
                )
                BulbulCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, null, tint = SkyAzure, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.selectUiLang, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        UiLanguage.entries.forEach { u ->
                            FilterChip(
                                selected = u == uiLanguage,
                                onClick = { onUiLangChanged(u) },
                                label = { Text("${u.flagEmoji} ${u.nativeName}") }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DarkMode, null, tint = RoyalPurpleDark, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.darkModeLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DarkModePreference.entries.forEach { mode ->
                            FilterChip(
                                selected = prefs.darkModePref == mode,
                                onClick = { onDarkModeChanged(mode) },
                                label = { Text(mode.code.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        IconBadgeBox(Icons.Default.NotificationsActive, FlameOrange, 38)
                        Spacer(Modifier.width(10.dp))
                        Text(strings.remindersLabel, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Switch(
                            checked = prefs.reminderEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                                    if (!ok) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onToggleReminder(true)
                                    }
                                } else {
                                    onToggleReminder(enable)
                                }
                            }
                        )
                    }
                }
            }
        }

        // System & Account Actions
        item {
            Column(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeaderRow(
                    icon = Icons.Default.Storage,
                    tint = SkyAzure,
                    title = "Yaddaş və Hesab"
                )
                BulbulCard(
                    modifier = Modifier.fillMaxWidth().testTag("profile_open_offline_btn"),
                    borderColor = SkyAzure.copy(alpha = 0.45f),
                    onClick = onOpenOfflineManager
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadgeBox(Icons.Default.Storage, SkyAzure, 44)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.offlineManagerTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                            Text("Gözləyən sinxron: $pendingSyncCount • Paketləri idarə et", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = SkyAzure)
                    }
                }

                if (isAdmin) {
                    BulbulCard(
                        modifier = Modifier.fillMaxWidth().testTag("profile_open_admin_btn"),
                        borderColor = RoyalPurple.copy(alpha = 0.6f),
                        onClick = onOpenAdminPanel
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadgeBox(Icons.Default.AdminPanelSettings, RoyalPurpleDark, 44)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.adminPanelTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                                Text("Modul, lüğət və videoları redaktə et", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = RoyalPurpleDark)
                        }
                    }
                }

                if (!currentUserId.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = onSignOutOrReset,
                        enabled = !isDeletingAccount,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_signout_btn"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, BerryCoral)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, null, tint = BerryCoral)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.signOutBtn, color = BerryCoral, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { showDeleteAccountDialog = true },
                        enabled = !isDeletingAccount,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_delete_account_btn"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, BerryCoral.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = BerryCoral.copy(alpha = 0.08f)
                        )
                    ) {
                        if (isDeletingAccount) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = BerryCoral
                            )
                        } else {
                            Icon(Icons.Default.Delete, contentDescription = strings.deleteAccountBtn, tint = BerryCoral)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(strings.deleteAccountBtn, color = BerryCoral, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showDeleteAccountDialog && !currentUserId.isNullOrBlank()) {
        AlertDialog(
            onDismissRequest = {
                if (!isDeletingAccount) showDeleteAccountDialog = false
            },
            title = { Text(strings.deleteAccountTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.deleteAccountWarning) },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteAccountDialog = false },
                    enabled = !isDeletingAccount
                ) {
                    Text(strings.cancelBtn)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        onDeleteAccount(context as? Activity)
                    },
                    enabled = !isDeletingAccount,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BerryCoral,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_delete_account_btn")
                ) {
                    Text(strings.deleteAccountConfirm)
                }
            }
        )
    }
}

@Composable
fun OfflineManagerOverlay(
    strings: AppStrings,
    uiLanguage: UiLanguage,
    activeLearningLanguage: LearningLanguage,
    modules: List<DownloadedModuleEntity>,
    storageStats: StorageStats,
    isOnline: Boolean,
    pendingSyncCount: Int,
    onStartDownload: (String) -> Unit,
    onPauseDownload: (String) -> Unit,
    onCancelDownload: (String) -> Unit,
    onDeleteModule: (String) -> Unit,
    onSyncNow: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    var filterLang by remember(activeLearningLanguage) { mutableStateOf(activeLearningLanguage.code) }
    var filterLevel by remember { mutableStateOf("ALL") }

    val langModules = remember(modules, filterLang) { modules.filter { it.language == filterLang } }
    val downloadedCount = remember(langModules) {
        langModules.count { it.status == ModuleDownloadStatus.DOWNLOADED.code }
    }
    val downloadedChaptersCount = remember(langModules) {
        langModules.count { it.category == "chapter" && it.status == ModuleDownloadStatus.DOWNLOADED.code }
    }
    val downloadedLevelsLabel = remember(langModules) {
        langModules
            .filter { it.category != "chapter" && it.status == ModuleDownloadStatus.DOWNLOADED.code }
            .map { it.cefrLevel }
            .distinct()
            .sorted()
            .joinToString(", ")
    }
    val filteredModules = remember(langModules, filterLevel) {
        when (filterLevel) {
            "ALL" -> langModules
            "CHAPTERS" -> langModules.filter { it.category == "chapter" }
            else -> langModules.filter { it.cefrLevel.equals(filterLevel, ignoreCase = true) && it.category != "chapter" }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, null, tint = MaterialTheme.colorScheme.onBackground) }
                Text(strings.offlineManagerTitle, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
                Surface(
                    color = if (isOnline) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
                    contentColor = if (isOnline) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (isOnline) Icons.Default.CloudDone else Icons.Default.CloudOff, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isOnline) "Online" else "Offline", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            BulbulCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(strings.storageUsedLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(NetworkAndStorageUtils.formatBytes(storageStats.appUsedBytes), style = MaterialTheme.typography.titleMedium, color = SkyAzure)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(strings.deviceFreeLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(NetworkAndStorageUtils.formatBytes(storageStats.deviceFreeBytes), style = MaterialTheme.typography.titleMedium, color = EmeraldPrimary)
                    }
                }
                Spacer(Modifier.height(8.dp))
                val l = remember(uiLanguage) { com.example.i18n.UiLocalizer.labels(uiLanguage) }
                Text(
                    text = if (downloadedCount == 0) {
                        l.offlineNoneDownloaded
                    } else {
                        val parts = buildList {
                            if (downloadedLevelsLabel.isNotBlank()) add("${l.levels}: $downloadedLevelsLabel")
                            if (downloadedChaptersCount > 0) add("$downloadedChaptersCount ${l.chapter.lowercase()}")
                        }.joinToString(" • ")
                        "${l.offlineDownloadedSummary}: $downloadedCount ${l.offlinePacksWord} ($parts)"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (downloadedCount == 0) MaterialTheme.colorScheme.onSurfaceVariant else EmeraldPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                if (pendingSyncCount > 0) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${strings.syncPendingLabel}: $pendingSyncCount", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        AssistChip(onClick = onSyncNow, label = { Text(strings.syncNowBtn) }, enabled = isOnline)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LearningLanguage.entries, key = { it.code }) { l ->
                    FilterChip(
                        selected = filterLang == l.code,
                        onClick = { filterLang = l.code },
                        label = { Text(l.displayName(uiLanguage)) }
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val l = com.example.i18n.UiLocalizer.labels(uiLanguage)
                val levelChips = listOf("ALL" to l.all, "A1" to "A1", "A2" to "A2", "B1" to "B1", "B2" to "B2", "C1" to "C1", "C2" to "C2", "CHAPTERS" to l.chapters)
                items(levelChips) { (key, label) ->
                    FilterChip(
                        selected = filterLevel == key,
                        onClick = { filterLevel = key },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredModules, key = { it.moduleId }) { m ->
                    val status = ModuleDownloadStatus.entries.firstOrNull { it.code == m.status }
                        ?: ModuleDownloadStatus.NOT_DOWNLOADED
                    val needsUpdate = status == ModuleDownloadStatus.DOWNLOADED && m.remoteVersion > m.localVersion
                    BulbulCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                val typeTag = if (m.category == "chapter") com.example.i18n.UiLocalizer.labels(uiLanguage).chapter else m.cefrLevel
                                Text("$typeTag • ${m.title}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${m.wordCount} items • ${NetworkAndStorageUtils.formatBytes(m.compressedBytes)} (Disk: ${NetworkAndStorageUtils.formatBytes(m.installedBytes)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (status == ModuleDownloadStatus.DOWNLOADED && !needsUpdate) {
                                Icon(Icons.Default.CheckCircle, null, tint = EmeraldPrimary)
                            }
                        }

                        if (status == ModuleDownloadStatus.DOWNLOADING || status == ModuleDownloadStatus.PAUSED) {
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { m.progressPercent / 100f },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = SkyAzure
                            )
                            Text("${m.progressPercent}% (${m.processedWords}/${m.wordCount})", style = MaterialTheme.typography.labelSmall)
                        }

                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            when {
                                status == ModuleDownloadStatus.NOT_DOWNLOADED || needsUpdate -> {
                                    AssistChip(
                                        onClick = { onStartDownload(m.moduleId) },
                                        label = { Text(if (needsUpdate) "Update v${m.remoteVersion}" else strings.downloadBtn) },
                                        leadingIcon = { Icon(if (needsUpdate) Icons.Default.Refresh else Icons.Default.Download, null, Modifier.size(16.dp)) },
                                        modifier = Modifier.testTag("offline_download_${m.moduleId}")
                                    )
                                }
                                status == ModuleDownloadStatus.DOWNLOADING -> {
                                    AssistChip(
                                        onClick = { onPauseDownload(m.moduleId) },
                                        label = { Text(strings.pauseBtn) },
                                        leadingIcon = { Icon(Icons.Default.Pause, null, Modifier.size(16.dp)) }
                                    )
                                    AssistChip(
                                        onClick = { onCancelDownload(m.moduleId) },
                                        label = { Text(strings.cancelBtn) },
                                        leadingIcon = { Icon(Icons.Default.Close, null, Modifier.size(16.dp)) }
                                    )
                                }
                                status == ModuleDownloadStatus.PAUSED -> {
                                    AssistChip(
                                        onClick = { onStartDownload(m.moduleId) },
                                        label = { Text(strings.resumeBtn) },
                                        leadingIcon = { Icon(Icons.Default.PlayArrow, null, Modifier.size(16.dp)) }
                                    )
                                    AssistChip(
                                        onClick = { onCancelDownload(m.moduleId) },
                                        label = { Text(strings.cancelBtn) }
                                    )
                                }
                                status == ModuleDownloadStatus.DOWNLOADED -> {
                                    AssistChip(
                                        onClick = { onDeleteModule(m.moduleId) },
                                        label = { Text(strings.deleteBtn) },
                                        leadingIcon = { Icon(Icons.Default.Delete, null, Modifier.size(16.dp)) },
                                        modifier = Modifier.testTag("offline_delete_${m.moduleId}")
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

@Composable
fun AdminPanelOverlay(
    strings: AppStrings,
    adminModules: List<AdminModuleDoc>,
    adminVocab: List<AdminVocabDoc>,
    adminVideos: List<AdminVideoDoc>,
    onSaveModule: (AdminModuleDoc) -> Unit,
    onDeleteModule: (String) -> Unit,
    onSaveVocab: (AdminVocabDoc) -> Unit,
    onDeleteVocab: (String) -> Unit,
    onSaveVideo: (AdminVideoDoc) -> Unit,
    onDeleteVideo: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    var tab by remember { mutableIntStateOf(0) }

    // Form fields for quick CRUD
    var lang by remember { mutableStateOf("en") }
    var cefr by remember { mutableStateOf("A1") }
    var idField by remember { mutableStateOf("") }
    var titleOrWord by remember { mutableStateOf("") }
    var translationOrYt by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, null) }
                Text(strings.adminPanelTitle, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            }

            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Modules") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Vocab") })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Videos") })
            }

            Spacer(Modifier.height(10.dp))
            BulbulCard(modifier = Modifier.fillMaxWidth()) {
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(com.example.i18n.LearningLanguage.entries, key = { it.code }) { le ->
                        val l = le.code
                        FilterChip(selected = lang == l, onClick = { lang = l }, label = { Text(l.uppercase()) })
                    }
                    items(listOf("A1", "A2", "B1", "B2", "C1", "C2"), key = { it }) { c ->
                        FilterChip(selected = cefr == c, onClick = { cefr = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(
                    value = idField,
                    onValueChange = { idField = it },
                    label = { Text("ID (e.g. custom_1)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = titleOrWord,
                    onValueChange = { titleOrWord = it },
                    label = { Text(if (tab == 1) "Word" else "Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = translationOrYt,
                    onValueChange = { translationOrYt = it },
                    label = { Text(if (tab == 2) "YouTube Video ID" else "Translation / Description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                BulbulTactileButton(
                    text = strings.saveBtn,
                    onClick = {
                        val safeId = idField.ifBlank { "item_${System.currentTimeMillis()}" }
                        when (tab) {
                            0 -> onSaveModule(
                                AdminModuleDoc(
                                    moduleId = safeId,
                                    language = lang,
                                    cefrLevel = cefr,
                                    category = "unit",
                                    titleAz = titleOrWord.ifBlank { safeId },
                                    titleEn = titleOrWord.ifBlank { safeId },
                                    description = translationOrYt,
                                    version = 1
                                )
                            )
                            1 -> onSaveVocab(
                                AdminVocabDoc(
                                    wordId = safeId,
                                    language = lang,
                                    cefrLevel = cefr,
                                    word = titleOrWord.ifBlank { safeId },
                                    translationAz = translationOrYt.ifBlank { titleOrWord }
                                )
                            )
                            else -> {
                                val ytId = translationOrYt.trim()
                                if (ytId.isNotBlank()) {
                                    onSaveVideo(
                                        AdminVideoDoc(
                                            videoId = safeId,
                                            language = lang,
                                            cefrLevel = cefr,
                                            title = titleOrWord.ifBlank { safeId },
                                            youtubeId = ytId
                                        )
                                    )
                                }
                            }
                        }
                        idField = ""
                        titleOrWord = ""
                        translationOrYt = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Add, null, tint = Color.White) }
                )
            }

            Spacer(Modifier.height(10.dp))
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (tab) {
                    0 -> items(adminModules, key = { it.moduleId }) { m ->
                        BulbulCard(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("[${m.language}/${m.cefrLevel}] ${m.titleAz} (v${m.version})", style = MaterialTheme.typography.titleSmall)
                                    Text(m.moduleId, style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = {
                                    idField = m.moduleId; lang = m.language; cefr = m.cefrLevel; titleOrWord = m.titleAz; translationOrYt = m.description
                                }) { Icon(Icons.Default.Person, null) }
                                IconButton(onClick = { onDeleteModule(m.moduleId) }) { Icon(Icons.Default.Delete, null, tint = BerryCoral) }
                            }
                        }
                    }
                    1 -> items(adminVocab, key = { it.wordId }) { v ->
                        BulbulCard(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("[${v.language}/${v.cefrLevel}] ${v.word} → ${v.translationAz}", style = MaterialTheme.typography.titleSmall)
                                    Text(v.wordId, style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { onDeleteVocab(v.wordId) }) { Icon(Icons.Default.Delete, null, tint = BerryCoral) }
                            }
                        }
                    }
                    else -> items(adminVideos, key = { it.videoId }) { v ->
                        BulbulCard(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("[${v.language}/${v.cefrLevel}] ${v.title}", style = MaterialTheme.typography.titleSmall)
                                    Text("yt:${v.youtubeId}", style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { onDeleteVideo(v.videoId) }) { Icon(Icons.Default.Delete, null, tint = BerryCoral) }
                            }
                        }
                    }
                }
            }
        }
    }
}
