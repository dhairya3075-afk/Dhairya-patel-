package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import com.example.model.GoldLotItem
import com.example.model.MultiLotResult
import com.example.model.NumberUtils
import com.example.model.Strings
import com.example.ui.MainViewModel
import com.example.ui.components.GoldInputField
import com.example.ui.components.QuickTouchSelector
import com.example.ui.components.ResultHighlightCard
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentDark
import com.example.ui.theme.GoldPrimary

@Composable
fun MultiLotMeltingScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsState()
    val items by viewModel.multiLotItems.collectAsState()
    val targetTouch by viewModel.multiBatchTargetTouch.collectAsState()

    val result = viewModel.calculateMultiLotResult()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top action bar for items
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${items.size} " + if (language == AppLanguage.GUJARATI) "દાગીના / લોટ" else "Items / Lots",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { viewModel.resetMultiLotItems() },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.testTag("reset_multi_lots_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = Strings.get("reset", language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { viewModel.addMultiLotItem() },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                    modifier = Modifier.testTag("add_lot_item_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = Strings.get("add_item", language),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // List of Lot Item Cards
        items.forEachIndexed { index, item ->
            LotItemCard(
                index = index + 1,
                item = item,
                onUpdate = { label, wt, touch ->
                    viewModel.updateMultiLotItem(item.id, label, wt, touch)
                },
                onDelete = { viewModel.removeMultiLotItem(item.id) },
                canDelete = items.size > 1,
                language = language
            )
        }

        // Live Total Melting Result Card
        if (result != null) {
            val detailsList = listOf(
                Pair(Strings.get("total_gross", language), "${NumberUtils.formatWeight(result.totalGrossWeight)} g"),
                Pair(Strings.get("total_fine", language), "${NumberUtils.formatWeight(result.totalFineGold)} g"),
                Pair(
                    if (language == AppLanguage.GUJARATI) "કુલ મેળવણ / ખાદ" else "Total Alloy Impurity",
                    "${NumberUtils.formatWeight((result.totalGrossWeight - result.totalFineGold).coerceAtLeast(0.0))} g"
                )
            )

            ResultHighlightCard(
                title = Strings.get("avg_touch", language),
                mainValue = "${NumberUtils.formatTouch(result.averageTouch)}%",
                mainUnit = "સરેરાશ ટચ",
                subtitle = if (language == AppLanguage.GUJARATI)
                    "કુલ ${items.size} દાગીના મેલ્ટિંગ કર્યા પછી પરિણામી ટચ"
                else
                    "Weighted average purity after melting all ${items.size} lots",
                isPrimaryHighlight = true,
                details = detailsList
            )

            // Batch Target Conversion Assistant Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, GoldAccent)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.GUJARATI)
                            "🎯 બેચ ટચ કન્વર્ઝન (મેળવણ / શુદ્ધ સોનું એડજસ્ટમેન્ટ)"
                        else
                            "🎯 Batch Purity Adjustment Helper",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldPrimary
                    )

                    GoldInputField(
                        value = targetTouch,
                        onValueChange = { viewModel.multiBatchTargetTouch.value = it },
                        label = Strings.get("batch_target_touch", language),
                        suffixText = "% ટચ",
                        testTag = "multi_batch_target_touch"
                    )

                    QuickTouchSelector(
                        onSelectTouch = { viewModel.multiBatchTargetTouch.value = NumberUtils.formatTouch(it) },
                        selectedTouch = targetTouch,
                        language = language
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (result.isRaising) Strings.get("batch_add_fine", language) else Strings.get("batch_add_alloy", language),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${NumberUtils.formatWeight(result.adjustmentRequired)} g",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldPrimary
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Strings.get("batch_final_wt", language),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${NumberUtils.formatWeight(result.resultingBatchWeight)} g @ ${NumberUtils.formatTouch(result.targetTouch)}%",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { viewModel.saveMultiLotSlip() },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_multi_slip_button"),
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
                        shareMultiLotSlip(context, result, language)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_multi_slip_button"),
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

@Composable
fun LotItemCard(
    index: Int,
    item: GoldLotItem,
    onUpdate: (String, Double, Double) -> Unit,
    onDelete: () -> Unit,
    canDelete: Boolean,
    language: AppLanguage
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lot_item_card_$index"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(GoldPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$index",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = item.label,
                        onValueChange = { onUpdate(it, item.grossWeight, item.touch) },
                        placeholder = { Text(Strings.get("item_label", language), fontSize = 13.sp) },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        singleLine = true,
                        modifier = Modifier.width(180.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldAccentDark,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                    )
                }

                if (canDelete) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Weight input
                OutlinedTextField(
                    value = if (item.grossWeight > 0) item.grossWeight.toString() else "",
                    onValueChange = {
                        val wt = it.toDoubleOrNull() ?: 0.0
                        onUpdate(item.label, wt, item.touch)
                    },
                    label = { Text(Strings.get("weight", language), fontSize = 12.sp) },
                    suffix = { Text("g", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAccentDark,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                // Touch input
                OutlinedTextField(
                    value = if (item.touch > 0) item.touch.toString() else "",
                    onValueChange = {
                        val tch = it.toDoubleOrNull() ?: 0.0
                        onUpdate(item.label, item.grossWeight, tch)
                    },
                    label = { Text(Strings.get("touch", language), fontSize = 12.sp) },
                    suffix = { Text("%", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAccentDark,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            }

            // Quick display of fine gold in this item
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "ફાઇન સોનું: ${NumberUtils.formatWeight(item.netFineWeight)} g",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = GoldAccentDark
                    )
                )
            }
        }
    }
}

private fun shareMultiLotSlip(context: Context, result: MultiLotResult, lang: AppLanguage) {
    val itemsSummary = result.items.mapIndexed { idx, item ->
        "  ${idx + 1}. ${item.label.ifBlank { "દાગીનો #${idx + 1}" }}: ${NumberUtils.formatWeight(item.grossWeight)}g @ ${NumberUtils.formatTouch(item.touch)}% = ${NumberUtils.formatWeight(item.netFineWeight)}g Fine"
    }.joinToString("\n")

    val text = if (lang == AppLanguage.GUJARATI) {
        """
        ✨ મેલ્ટિંગ મિક્સિંગ હિસાબ રસીદ ✨
        ──────────────────────
        દાગીનાની વિગત (${result.items.size} આઈટમ):
        $itemsSummary
        ──────────────────────
        👉 કુલ કાચું વજન: ${NumberUtils.formatWeight(result.totalGrossWeight)} ગ્રામ
        👉 કુલ ફાઇન સોનું: ${NumberUtils.formatWeight(result.totalFineGold)} ગ્રામ
        👉 સરેરાશ પરિણામી ટચ: ${NumberUtils.formatTouch(result.averageTouch)}%
        ──────────────────────
        🎯 ${NumberUtils.formatTouch(result.targetTouch)}% માં ફેરવવા માટે:
        👉 ${if (result.isRaising) "ઉમેરવાનું શુદ્ધ સોનું" else "ઉમેરવાનું મેળવણ"}: ${NumberUtils.formatWeight(result.adjustmentRequired)} ગ્રામ
        👉 તૈયાર બેચનું વજન: ${NumberUtils.formatWeight(result.resultingBatchWeight)} ગ્રામ
        ──────────────────────
        📱 મેળવણ કેલ્ક્યુલેટર એપ દ્વારા તૈયાર કરેલ
        """.trimIndent()
    } else {
        """
        ✨ Multi-Lot Melting Batch Slip ✨
        ──────────────────────
        Items (${result.items.size} lots):
        $itemsSummary
        ──────────────────────
        👉 Total Gross Weight: ${NumberUtils.formatWeight(result.totalGrossWeight)} g
        👉 Total Fine Gold: ${NumberUtils.formatWeight(result.totalFineGold)} g
        👉 Average Resulting Touch: ${NumberUtils.formatTouch(result.averageTouch)}%
        ──────────────────────
        🎯 Adjustment to reach ${NumberUtils.formatTouch(result.targetTouch)}%:
        👉 ${if (result.isRaising) "Pure Gold to Add" else "Alloy to Add"}: ${NumberUtils.formatWeight(result.adjustmentRequired)} g
        👉 Final Batch Weight: ${NumberUtils.formatWeight(result.resultingBatchWeight)} g
        ──────────────────────
        📱 Calculated via Melavan Calculator App
        """.trimIndent()
    }

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Share Melting Slip")
    context.startActivity(shareIntent)
}
