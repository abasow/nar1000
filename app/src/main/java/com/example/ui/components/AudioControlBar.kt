package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.automirrored.filled.ShortText
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AudioSourceKind
import com.example.core.AudioSpeechManager
import com.example.data.local.AudioPlaybackMode
import com.example.data.local.EnglishAccent
import com.example.data.local.VoiceGender
import com.example.i18n.AppStrings
import com.example.i18n.LearningLanguage
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SkyAzure

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NaturalAudioControlBar(
    textToSpeak: String,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    strings: AppStrings,
    showVoiceToggles: Boolean = false,
    englishAccent: EnglishAccent = EnglishAccent.US,
    voiceGender: VoiceGender = VoiceGender.FEMALE,
    onChangeAccent: ((EnglishAccent) -> Unit)? = null,
    onChangeGender: ((VoiceGender) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val audioStatus by audioManager.audioStatus.collectAsStateWithLifecycle()
    val hasMultipleWords = textToSpeak.trim().contains(" ")

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AssistChip(
                onClick = { audioManager.speakWithMode(textToSpeak, learningLanguage, AudioPlaybackMode.NORMAL) },
                label = { Text(strings.listenNormal) },
                leadingIcon = {
                    if (audioStatus.isSynthesizing) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size(18.dp))
                    }
                },
                modifier = Modifier.testTag("audio_normal_chip")
            )
            AssistChip(
                onClick = { audioManager.speakWithMode(textToSpeak, learningLanguage, AudioPlaybackMode.SLOW) },
                label = { Text(strings.listenSlow) },
                leadingIcon = { Icon(Icons.Default.SlowMotionVideo, null, Modifier.size(18.dp)) },
                modifier = Modifier.testTag("audio_slow_chip")
            )
            if (hasMultipleWords) {
                AssistChip(
                    onClick = { audioManager.speakWithMode(textToSpeak, learningLanguage, AudioPlaybackMode.WORD_BY_WORD) },
                    label = { Text("Söz-söz") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.ShortText, null, Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("audio_word_by_word_chip")
                )
                AssistChip(
                    onClick = { audioManager.speakWithMode(textToSpeak, learningLanguage, AudioPlaybackMode.CHUNKED) },
                    label = { Text("Hissə-hissə") },
                    leadingIcon = { Icon(Icons.Default.GraphicEq, null, Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("audio_chunked_chip")
                )
            }
        }

        if (showVoiceToggles || audioStatus.activeSource != AudioSourceKind.IDLE) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (audioStatus.activeSource != AudioSourceKind.IDLE && audioStatus.activeSource != AudioSourceKind.ERROR) {
                    val (badgeLabel, badgeColor) = when (audioStatus.activeSource) {
                        AudioSourceKind.LOCAL_ASSET -> "MP3 Audio" to EmeraldPrimary
                        AudioSourceKind.EDGE_TTS_CACHE -> "Edge TTS • Keş" to EmeraldPrimary
                        AudioSourceKind.EDGE_TTS_LIVE -> (if (audioStatus.isSynthesizing) "Edge TTS..." else "Edge TTS") to SkyAzure
                        AudioSourceKind.DEVICE_TTS -> "Cihaz TTS" to MaterialTheme.colorScheme.secondary
                        else -> "" to EmeraldPrimary
                    }
                    if (badgeLabel.isNotBlank()) {
                        Surface(
                            color = badgeColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.AutoAwesome, null, Modifier.size(14.dp), tint = badgeColor)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = badgeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badgeColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (showVoiceToggles && learningLanguage == LearningLanguage.EN && onChangeAccent != null) {
                    FilterChip(
                        selected = englishAccent == EnglishAccent.US,
                        onClick = {
                            onChangeAccent(if (englishAccent == EnglishAccent.US) EnglishAccent.UK else EnglishAccent.US)
                        },
                        label = { Text(if (englishAccent == EnglishAccent.US) "US Accent" else "UK Accent") }
                    )
                }

                if (showVoiceToggles && onChangeGender != null) {
                    FilterChip(
                        selected = voiceGender == VoiceGender.FEMALE,
                        onClick = {
                            onChangeGender(if (voiceGender == VoiceGender.FEMALE) VoiceGender.MALE else VoiceGender.FEMALE)
                        },
                        label = { Text(if (voiceGender == VoiceGender.FEMALE) "Qadın səsi" else "Kişi səsi") }
                    )
                }
            }
        }

        audioStatus.errorMessage?.let { errMsg ->
            Text(
                text = errMsg,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("audio_error_text")
            )
        }
    }
}
