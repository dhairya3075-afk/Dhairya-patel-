package com.example.ui.screens

import android.content.Context
import android.content.Intent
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
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.model.KaratPreset
import com.example.model.NumberUtils
import com.example.model.STANDARD_KARAT_PRESETS
import com.example.model.Strings
import com.example.ui.MainViewModel
import com.example.ui.components.GoldInputField
import com.example.ui.components.ResultHighlightCard
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentDark
import com.example.ui.theme.GoldAccentLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldPrimaryDark

@Composable
fun KaratConverterScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsState()
    val selectedKarat by viewModel.selectedKaratPreset.collectAsState()
    val weight by viewModel.customKaratWeight.collectAsState()
    val rate24k by viewModel.customGoldRate24k.collectAsState()
    val makingCharge by viewModel.customMakingChargePerGram.collectAsState()
    val includeGst by viewModel.customIncludeGst.collectAsState()

    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Price calculations
    val wt = weight.toDoubleOrNull() ?: 0.0
    val r24k = rate24k.toDoubleOrNull() ?: 0.0
    val mc = makingCharge.toDoubleOrNull() ?: 0.0

    val pureRatePerGram = r24k / 10.0
    val karatRatePerGram = pureRatePerGram * (selectedKarat.touch / 100.0)
    val goldValue = karatRatePerGram * wt
    val totalMaking = mc * wt
    val taxableAmount = goldValue + totalMaking
    val gst = if (includeGst) taxableAmount * 0.03 else 0.0
    val grandTotal = taxableAmount + gst

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Karat Grid / Presets
        Text(
            text = Strings.get("select_karat", language),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            STANDARD_KARAT_PRESETS.chunked(2).forEach { rowPresets ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowPresets.forEach { preset ->
                        val isSelected = preset.karat == selectedKarat.karat
                        KaratCard(
                            preset = preset,
                            isSelected = isSelected,
                            onSelect = { viewModel.selectKarat(preset) },
                            language = language,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Valuation Calculator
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Strings.get("rate_calculator", language),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = GoldPrimary
                    )

                    Surface(
                        color = GoldAccent.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${selectedKarat.karat} (${selectedKarat.hallmarkCode})",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldPrimary
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Weight
                GoldInputField(
                    value = weight,
                    onValueChange = { viewModel.customKaratWeight.value = it },
                    label = Strings.get("gross_weight", language),
                    suffixText = "g (ગ્રામ)",
                    leadingIcon = Icons.Default.Scale,
                    testTag = "karat_calc_weight"
                )

                // 24K Gold Rate
                GoldInputField(
                    value = rate24k,
                    onValueChange = { viewModel.customGoldRate24k.value = it },
                    label = if (language == AppLanguage.GUJARATI) "24K શુદ્ધ સોનાનો ભાવ (પ્રતિ 10g)" else "24K Pure Gold Rate (per 10g)",
                    suffixText = "₹ / 10g",
                    leadingIcon = Icons.Default.CurrencyRupee,
                    testTag = "karat_calc_rate24k"
                )

                // Making Charge
                GoldInputField(
                    value = makingCharge,
                    onValueChange = { viewModel.customMakingChargePerGram.value = it },
                    label = Strings.get("making_charges", language),
                    suffixText = "₹ / g",
                    leadingIcon = Icons.Default.CurrencyRupee,
                    testTag = "karat_calc_making"
                )

                // 3% GST Checkbox
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = includeGst,
                        onCheckedChange = { viewModel.customIncludeGst.value = it },
                        colors = CheckboxDefaults.colors(checkedColor = GoldPrimary),
                        modifier = Modifier.testTag("karat_gst_checkbox")
                    )
                    Text(
                        text = Strings.get("include_gst", language),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Live Total Valuation Result
        if (wt > 0 && r24k > 0) {
            val detailsList = mutableListOf(
                Pair("${selectedKarat.karat} " + (if (language == AppLanguage.GUJARATI) "ભાવ પ્રતિ ગ્રામ" else "Rate per Gram"), NumberUtils.formatCurrency(karatRatePerGram)),
                Pair(if (language == AppLanguage.GUJARATI) "સોનાની કિંમત" else "Gold Value", NumberUtils.formatCurrency(goldValue)),
                Pair(if (language == AppLanguage.GUJARATI) "ઘડામણ ખર્ચ" else "Making Charges", NumberUtils.formatCurrency(totalMaking))
            )
            if (gst > 0) {
                detailsList.add(Pair("3% GST", NumberUtils.formatCurrency(gst)))
            }

            ResultHighlightCard(
                title = Strings.get("grand_total", language),
                mainValue = NumberUtils.formatCurrency(grandTotal),
                mainUnit = "",
                subtitle = "${NumberUtils.formatWeight(wt)}g @ ${selectedKarat.karat} (${NumberUtils.formatTouch(selectedKarat.touch)}% ટચ)",
                isPrimaryHighlight = true,
                details = detailsList
            )

            // Share valuation quote
            OutlinedButton(
                onClick = {
                    shareValuationSlip(
                        context,
                        selectedKarat,
                        wt,
                        r24k,
                        karatRatePerGram,
                        goldValue,
                        totalMaking,
                        gst,
                        grandTotal,
                        language
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("share_karat_slip_button"),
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

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun KaratCard(
    preset: KaratPreset,
    isSelected: Boolean,
    onSelect: () -> Unit,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onSelect() }
            .testTag("karat_card_${preset.hallmarkCode}"),
        color = if (isSelected) GoldPrimary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, if (isSelected) GoldAccent else MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(12.dp),
        shadowElevation = if (isSelected) 3.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = preset.karat,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isSelected) GoldAccent else GoldAccent.copy(alpha = 0.2f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = preset.hallmarkCode,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        ),
                        color = if (isSelected) GoldPrimaryDark else GoldPrimary
                    )
                }
            }

            Text(
                text = "${NumberUtils.formatTouch(preset.touch)}% ટચ / Purity",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                ),
                color = if (isSelected) GoldAccentLight else GoldAccentDark
            )

            Text(
                text = if (language == AppLanguage.GUJARATI) preset.descriptionGu else preset.descriptionEn,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = if (isSelected) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

private fun shareValuationSlip(
    context: Context,
    preset: KaratPreset,
    wt: Double,
    r24k: Double,
    ratePerGram: Double,
    goldValue: Double,
    making: Double,
    gst: Double,
    grandTotal: Double,
    lang: AppLanguage
) {
    val text = if (lang == AppLanguage.GUJARATI) {
        """
        ✨ સોનાના દાગીના ભાવ હિસાબ ✨
        ──────────────────────
        કેરેટ / હોલમાર્ક: ${preset.karat} (BIS ${preset.hallmarkCode})
        ટચ / પ્યોરિટી: ${NumberUtils.formatTouch(preset.touch)}%
        વજન: ${NumberUtils.formatWeight(wt)} ગ્રામ
        24K શુદ્ધ સોનાનો ભાવ: ${NumberUtils.formatCurrency(r24k)} / 10g
        દાગીના ભાવ: ${NumberUtils.formatCurrency(ratePerGram)} / ગ્રામ
        ──────────────────────
        👉 સોનાની કિંમત: ${NumberUtils.formatCurrency(goldValue)}
        ${if (making > 0) "👉 ઘડામણ ખર્ચ: ${NumberUtils.formatCurrency(making)}\n" else ""}${if (gst > 0) "👉 3% GST: ${NumberUtils.formatCurrency(gst)}\n" else ""}──────────────────────
        💰 કુલ રકમ: ${NumberUtils.formatCurrency(grandTotal)}
        ──────────────────────
        📱 મેળવણ કેલ્ક્યુલેટર એપ દ્વારા તૈયાર કરેલ
        """.trimIndent()
    } else {
        """
        ✨ Gold Jewellery Valuation Slip ✨
        ──────────────────────
        Karat / Hallmark: ${preset.karat} (BIS ${preset.hallmarkCode})
        Touch / Purity: ${NumberUtils.formatTouch(preset.touch)}%
        Weight: ${NumberUtils.formatWeight(wt)} g
        24K Gold Rate: ${NumberUtils.formatCurrency(r24k)} / 10g
        Item Rate: ${NumberUtils.formatCurrency(ratePerGram)} / g
        ──────────────────────
        👉 Gold Value: ${NumberUtils.formatCurrency(goldValue)}
        ${if (making > 0) "👉 Making Charges: ${NumberUtils.formatCurrency(making)}\n" else ""}${if (gst > 0) "👉 3% GST: ${NumberUtils.formatCurrency(gst)}\n" else ""}──────────────────────
        💰 Grand Total: ${NumberUtils.formatCurrency(grandTotal)}
        ──────────────────────
        📱 Calculated via Melavan Calculator App
        """.trimIndent()
    }

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Share Valuation Slip")
    context.startActivity(shareIntent)
}
