package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.DialogueChoice
import com.example.model.Speaker
import com.example.ui.theme.BoardFrameGold
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldSoft
import com.example.ui.theme.DramaCrimson
import com.example.ui.theme.EspressoWood
import com.example.ui.theme.GemAmethyst
import com.example.ui.theme.HarborTeal
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SunlitCream
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WhitePure
import com.example.viewmodel.ActiveCutsceneState

@Composable
fun StoryCutsceneDialog(
    cutscene: ActiveCutsceneState,
    onPickChoice: (DialogueChoice) -> Unit,
    onAdvance: () -> Unit
) {
    val beat = cutscene.task.cutscene.getOrNull(cutscene.beatIndex) ?: return
    val reaction = cutscene.chosenReaction
    val activeSpeaker = reaction?.reactionSpeaker ?: beat.speaker
    val activeText = reaction?.reactionText ?: beat.text

    val speakerName = when (activeSpeaker) {
        Speaker.MAYA -> "Maya • Bistro Chef"
        Speaker.MARCO -> "Marco • Marina Architect"
        Speaker.NARRATOR -> "Harbor Mystery Clue"
    }
    val portraitRes = when (activeSpeaker) {
        Speaker.MAYA -> R.drawable.img_maya_portrait_1795691855041
        Speaker.MARCO -> R.drawable.img_marco_portrait_1795691854603
        Speaker.NARRATOR -> R.drawable.img_cafe_restored_1795691852606
    }

    Dialog(
        onDismissRequest = onAdvance,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(26.dp),
            color = SunlitCream,
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.5.dp, BoardFrameGold, RoundedCornerShape(26.dp))
                    .padding(18.dp)
            ) {
                // Chapter Tag & Task Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(DramaCrimson)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "CHAPTER ${cutscene.task.chapter}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = WhitePure,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                    Text(
                        text = cutscene.task.chapterTitle,
                        style = MaterialTheme.typography.titleMedium.copy(color = EspressoWood)
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Character Portrait + Dialogue Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        painter = painterResource(id = portraitRes),
                        contentDescription = speakerName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(86.dp)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .border(3.dp, CoinGold, CircleShape)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = speakerName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = if (activeSpeaker == Speaker.MARCO) HarborTeal else SunsetCoral
                            )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = cutscene.task.title,
                            style = MaterialTheme.typography.labelMedium.copy(color = InkSecondary)
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(CoinGoldSoft)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = EspressoWood,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "+${cutscene.task.rewardGems} 💎  +${cutscene.task.rewardEnergy} ⚡",
                                style = MaterialTheme.typography.labelSmall.copy(color = EspressoWood)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Expressive Dialogue Bubble
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(WhitePure)
                        .border(1.5.dp, BoardFrameGold.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "\"$activeText\"",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = InkPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                // Clue Banner on final beat
                val isFinalBeat = reaction != null || (beat.choices.isEmpty() && cutscene.beatIndex == cutscene.task.cutscene.lastIndex)
                if (isFinalBeat && cutscene.task.clueFound != null) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(HarborTeal.copy(alpha = 0.14f), CoinGoldSoft)
                                )
                            )
                            .border(1.dp, HarborTeal.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = HarborTeal,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "CLUE UNLOCKED: ${cutscene.task.clueFound}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = EspressoWood,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Interactive Drama Choices OR Continue CTA
                if (reaction == null && beat.choices.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        beat.choices.forEachIndexed { idx, choice ->
                            OutlinedButton(
                                onClick = { onPickChoice(choice) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = WhitePure,
                                    contentColor = EspressoWood
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("story_choice_$idx")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = choice.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "+${choice.bonusGems} 💎",
                                        style = MaterialTheme.typography.labelMedium.copy(color = GemAmethyst)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = onAdvance,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HarborTeal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("story_continue_button")
                    ) {
                        Text(
                            text = if (isFinalBeat) "Collect Rewards & Continue" else stringResource(R.string.continue_story),
                            style = MaterialTheme.typography.titleMedium.copy(color = WhitePure)
                        )
                    }
                }
            }
        }
    }
}
