package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.MelavanMode
import com.example.model.NumberUtils
import com.example.model.Strings
import com.example.ui.MainViewModel
import com.example.ui.components.GoldInputField
import com.example.ui.components.QuickTouchSelector
import com.example.ui.components.ResultHighlightCard
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldPrimaryDark
import com.example.ui.theme.GoldPrimaryLight

@Composable
fun MelavanScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsState()
    val mode by viewModel.melavanMode.collectAsState()
    val initialWeight by viewModel.melavanInitialWeight.collectAsState()
    val initialTouch by viewModel.melavanInitialTouch.collectAsState()
    val targetTouch by viewModel.melavanTargetTouch.collectAsState()
    val pureGoldTouch by viewModel.melavanPureGoldTouch.collectAsState()

    val result = viewModel.calculateMelavanResult()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Mode Selector: Lower Touch (Add Alloy) vs Raise Touch (Add Pure Gold)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Lower Touch Button
                val isLower = mode == MelavanMode.LOWER_TOUCH
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { viewModel.melavanMode.value = MelavanMode.LOWER_TOUCH }
                        .testTag("mode_lower_touch"),
                    color = if (isLower) GoldPrimary else Color.Transparent,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.RemoveCircle,
                            contentDescription = null,
                            tint = if (isLower) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = Strings.get("mode_lower", language),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isLower) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.5.sp
                            ),
                            color = if (isLower) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                // Raise Touch Button
                val isRaise = mode == MelavanMode.RAISE_TOUCH
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { viewModel.melavanMode.value = MelavanMode.RAISE_TOUCH }
                        .testTag("mode_raise_touch"),
                    color = if (isRaise) GoldPrimary else Color.Transparent,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = null,
                            tint = if (isRaise) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = Strings.get("mode_raise", language),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isRaise) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.5.sp
                            ),
                            color = if (isRaise) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Inputs Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Initial Weight
                GoldInputField(
                    value = initialWeight,
                    onValueChange = { viewModel.melavanInitialWeight.value = it },
                    label = Strings.get("initial_gold_wt", language),
                    suffixText = "g (ગ્રામ)",
                    leadingIcon = Icons.Default.Scale,
                    testTag = "melavan_initial_weight"
                )

                // Initial Touch
                GoldInputField(
                    value = initialTouch,
                    onValueChange = { viewModel.melavanInitialTouch.value = it },
                    label = Strings.get("initial_touch", language),
                    suffixText = "% ટચ",
                    leadingIcon = Icons.Default.Percent,
                    testTag = "melavan_initial_touch"
                )

                QuickTouchSelector(
                    onSelectTouch = { viewModel.setMelavanInitialPreset(it) },
                    selectedTouch = initialTouch,
                    language = language
                )

                // Target Touch
                GoldInputField(
                    value = targetTouch,
                    onValueChange = { viewModel.melavanTargetTouch.value = it },
                    label = Strings.get("target_touch", language),
                    suffixText = "% ટચ",
                    leadingIcon = Icons.Default.Percent,
                    testTag = "melavan_target_touch"
                )

                QuickTouchSelector(
                    onSelectTouch = { viewModel.setMelavanPreset(it) },
                    selectedTouch = targetTouch,
                    language = language
                )

                // If raising touch, pure gold touch used
                if (mode == MelavanMode.RAISE_TOUCH) {
                    GoldInputField(
                        value = pureGoldTouch,
                        onValueChange = { viewModel.melavanPureGoldTouch.value = it },
                        label = Strings.get("pure_gold_touch", language),
                        suffixText = "% ટચ",
                        leadingIcon = Icons.Default.Percent,
                        testTag = "melavan_pure_gold_touch"
                    )
                }
            }
        }

        // Live Computed Result
        if (result != null) {
            val isLower = result.mode == MelavanMode.LOWER_TOUCH
            val highlightTitle = if (isLower) {
                Strings.get("result_melavan_add", language)
            } else {
                Strings.get("result_fine_add", language)
            }

            val detailsList = listOf(
                Pair(Strings.get("result_final_wt", language), "${NumberUtils.formatWeight(result.finalTotalWeight)} g"),
                Pair(Strings.get("result_final_fine", language), "${NumberUtils.formatWeight(result.finalFineGoldWeight)} g"),
                Pair(Strings.get("result_final_alloy", language), "${NumberUtils.formatWeight(result.alloyInFinal)} g"),
                Pair(
                    if (language == AppLanguage.GUJARATI) "પરિણામી ટચ" else "Resulting Touch",
                    "${NumberUtils.formatTouch(result.targetTouch)}%"
                )
            )

            ResultHighlightCard(
                title = highlightTitle,
                mainValue = NumberUtils.formatWeight(result.melavanToAdd),
                mainUnit = "g (ગ્રામ)",
                subtitle = if (isLower) {
                    if (language == AppLanguage.GUJARATI)
                        "${NumberUtils.formatWeight(result.initialWeight)}g @ ${NumberUtils.formatTouch(result.initialTouch)}% માં આટલું તાંબુ/મેળવણ ઉમેરો"
                    else
                        "Add this alloy weight into ${NumberUtils.formatWeight(result.initialWeight)}g @ ${NumberUtils.formatTouch(result.initialTouch)}%"
                } else {
                    if (language == AppLanguage.GUJARATI)
                        "${NumberUtils.formatWeight(result.initialWeight)}g @ ${NumberUtils.formatTouch(result.initialTouch)}% માં આટલું શુદ્ધ સોનું ઉમેરો"
                    else
                        "Add this pure gold weight into ${NumberUtils.formatWeight(result.initialWeight)}g @ ${NumberUtils.formatTouch(result.initialTouch)}%"
                },
                isPrimaryHighlight = true,
                details = detailsList
            )

            // Formula explanation card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Formula",
                        tint = GoldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isLower) {
                            "મેળવણ = ${NumberUtils.formatWeight(result.initialWeight)} × (${NumberUtils.formatTouch(result.initialTouch)} / ${NumberUtils.formatTouch(result.targetTouch)} - 1) = ${NumberUtils.formatWeight(result.melavanToAdd)}g"
                        } else {
                            "શુદ્ધ સોનું = ${NumberUtils.formatWeight(result.initialWeight)} × (${NumberUtils.formatTouch(result.targetTouch)} - ${NumberUtils.formatTouch(result.initialTouch)}) / (${NumberUtils.formatTouch(result.pureGoldTouchUsed)} - ${NumberUtils.formatTouch(result.targetTouch)}) = ${NumberUtils.formatWeight(result.melavanToAdd)}g"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Action Buttons: Save Slip & Share Slip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { viewModel.saveMelavanSlip() },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_melavan_slip_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = Strings.get("save_slip", language),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = {
                        shareMelavanSlip(context, result, language)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_melavan_slip_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GoldAccentDark)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = Strings.get("share", language),
                        color = GoldPrimary,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun shareMelavanSlip(context: Context, result: com.example.model.MelavanResult, lang: AppLanguage) {
    val isLower = result.mode == MelavanMode.LOWER_TOUCH
    val text = if (lang == AppLanguage.GUJARATI) {
        """
        ✨ મેળવણ હિસાબ રસીદ ✨
        ──────────────────────
        પ્રકાર: ${if (isLower) "ટચ ઘટાડવા (મેળવણ ઉમેરો)" else "ટચ વધારવા (શુદ્ધ સોનું ઉમેરો)"}
        હાલનું વજન: ${NumberUtils.formatWeight(result.initialWeight)} ગ્રામ
        હાલની ટચ: ${NumberUtils.formatTouch(result.initialTouch)}%
        ઇચ્છિત ટચ: ${NumberUtils.formatTouch(result.targetTouch)}%
        ──────────────────────
        👉 ${if (isLower) "ઉમેરવાનું મેળવણ" else "ઉમેરવાનું શુદ્ધ સોનું"}: ${NumberUtils.formatWeight(result.melavanToAdd)} ગ્રામ
        👉 કુલ તૈયાર વજન: ${NumberUtils.formatWeight(result.finalTotalWeight)} ગ્રામ
        👉 કુલ ફાઇન સોનું: ${NumberUtils.formatWeight(result.finalFineGoldWeight)} ગ્રામ
        ──────────────────────
        📱 મેળવણ કેલ્ક્યુલેટર એપ દ્વારા તૈયાર કરેલ
        """.trimIndent()
    } else {
        """
        ✨ Gold Melavan Slip ✨
        ──────────────────────
        Type: ${if (isLower) "Lower Touch (Add Alloy)" else "Raise Touch (Add Pure Gold)"}
        Initial Weight: ${NumberUtils.formatWeight(result.initialWeight)} g
        Initial Touch: ${NumberUtils.formatTouch(result.initialTouch)}%
        Target Touch: ${NumberUtils.formatTouch(result.targetTouch)}%
        ──────────────────────
        👉 ${if (isLower) "Alloy to Add" else "Pure Gold to Add"}: ${NumberUtils.formatWeight(result.melavanToAdd)} g
        👉 Final Total Weight: ${NumberUtils.formatWeight(result.finalTotalWeight)} g
        👉 Net Fine Gold: ${NumberUtils.formatWeight(result.finalFineGoldWeight)} g
        ──────────────────────
        📱 Calculated via Melavan Calculator App
        """.trimIndent()
    }

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Share Melavan Slip")
    context.startActivity(shareIntent)
}
