package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.NumberUtils
import com.example.model.SingleTouchResult
import com.example.model.Strings
import com.example.ui.MainViewModel
import com.example.ui.components.GoldInputField
import com.example.ui.components.QuickTouchSelector
import com.example.ui.components.ResultHighlightCard
import com.example.ui.theme.GoldAccentDark
import com.example.ui.theme.GoldPrimary

@Composable
fun TouchCalculatorScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsState()
    val grossWeight by viewModel.touchGrossWeight.collectAsState()
    val touchPercent by viewModel.touchPercent.collectAsState()
    val ghat by viewModel.touchGhat.collectAsState()
    val rate10g by viewModel.touchGoldRate10g.collectAsState()
    val makingCharges by viewModel.touchMakingCharges.collectAsState()
    val includeGst by viewModel.touchIncludeGst.collectAsState()

    val result = viewModel.calculateSingleTouchResult()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Input Fields Card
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
                // Gross Weight
                GoldInputField(
                    value = grossWeight,
                    onValueChange = { viewModel.touchGrossWeight.value = it },
                    label = Strings.get("gross_weight", language),
                    suffixText = "g (ગ્રામ)",
                    leadingIcon = Icons.Default.Scale,
                    testTag = "touch_gross_weight"
                )

                // Touch %
                GoldInputField(
                    value = touchPercent,
                    onValueChange = { viewModel.touchPercent.value = it },
                    label = Strings.get("gold_touch", language),
                    suffixText = "% ટચ",
                    leadingIcon = Icons.Default.Percent,
                    testTag = "touch_percent_input"
                )

                QuickTouchSelector(
                    onSelectTouch = { viewModel.touchPercent.value = NumberUtils.formatTouch(it) },
                    selectedTouch = touchPercent,
                    language = language
                )

                // Optional Ghat / Wastage %
                GoldInputField(
                    value = ghat,
                    onValueChange = { viewModel.touchGhat.value = it },
                    label = Strings.get("ghat_wastage", language),
                    suffixText = "% ઘાટ",
                    leadingIcon = Icons.Default.Percent,
                    testTag = "touch_ghat_input"
                )

                // Gold Rate per 10g
                GoldInputField(
                    value = rate10g,
                    onValueChange = { viewModel.touchGoldRate10g.value = it },
                    label = Strings.get("gold_rate_10g", language),
                    suffixText = "₹ / 10g",
                    leadingIcon = Icons.Default.CurrencyRupee,
                    testTag = "touch_gold_rate_input"
                )

                // Optional Making charges & GST
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = includeGst,
                        onCheckedChange = { viewModel.touchIncludeGst.value = it },
                        colors = CheckboxDefaults.colors(checkedColor = GoldPrimary),
                        modifier = Modifier.testTag("include_gst_checkbox")
                    )
                    Text(
                        text = Strings.get("include_gst", language),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Live Computed Result
        if (result != null) {
            val detailsList = mutableListOf(
                Pair(Strings.get("gross_weight", language), "${NumberUtils.formatWeight(result.grossWeight)} g"),
                Pair(Strings.get("gold_touch", language), "${NumberUtils.formatTouch(result.touch)}%"),
                Pair(Strings.get("alloy_weight", language), "${NumberUtils.formatWeight(result.alloyWeight)} g")
            )

            if (result.goldRatePer10g > 0) {
                detailsList.add(Pair(Strings.get("fine_value", language), NumberUtils.formatCurrency(result.totalFineValue)))
                if (result.gstAmount > 0) {
                    detailsList.add(Pair("3% GST", NumberUtils.formatCurrency(result.gstAmount)))
                }
                detailsList.add(Pair(Strings.get("grand_total", language), NumberUtils.formatCurrency(result.grandTotal)))
            }

            ResultHighlightCard(
                title = Strings.get("fine_gold", language),
                mainValue = NumberUtils.formatWeight(result.fineGoldWeight),
                mainUnit = "g (ચોખ્ખું સોનું)",
                subtitle = if (language == AppLanguage.GUJARATI)
                    "${NumberUtils.formatWeight(result.grossWeight)}g ના ${NumberUtils.formatTouch(result.touch)}% ટચે ફાઇન સોનું"
                else
                    "Net fine gold content in ${NumberUtils.formatWeight(result.grossWeight)}g @ ${NumberUtils.formatTouch(result.touch)}%",
                isPrimaryHighlight = true,
                details = detailsList
            )

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { viewModel.saveSingleTouchSlip() },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_touch_slip_button"),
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
                        shareTouchSlip(context, result, language)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_touch_slip_button"),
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

private fun shareTouchSlip(context: Context, result: SingleTouchResult, lang: AppLanguage) {
    val text = if (lang == AppLanguage.GUJARATI) {
        """
        ✨ ટચ અને ફાઇન સોનું રસીદ ✨
        ──────────────────────
        કાચું વજન: ${NumberUtils.formatWeight(result.grossWeight)} ગ્રામ
        ટચ / પ્યોરિટી: ${NumberUtils.formatTouch(result.touch)}%
        ${if (result.ghatPercent > 0) "ઘાટ / ઘટ: ${NumberUtils.formatTouch(result.ghatPercent)}%\n" else ""}──────────────────────
        👉 ચોખ્ખું / ફાઇન સોનું: ${NumberUtils.formatWeight(result.fineGoldWeight)} ગ્રામ
        👉 મેળવણ / ખાદ વજન: ${NumberUtils.formatWeight(result.alloyWeight)} ગ્રામ
        ${if (result.goldRatePer10g > 0) "👉 સોનાનો ભાવ: ${NumberUtils.formatCurrency(result.goldRatePer10g)} / 10g\n👉 ફાઇન સોનાની કિંમત: ${NumberUtils.formatCurrency(result.totalFineValue)}\n👉 કુલ રકમ: ${NumberUtils.formatCurrency(result.grandTotal)}\n" else ""}──────────────────────
        📱 મેળવણ કેલ્ક્યુલેટર એપ દ્વારા તૈયાર કરેલ
        """.trimIndent()
    } else {
        """
        ✨ Gold Touch & Fine Slip ✨
        ──────────────────────
        Gross Weight: ${NumberUtils.formatWeight(result.grossWeight)} g
        Touch / Purity: ${NumberUtils.formatTouch(result.touch)}%
        ${if (result.ghatPercent > 0) "Ghat / Wastage: ${NumberUtils.formatTouch(result.ghatPercent)}%\n" else ""}──────────────────────
        👉 Net Fine Gold: ${NumberUtils.formatWeight(result.fineGoldWeight)} g
        👉 Alloy / Impurity Wt: ${NumberUtils.formatWeight(result.alloyWeight)} g
        ${if (result.goldRatePer10g > 0) "👉 Gold Rate: ${NumberUtils.formatCurrency(result.goldRatePer10g)} / 10g\n👉 Fine Value: ${NumberUtils.formatCurrency(result.totalFineValue)}\n👉 Grand Total: ${NumberUtils.formatCurrency(result.grandTotal)}\n" else ""}──────────────────────
        📱 Calculated via Melavan Calculator App
        """.trimIndent()
    }

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Share Touch Slip")
    context.startActivity(shareIntent)
}
