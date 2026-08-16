package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.MeltingSlipEntity
import com.example.data.repository.MeltingRepository
import com.example.model.AppLanguage
import com.example.model.GoldLotItem
import com.example.model.KaratPreset
import com.example.model.MelavanMode
import com.example.model.MelavanResult
import com.example.model.MultiLotResult
import com.example.model.NumberUtils
import com.example.model.STANDARD_KARAT_PRESETS
import com.example.model.SingleTouchResult
import com.example.model.Strings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MeltingRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = MeltingRepository(db.meltingSlipDao())
    }

    val savedSlips: StateFlow<List<MeltingSlipEntity>> = repository.allSlips
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // App Language State
    private val _language = MutableStateFlow(AppLanguage.GUJARATI)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    fun toggleLanguage() {
        _language.value = if (_language.value == AppLanguage.GUJARATI) AppLanguage.ENGLISH else AppLanguage.GUJARATI
    }

    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
    }

    // Toast/Snackbar notifications
    private val _userMessage = MutableSharedFlow<String>()
    val userMessage = _userMessage.asSharedFlow()

    // -------------------------------------------------------------
    // TAB 1: MELAVAN (ALLOY / TOUCH CONVERSION)
    // -------------------------------------------------------------
    val melavanMode = MutableStateFlow(MelavanMode.LOWER_TOUCH)
    val melavanInitialWeight = MutableStateFlow("100.000")
    val melavanInitialTouch = MutableStateFlow("99.50")
    val melavanTargetTouch = MutableStateFlow("91.60")
    val melavanPureGoldTouch = MutableStateFlow("99.50") // when raising touch

    fun setMelavanPreset(targetTouchVal: Double) {
        melavanTargetTouch.value = NumberUtils.formatTouch(targetTouchVal)
    }

    fun setMelavanInitialPreset(initialTouchVal: Double) {
        melavanInitialTouch.value = NumberUtils.formatTouch(initialTouchVal)
    }

    fun calculateMelavanResult(): MelavanResult? {
        val initialWeight = melavanInitialWeight.value.toDoubleOrNull() ?: return null
        val initialTouch = melavanInitialTouch.value.toDoubleOrNull() ?: return null
        val targetTouch = melavanTargetTouch.value.toDoubleOrNull() ?: return null
        val pureTouch = melavanPureGoldTouch.value.toDoubleOrNull() ?: 99.50

        if (initialWeight <= 0 || initialTouch <= 0 || targetTouch <= 0) return null

        val mode = melavanMode.value
        return if (mode == MelavanMode.LOWER_TOUCH) {
            // Lowering touch: add alloy/melavan/copper/silver
            // Target touch must be <= initial touch
            val safeTarget = targetTouch.coerceAtMost(initialTouch)
            val melavanToAdd = if (safeTarget > 0) initialWeight * ((initialTouch / safeTarget) - 1.0) else 0.0
            val finalWeight = initialWeight + melavanToAdd
            val fineGoldWeight = (initialWeight * initialTouch) / 100.0
            val finalAlloyWeight = (finalWeight - fineGoldWeight).coerceAtLeast(0.0)

            MelavanResult(
                mode = mode,
                initialWeight = initialWeight,
                initialTouch = initialTouch,
                targetTouch = safeTarget,
                pureGoldTouchUsed = pureTouch,
                melavanToAdd = melavanToAdd.coerceAtLeast(0.0),
                finalTotalWeight = finalWeight,
                finalFineGoldWeight = fineGoldWeight,
                alloyInFinal = finalAlloyWeight
            )
        } else {
            // Raising touch: add pure gold
            // Target touch must be > initial touch and <= pureTouch
            val safePure = pureTouch.coerceAtLeast(targetTouch + 0.01)
            val divisor = (safePure - targetTouch).coerceAtLeast(0.0001)
            val fineGoldToAdd = initialWeight * ((targetTouch - initialTouch) / divisor).coerceAtLeast(0.0)
            val finalWeight = initialWeight + fineGoldToAdd
            val fineGoldWeight = (initialWeight * initialTouch + fineGoldToAdd * safePure) / 100.0
            val finalAlloyWeight = (finalWeight - fineGoldWeight).coerceAtLeast(0.0)

            MelavanResult(
                mode = mode,
                initialWeight = initialWeight,
                initialTouch = initialTouch,
                targetTouch = targetTouch,
                pureGoldTouchUsed = safePure,
                melavanToAdd = fineGoldToAdd,
                finalTotalWeight = finalWeight,
                finalFineGoldWeight = fineGoldWeight,
                alloyInFinal = finalAlloyWeight
            )
        }
    }

    fun saveMelavanSlip() {
        val result = calculateMelavanResult() ?: return
        viewModelScope.launch {
            val isLower = result.mode == MelavanMode.LOWER_TOUCH
            val title = if (isLower) "મેળવણ (ટચ ઘટાડવા)" else "મેળવણ (ટચ વધારવા)"
            val summaryGu = if (isLower) {
                "વજન: ${NumberUtils.formatWeight(result.initialWeight)}g @ ${NumberUtils.formatTouch(result.initialTouch)}% → મેળવણ: ${NumberUtils.formatWeight(result.melavanToAdd)}g (તૈયાર: ${NumberUtils.formatWeight(result.finalTotalWeight)}g @ ${NumberUtils.formatTouch(result.targetTouch)}%)"
            } else {
                "વજન: ${NumberUtils.formatWeight(result.initialWeight)}g @ ${NumberUtils.formatTouch(result.initialTouch)}% → શુદ્ધ સોનું: ${NumberUtils.formatWeight(result.melavanToAdd)}g (તૈયાર: ${NumberUtils.formatWeight(result.finalTotalWeight)}g @ ${NumberUtils.formatTouch(result.targetTouch)}%)"
            }
            val summaryEn = if (isLower) {
                "Initial: ${NumberUtils.formatWeight(result.initialWeight)}g @ ${NumberUtils.formatTouch(result.initialTouch)}% → Add Alloy: ${NumberUtils.formatWeight(result.melavanToAdd)}g (Final: ${NumberUtils.formatWeight(result.finalTotalWeight)}g @ ${NumberUtils.formatTouch(result.targetTouch)}%)"
            } else {
                "Initial: ${NumberUtils.formatWeight(result.initialWeight)}g @ ${NumberUtils.formatTouch(result.initialTouch)}% → Add Pure: ${NumberUtils.formatWeight(result.melavanToAdd)}g (Final: ${NumberUtils.formatWeight(result.finalTotalWeight)}g @ ${NumberUtils.formatTouch(result.targetTouch)}%)"
            }

            val entity = MeltingSlipEntity(
                title = title,
                calculationType = "MELAVAN",
                summaryGujarati = summaryGu,
                summaryEnglish = summaryEn,
                grossWeight = result.initialWeight,
                touchPercent = result.targetTouch,
                fineGoldWeight = result.finalFineGoldWeight,
                addedWeight = result.melavanToAdd,
                finalWeight = result.finalTotalWeight
            )
            repository.saveSlip(entity)
            val msg = if (_language.value == AppLanguage.GUJARATI) "મેળવણ રસીદ સફળતાપૂર્વક સેવ થઈ ગઈ!" else "Melavan slip saved successfully!"
            _userMessage.emit(msg)
        }
    }

    // -------------------------------------------------------------
    // TAB 2: TOUCH & FINE GOLD CALCULATOR
    // -------------------------------------------------------------
    val touchGrossWeight = MutableStateFlow("45.500")
    val touchPercent = MutableStateFlow("91.60")
    val touchGhat = MutableStateFlow("0.00")
    val touchGoldRate10g = MutableStateFlow("78500")
    val touchMakingCharges = MutableStateFlow("0")
    val touchIncludeGst = MutableStateFlow(false)

    fun calculateSingleTouchResult(): SingleTouchResult? {
        val gross = touchGrossWeight.value.toDoubleOrNull() ?: return null
        val touch = touchPercent.value.toDoubleOrNull() ?: return null
        val ghat = touchGhat.value.toDoubleOrNull() ?: 0.0
        val rate10g = touchGoldRate10g.value.toDoubleOrNull() ?: 0.0
        val making = touchMakingCharges.value.toDoubleOrNull() ?: 0.0
        val isGst = touchIncludeGst.value

        if (gross <= 0 || touch <= 0) return null

        val effectiveTouch = (touch - ghat).coerceAtLeast(0.0)
        val fineWeight = (gross * effectiveTouch) / 100.0
        val alloyWeight = (gross - fineWeight).coerceAtLeast(0.0)
        val fineValue = if (rate10g > 0) (fineWeight * (rate10g / 10.0)) else 0.0
        val totalMaking = making * gross
        val subtotal = fineValue + totalMaking
        val gst = if (isGst) subtotal * 0.03 else 0.0
        val grandTotal = subtotal + gst

        return SingleTouchResult(
            grossWeight = gross,
            touch = touch,
            ghatPercent = ghat,
            fineGoldWeight = fineWeight,
            alloyWeight = alloyWeight,
            goldRatePer10g = rate10g,
            totalFineValue = fineValue,
            makingCharges = totalMaking,
            gstAmount = gst,
            grandTotal = grandTotal
        )
    }

    fun saveSingleTouchSlip() {
        val result = calculateSingleTouchResult() ?: return
        viewModelScope.launch {
            val title = "ટચ / ફાઇન સોનું (${NumberUtils.formatTouch(result.touch)}%)"
            val summaryGu = "કાચું વજન: ${NumberUtils.formatWeight(result.grossWeight)}g, ટચ: ${NumberUtils.formatTouch(result.touch)}% → ફાઇન સોનું: ${NumberUtils.formatWeight(result.fineGoldWeight)}g, મેળવણ/ખાદ: ${NumberUtils.formatWeight(result.alloyWeight)}g"
            val summaryEn = "Gross: ${NumberUtils.formatWeight(result.grossWeight)}g @ ${NumberUtils.formatTouch(result.touch)}% → Fine Gold: ${NumberUtils.formatWeight(result.fineGoldWeight)}g, Alloy: ${NumberUtils.formatWeight(result.alloyWeight)}g"

            val entity = MeltingSlipEntity(
                title = title,
                calculationType = "TOUCH_FINE",
                summaryGujarati = summaryGu,
                summaryEnglish = summaryEn,
                grossWeight = result.grossWeight,
                touchPercent = result.touch,
                fineGoldWeight = result.fineGoldWeight,
                addedWeight = 0.0,
                finalWeight = result.grossWeight
            )
            repository.saveSlip(entity)
            val msg = if (_language.value == AppLanguage.GUJARATI) "ટચ રસીદ સેવ થઈ ગઈ!" else "Touch calculation slip saved!"
            _userMessage.emit(msg)
        }
    }

    // -------------------------------------------------------------
    // TAB 3: MULTI-ITEM MELTING & MIXING (મેલ્ટિંગ મિક્સિંગ)
    // -------------------------------------------------------------
    val multiLotItems = MutableStateFlow<List<GoldLotItem>>(
        listOf(
            GoldLotItem(label = "સોનાની ચેઈન", grossWeight = 24.500, touch = 91.60),
            GoldLotItem(label = "જૂની બંગડી", grossWeight = 32.800, touch = 84.00),
            GoldLotItem(label = "કાનના એરિંગ", grossWeight = 12.200, touch = 75.00)
        )
    )
    val multiBatchTargetTouch = MutableStateFlow("91.60")

    fun addMultiLotItem() {
        val current = multiLotItems.value.toMutableList()
        val index = current.size + 1
        current.add(GoldLotItem(label = "દાગીનો #$index", grossWeight = 10.000, touch = 91.60))
        multiLotItems.value = current
    }

    fun removeMultiLotItem(id: String) {
        if (multiLotItems.value.size > 1) {
            multiLotItems.value = multiLotItems.value.filter { it.id != id }
        }
    }

    fun updateMultiLotItem(id: String, label: String, grossWeight: Double, touch: Double, ghat: Double = 0.0) {
        multiLotItems.value = multiLotItems.value.map { item ->
            if (item.id == id) {
                item.copy(label = label, grossWeight = grossWeight, touch = touch, ghatPercent = ghat)
            } else {
                item
            }
        }
    }

    fun resetMultiLotItems() {
        multiLotItems.value = listOf(
            GoldLotItem(label = "દાગીનો #1", grossWeight = 20.000, touch = 91.60),
            GoldLotItem(label = "દાગીનો #2", grossWeight = 15.000, touch = 84.00)
        )
    }

    fun calculateMultiLotResult(): MultiLotResult? {
        val items = multiLotItems.value
        if (items.isEmpty()) return null

        var totalGross = 0.0
        var totalFine = 0.0
        for (item in items) {
            totalGross += item.grossWeight
            totalFine += item.netFineWeight
        }

        if (totalGross <= 0) return null

        val avgTouch = (totalFine / totalGross) * 100.0
        val targetTouch = multiBatchTargetTouch.value.toDoubleOrNull() ?: 91.60

        // Target adjustment on the batch:
        val isRaising = targetTouch > avgTouch
        val adjustment = if (isRaising) {
            // Pure gold (assume 99.50%) to add to batch
            val pureTouch = 99.50
            val divisor = (pureTouch - targetTouch).coerceAtLeast(0.0001)
            totalGross * ((targetTouch - avgTouch) / divisor).coerceAtLeast(0.0)
        } else {
            // Alloy to add to batch
            if (targetTouch > 0) totalGross * ((avgTouch / targetTouch) - 1.0).coerceAtLeast(0.0) else 0.0
        }
        val resultingBatchWeight = totalGross + adjustment

        return MultiLotResult(
            items = items,
            totalGrossWeight = totalGross,
            totalFineGold = totalFine,
            averageTouch = avgTouch,
            targetTouch = targetTouch,
            isRaising = isRaising,
            adjustmentRequired = adjustment,
            resultingBatchWeight = resultingBatchWeight
        )
    }

    fun saveMultiLotSlip() {
        val result = calculateMultiLotResult() ?: return
        viewModelScope.launch {
            val title = "મેલ્ટિંગ મિક્સિંગ (${result.items.size} દાગીના)"
            val summaryGu = "કુલ વજન: ${NumberUtils.formatWeight(result.totalGrossWeight)}g, સરેરાશ ટચ: ${NumberUtils.formatTouch(result.averageTouch)}% → કુલ ફાઇન સોનું: ${NumberUtils.formatWeight(result.totalFineGold)}g"
            val summaryEn = "Total Gross: ${NumberUtils.formatWeight(result.totalGrossWeight)}g @ Avg Touch: ${NumberUtils.formatTouch(result.averageTouch)}% → Net Fine: ${NumberUtils.formatWeight(result.totalFineGold)}g"

            val entity = MeltingSlipEntity(
                title = title,
                calculationType = "MULTI_MELTING",
                summaryGujarati = summaryGu,
                summaryEnglish = summaryEn,
                grossWeight = result.totalGrossWeight,
                touchPercent = result.averageTouch,
                fineGoldWeight = result.totalFineGold,
                addedWeight = result.adjustmentRequired,
                finalWeight = result.resultingBatchWeight
            )
            repository.saveSlip(entity)
            val msg = if (_language.value == AppLanguage.GUJARATI) "મેલ્ટિંગ બેચ રસીદ સેવ થઈ ગઈ!" else "Melting batch slip saved!"
            _userMessage.emit(msg)
        }
    }

    // -------------------------------------------------------------
    // TAB 4: KARAT CONVERTER & VALUATION
    // -------------------------------------------------------------
    val selectedKaratPreset = MutableStateFlow<KaratPreset>(STANDARD_KARAT_PRESETS[3]) // 22K 916
    val customKaratWeight = MutableStateFlow("10.000")
    val customGoldRate24k = MutableStateFlow("78500") // 24K rate per 10g
    val customMakingChargePerGram = MutableStateFlow("450")
    val customIncludeGst = MutableStateFlow(true)

    fun selectKarat(preset: KaratPreset) {
        selectedKaratPreset.value = preset
    }

    // -------------------------------------------------------------
    // TAB 5: HISTORY MANAGEMENT
    // -------------------------------------------------------------
    fun deleteSlip(id: Long) {
        viewModelScope.launch {
            repository.deleteSlip(id)
            val msg = if (_language.value == AppLanguage.GUJARATI) "રસીદ ડિલીટ થઈ ગઈ" else "Slip deleted"
            _userMessage.emit(msg)
        }
    }

    fun clearAllSlips() {
        viewModelScope.launch {
            repository.clearAllSlips()
            val msg = if (_language.value == AppLanguage.GUJARATI) "બધી રસીદો સાફ થઈ ગઈ" else "All slips cleared"
            _userMessage.emit(msg)
        }
    }
}
