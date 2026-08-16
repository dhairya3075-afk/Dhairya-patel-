package com.example.model

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class AppLanguage {
    GUJARATI,
    ENGLISH
}

enum class MelavanMode {
    LOWER_TOUCH, // ટચ ઘટાડવા (તાંબુ/મેળવણ ઉમેરો - e.g. 99.50% to 91.60%)
    RAISE_TOUCH  // ટચ વધારવા (ચોખ્ખું સોનું ઉમેરો - e.g. 84.00% to 91.60%)
}

data class KaratPreset(
    val karat: String,
    val touch: Double,
    val hallmarkCode: String,
    val descriptionGu: String,
    val descriptionEn: String
)

val STANDARD_KARAT_PRESETS = listOf(
    KaratPreset("24K (999)", 99.90, "999", "શુદ્ધ સોનું / લગડી (Fine 999)", "Pure Gold Bullion 999"),
    KaratPreset("24K (995)", 99.50, "995", "ચોખ્ખું સોનું / પતળું (Standard 995)", "Standard Fine Gold 995"),
    KaratPreset("23K", 95.83, "958", "23 કેરેટ દાગીના", "23 Karat Ornaments"),
    KaratPreset("22K (916)", 91.60, "916", "હોલમાર્ક દાગીના (BIS 916)", "Hallmarked Jewellery (BIS 916)"),
    KaratPreset("20K", 83.33, "833", "20 કેરેટ દાગીના", "20 Karat Ornaments"),
    KaratPreset("18K (750)", 75.00, "750", "18 કેરેટ હીરા દાગીના", "18 Karat Diamond Jewellery"),
    KaratPreset("14K (585)", 58.33, "585", "14 કેરેટ લાઈટવેઈટ", "14 Karat Lightweight"),
    KaratPreset("9K (375)", 37.50, "375", "9 કેરેટ એક્સપોર્ટ", "9 Karat Export Jewellery")
)

data class GoldLotItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val label: String = "",
    val grossWeight: Double = 0.0,
    val touch: Double = 0.0,
    val ghatPercent: Double = 0.0
) {
    val netFineWeight: Double
        get() {
            val effectiveTouch = (touch - ghatPercent).coerceAtLeast(0.0)
            return (grossWeight * effectiveTouch) / 100.0
        }
    
    val alloyWeight: Double
        get() = (grossWeight - netFineWeight).coerceAtLeast(0.0)
}

data class SingleTouchResult(
    val grossWeight: Double,
    val touch: Double,
    val ghatPercent: Double,
    val fineGoldWeight: Double,
    val alloyWeight: Double,
    val goldRatePer10g: Double = 0.0,
    val totalFineValue: Double = 0.0,
    val makingCharges: Double = 0.0,
    val gstAmount: Double = 0.0,
    val grandTotal: Double = 0.0
)

data class MelavanResult(
    val mode: MelavanMode,
    val initialWeight: Double,
    val initialTouch: Double,
    val targetTouch: Double,
    val pureGoldTouchUsed: Double, // when raising touch, e.g. 99.50%
    val melavanToAdd: Double,      // alloy to add (if lowering) OR fine gold to add (if raising)
    val finalTotalWeight: Double,
    val finalFineGoldWeight: Double,
    val alloyInFinal: Double
)

data class MultiLotResult(
    val items: List<GoldLotItem>,
    val totalGrossWeight: Double,
    val totalFineGold: Double,
    val averageTouch: Double,
    // Target conversion on batch:
    val targetTouch: Double,
    val isRaising: Boolean,
    val adjustmentRequired: Double, // extra fine gold to add or extra alloy to add
    val resultingBatchWeight: Double
)

object NumberUtils {
    private val symbols = DecimalFormatSymbols(Locale.US)
    private val weightFormat = DecimalFormat("#,##0.000", symbols)
    private val touchFormat = DecimalFormat("0.00", symbols)
    private val currencyFormat = DecimalFormat("#,##,##0.00", symbols)
    private val integerFormat = DecimalFormat("#,##,##0", symbols)

    fun formatWeight(value: Double): String = weightFormat.format(value)
    fun formatTouch(value: Double): String = touchFormat.format(value)
    fun formatCurrency(value: Double): String = "₹ " + currencyFormat.format(value)
    fun formatNumber(value: Double): String = currencyFormat.format(value)
}

object Strings {
    fun get(key: String, lang: AppLanguage): String {
        val gu = gujaratiMap[key] ?: key
        val en = englishMap[key] ?: key
        return if (lang == AppLanguage.GUJARATI) gu else en
    }

    private val gujaratiMap = mapOf(
        "app_title" to "મેળવણ કેલ્ક્યુલેટર",
        "app_subtitle" to "સોનાની ટચ અને મેળવણ હિસાબ",
        "tab_melavan" to "મેળવણ (Alloy)",
        "tab_touch" to "ટચ કેલ્ક્યુલેટર",
        "tab_multi" to "મેલ્ટિંગ મિક્સિંગ",
        "tab_karat" to "કેરેટ / ભાવ",
        "tab_history" to "રસીદ હિસાબ",

        // Melavan Screen
        "melavan_title" to "મેળવણ ગણતરી (Melavan / Alloy Mixing)",
        "mode_lower" to "ટચ ઘટાડવા (તાંબુ / મેળવણ ઉમેરો)",
        "mode_raise" to "ટચ વધારવા (શુદ્ધ સોનું ઉમેરો)",
        "initial_gold_wt" to "હાલનું સોનાનું વજન (ગ્રામ)",
        "initial_touch" to "હાલની ટચ (%)",
        "target_touch" to "ઇચ્છિત ટચ (%)",
        "pure_gold_touch" to "શુદ્ધ સોનાની ટચ (%)",
        "calculate" to "ગણતરી કરો",
        "reset" to "સાફ કરો",
        "save_slip" to "રસીદ સેવ કરો",
        "share" to "શેર કરો",
        "result_melavan_add" to "ઉમેરવાનું મેળવણ (તાંબુ/એલોય)",
        "result_fine_add" to "ઉમેરવાનું શુદ્ધ સોનું (Fine Gold)",
        "result_final_wt" to "કુલ તૈયાર વજન",
        "result_final_fine" to "કુલ ફાઇન સોનું (Net Fine)",
        "result_final_alloy" to "કુલ મેળવણ / મિશ્રણ",
        "formula_note" to "સૂત્ર વિગત:",

        // Touch Screen
        "touch_title" to "ટચ / ફાઇન સોનું કેલ્ક્યુલેટર",
        "gross_weight" to "કાચું વજન (Gross Wt - g)",
        "gold_touch" to "ટચ / પ્યોરિટી (%)",
        "ghat_wastage" to "ઘાટ / ઘટ (%) [જો હોય તો]",
        "gold_rate_10g" to "સોનાનો ભાવ (પ્રતિ 10 ગ્રામ)",
        "fine_gold" to "ચોખ્ખું / ફાઇન સોનું",
        "alloy_weight" to "મેળવણ / ખાદ વજન",
        "fine_value" to "ફાઇન સોનાની કિંમત",
        "grand_total" to "કુલ રકમ",

        // Multi Lot Screen
        "multi_title" to "મેલ્ટિંગ મિક્સિંગ (વિવિધ દાગીના મેળવણ)",
        "add_item" to "+ દાગીનો / લોટ ઉમેરો",
        "item_label" to "વિગત (દા.ત. બંગડી, ચેઈન)",
        "weight" to "વજન (g)",
        "touch" to "ટચ (%)",
        "total_gross" to "કુલ વજન",
        "total_fine" to "કુલ ચોખ્ખું સોનું",
        "avg_touch" to "સરેરાશ પરિણામી ટચ",
        "batch_target_touch" to "બેચને આ ટચમાં ફેરવો (%)",
        "batch_add_fine" to "બેચમાં ઉમેરવાનું શુદ્ધ સોનું",
        "batch_add_alloy" to "બેચમાં ઉમેરવાનું મેળવણ",
        "batch_final_wt" to "તૈયાર બેચનું વજન",

        // Karat Screen
        "karat_title" to "કેરેટ / ટચ કન્વર્ટર અને ભાવ ગણતરી",
        "select_karat" to "કેરેટ પસંદ કરો:",
        "purity_equivalent" to "પ્યોરિટી સમકક્ષ:",
        "rate_calculator" to "દાગીના ભાવ અને કિંમત ગણતરી",
        "making_charges" to "ઘડામણ / મજૂરી (પ્રતિ ગ્રામ અથવા %)",
        "include_gst" to "3% GST ટેક્સ ઉમેરો",

        // History
        "history_title" to "સેવ કરેલી મેળવણ રસીદો",
        "no_history" to "હજુ કોઈ રસીદ સેવ કરેલ નથી",
        "slip_date" to "તારીખ / સમય",
        "slip_type" to "પ્રકાર",
        "delete_all" to "બધું ડિલીટ કરો",
        "delete_confirm" to "શું તમે બધો ઇતિહાસ સાફ કરવા માંગો છો?",

        // Quick Preset Labels
        "preset_995" to "99.50 (લગડી)",
        "preset_916" to "91.60 (22K)",
        "preset_840" to "84.00 (20K)",
        "preset_750" to "75.00 (18K)",
        "preset_583" to "58.33 (14K)"
    )

    private val englishMap = mapOf(
        "app_title" to "Melavan Calculator",
        "app_subtitle" to "Gold Touch & Alloy Mixing Calculator",
        "tab_melavan" to "Melavan (Alloy)",
        "tab_touch" to "Touch & Fine",
        "tab_multi" to "Melting Batch",
        "tab_karat" to "Karat & Rate",
        "tab_history" to "History / Slips",

        // Melavan Screen
        "melavan_title" to "Melavan & Touch Conversion",
        "mode_lower" to "Lower Touch (Add Alloy/Copper)",
        "mode_raise" to "Raise Touch (Add Pure Gold)",
        "initial_gold_wt" to "Current Gold Weight (g)",
        "initial_touch" to "Current Touch (%)",
        "target_touch" to "Target Touch (%)",
        "pure_gold_touch" to "Pure Gold Touch Used (%)",
        "calculate" to "Calculate",
        "reset" to "Reset",
        "save_slip" to "Save Slip",
        "share" to "Share Slip",
        "result_melavan_add" to "Melavan / Alloy to Add",
        "result_fine_add" to "Pure Gold to Add",
        "result_final_wt" to "Final Total Weight",
        "result_final_fine" to "Net Fine Gold Content",
        "result_final_alloy" to "Total Alloy Content",
        "formula_note" to "Calculation Formula:",

        // Touch Screen
        "touch_title" to "Touch & Fine Gold Calculator",
        "gross_weight" to "Gross Weight (g)",
        "gold_touch" to "Touch / Purity (%)",
        "ghat_wastage" to "Ghat / Wastage (%) [Optional]",
        "gold_rate_10g" to "Gold Rate (per 10 Grams)",
        "fine_gold" to "Net Fine Gold",
        "alloy_weight" to "Alloy / Impurity Wt",
        "fine_value" to "Fine Gold Value",
        "grand_total" to "Grand Total Amount",

        // Multi Lot Screen
        "multi_title" to "Multi-Item Melting & Batch Mixing",
        "add_item" to "+ Add Item / Lot",
        "item_label" to "Item Description (e.g. Bangles, Chain)",
        "weight" to "Weight (g)",
        "touch" to "Touch (%)",
        "total_gross" to "Total Gross Weight",
        "total_fine" to "Total Net Fine Gold",
        "avg_touch" to "Average Resulting Touch",
        "batch_target_touch" to "Convert Batch to Target Touch (%)",
        "batch_add_fine" to "Pure Gold to Add to Batch",
        "batch_add_alloy" to "Melavan (Alloy) to Add to Batch",
        "batch_final_wt" to "Final Batch Weight",

        // Karat Screen
        "karat_title" to "Karat / Touch Chart & Rate Valuation",
        "select_karat" to "Select Karat / Fineness:",
        "purity_equivalent" to "Purity Equivalent:",
        "rate_calculator" to "Ornament Valuation & Billing",
        "making_charges" to "Making Charges (₹/g or %)",
        "include_gst" to "Include 3% GST",

        // History
        "history_title" to "Saved Melting Slips & Records",
        "no_history" to "No saved slips found",
        "slip_date" to "Date / Time",
        "slip_type" to "Type",
        "delete_all" to "Clear All",
        "delete_confirm" to "Are you sure you want to clear all history records?",

        // Quick Preset Labels
        "preset_995" to "99.50 (Fine)",
        "preset_916" to "91.60 (22K)",
        "preset_840" to "84.00 (20K)",
        "preset_750" to "75.00 (18K)",
        "preset_583" to "58.33 (14K)"
    )
}
