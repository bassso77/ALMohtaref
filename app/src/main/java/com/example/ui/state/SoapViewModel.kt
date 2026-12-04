package com.example.ui.state

import androidx.lifecycle.ViewModel
import com.example.domain.SoapCalculator
import com.example.model.AppLanguage
import com.example.model.CalculatorTab
import com.example.model.ChemicalDensitySpec
import com.example.model.ConversionDirection
import com.example.model.DensityConversionResult
import com.example.model.LiquidSoapInputs
import com.example.model.LiquidSoapResult
import com.example.model.MeasurementUnit
import com.example.model.NeutralizerType
import com.example.model.OilEntry
import com.example.model.SaponificationInputs
import com.example.model.SaponificationResult
import com.example.model.SoapCatalog
import com.example.ui.SoapStrings
import java.math.BigDecimal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SoapUiState(
  val language: AppLanguage = AppLanguage.AR,
  val activeTab: CalculatorTab = CalculatorTab.LIQUID,
  val liquidInputs: LiquidSoapInputs = LiquidSoapInputs(),
  val liquidResult: LiquidSoapResult = SoapCalculator.calculateLiquidSoap(LiquidSoapInputs()),
  val solidInputs: SaponificationInputs = SaponificationInputs(
    purity = "99",
    superfat = "5",
    waterRatio = "2.2",
    oils = SoapCatalog.defaultSolidOils,
  ),
  val solidSelectedOilId: String = "olive",
  val solidOilWeightInput: String = "500",
  val solidResult: SaponificationResult = SoapCalculator.calculateSaponification(
    inputs = SaponificationInputs("99", "5", "2.2", SoapCatalog.defaultSolidOils),
    isSolidBar = true,
    language = AppLanguage.AR,
  ),
  val pasteInputs: SaponificationInputs = SaponificationInputs(
    purity = "90",
    superfat = "3",
    waterRatio = "3.0",
    oils = SoapCatalog.defaultPasteOils,
  ),
  val pasteSelectedOilId: String = "olive",
  val pasteOilWeightInput: String = "1000",
  val pasteResult: SaponificationResult = SoapCalculator.calculateSaponification(
    inputs = SaponificationInputs("90", "3", "3.0", SoapCatalog.defaultPasteOils),
    isSolidBar = false,
    language = AppLanguage.AR,
  ),
  val selectedChemical: ChemicalDensitySpec = SoapCatalog.chemicalDensities[1],
  val conversionDirection: ConversionDirection = ConversionDirection.KG_TO_L,
  val converterInput: String = "1",
  val conversionResult: DensityConversionResult = SoapCalculator.calculateDensityConversion(
    chemical = SoapCatalog.chemicalDensities[1],
    rawInput = "1",
    direction = ConversionDirection.KG_TO_L,
  ),
)

class SoapViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(SoapUiState())
  val uiState: StateFlow<SoapUiState> = _uiState.asStateFlow()

  fun toggleLanguage() {
    _uiState.update { state ->
      val nextLang = if (state.language == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
      state.copy(
        language = nextLang,
        solidResult = SoapCalculator.calculateSaponification(state.solidInputs, true, nextLang),
        pasteResult = SoapCalculator.calculateSaponification(state.pasteInputs, false, nextLang),
      )
    }
  }

  fun selectTab(tab: CalculatorTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  // --- Liquid Soap ---
  fun updateLiquidInputs(transform: (LiquidSoapInputs) -> LiquidSoapInputs) {
    _uiState.update { state ->
      val updated = transform(state.liquidInputs)
      state.copy(
        liquidInputs = updated,
        liquidResult = SoapCalculator.calculateLiquidSoap(updated),
      )
    }
  }

  fun selectNeutralizer(type: NeutralizerType) {
    updateLiquidInputs {
      it.copy(
        neutralizerType = type,
        neutConc = type.defaultConc,
      )
    }
  }

  // --- Solid Soap ---
  fun updateSolidParams(
    purity: String = _uiState.value.solidInputs.purity,
    superfat: String = _uiState.value.solidInputs.superfat,
    waterRatio: String = _uiState.value.solidInputs.waterRatio,
  ) {
    _uiState.update { state ->
      val updated = state.solidInputs.copy(purity = purity, superfat = superfat, waterRatio = waterRatio)
      state.copy(
        solidInputs = updated,
        solidResult = SoapCalculator.calculateSaponification(updated, true, state.language),
      )
    }
  }

  fun selectSolidOil(oilId: String) {
    _uiState.update { it.copy(solidSelectedOilId = oilId) }
  }

  fun updateSolidOilWeightInput(value: String) {
    _uiState.update { it.copy(solidOilWeightInput = value) }
  }

  fun addSolidOil() {
    _uiState.update { state ->
      val weight = SoapCalculator.parseDecimal(state.solidOilWeightInput)
      if (weight <= BigDecimal.ZERO) return@update state
      val updatedOils = mergeOil(state.solidInputs.oils, state.solidSelectedOilId, weight)
      val updated = state.solidInputs.copy(oils = updatedOils)
      state.copy(
        solidInputs = updated,
        solidResult = SoapCalculator.calculateSaponification(updated, true, state.language),
      )
    }
  }

  fun removeSolidOil(index: Int) {
    _uiState.update { state ->
      val updatedOils = state.solidInputs.oils.toMutableList().apply {
        if (index in indices) removeAt(index)
      }
      val updated = state.solidInputs.copy(oils = updatedOils)
      state.copy(
        solidInputs = updated,
        solidResult = SoapCalculator.calculateSaponification(updated, true, state.language),
      )
    }
  }

  // --- Paste Soap ---
  fun updatePasteParams(
    purity: String = _uiState.value.pasteInputs.purity,
    superfat: String = _uiState.value.pasteInputs.superfat,
    waterRatio: String = _uiState.value.pasteInputs.waterRatio,
  ) {
    _uiState.update { state ->
      val updated = state.pasteInputs.copy(purity = purity, superfat = superfat, waterRatio = waterRatio)
      state.copy(
        pasteInputs = updated,
        pasteResult = SoapCalculator.calculateSaponification(updated, false, state.language),
      )
    }
  }

  fun selectPasteOil(oilId: String) {
    _uiState.update { it.copy(pasteSelectedOilId = oilId) }
  }

  fun updatePasteOilWeightInput(value: String) {
    _uiState.update { it.copy(pasteOilWeightInput = value) }
  }

  fun addPasteOil() {
    _uiState.update { state ->
      val weight = SoapCalculator.parseDecimal(state.pasteOilWeightInput)
      if (weight <= BigDecimal.ZERO) return@update state
      val updatedOils = mergeOil(state.pasteInputs.oils, state.pasteSelectedOilId, weight)
      val updated = state.pasteInputs.copy(oils = updatedOils)
      state.copy(
        pasteInputs = updated,
        pasteResult = SoapCalculator.calculateSaponification(updated, false, state.language),
      )
    }
  }

  fun removePasteOil(index: Int) {
    _uiState.update { state ->
      val updatedOils = state.pasteInputs.oils.toMutableList().apply {
        if (index in indices) removeAt(index)
      }
      val updated = state.pasteInputs.copy(oils = updatedOils)
      state.copy(
        pasteInputs = updated,
        pasteResult = SoapCalculator.calculateSaponification(updated, false, state.language),
      )
    }
  }

  // --- Density Converter ---
  fun selectChemical(spec: ChemicalDensitySpec) {
    _uiState.update { state ->
      state.copy(
        selectedChemical = spec,
        conversionResult = SoapCalculator.calculateDensityConversion(
          chemical = spec,
          rawInput = state.converterInput,
          direction = state.conversionDirection,
        ),
      )
    }
  }

  fun setConversionDirection(direction: ConversionDirection) {
    _uiState.update { state ->
      state.copy(
        conversionDirection = direction,
        conversionResult = SoapCalculator.calculateDensityConversion(
          chemical = state.selectedChemical,
          rawInput = state.converterInput,
          direction = direction,
        ),
      )
    }
  }

  fun swapConversionDirection() {
    val next = if (_uiState.value.conversionDirection == ConversionDirection.KG_TO_L) {
      ConversionDirection.L_TO_KG
    } else {
      ConversionDirection.KG_TO_L
    }
    setConversionDirection(next)
  }

  fun updateConverterInput(value: String) {
    _uiState.update { state ->
      state.copy(
        converterInput = value,
        conversionResult = SoapCalculator.calculateDensityConversion(
          chemical = state.selectedChemical,
          rawInput = value,
          direction = state.conversionDirection,
        ),
      )
    }
  }

  fun resetActiveTabDefaults() {
    _uiState.update { state ->
      when (state.activeTab) {
        CalculatorTab.LIQUID -> {
          val defaults = LiquidSoapInputs()
          state.copy(
            liquidInputs = defaults,
            liquidResult = SoapCalculator.calculateLiquidSoap(defaults),
          )
        }
        CalculatorTab.SOLID -> {
          val defaults = SaponificationInputs("99", "5", "2.2", SoapCatalog.defaultSolidOils)
          state.copy(
            solidInputs = defaults,
            solidSelectedOilId = "olive",
            solidOilWeightInput = "500",
            solidResult = SoapCalculator.calculateSaponification(defaults, true, state.language),
          )
        }
        CalculatorTab.PASTE -> {
          val defaults = SaponificationInputs("90", "3", "3.0", SoapCatalog.defaultPasteOils)
          state.copy(
            pasteInputs = defaults,
            pasteSelectedOilId = "olive",
            pasteOilWeightInput = "1000",
            pasteResult = SoapCalculator.calculateSaponification(defaults, false, state.language),
          )
        }
        CalculatorTab.CONVERTER -> {
          val chem = SoapCatalog.chemicalDensities[1]
          state.copy(
            selectedChemical = chem,
            conversionDirection = ConversionDirection.KG_TO_L,
            converterInput = "1",
            conversionResult = SoapCalculator.calculateDensityConversion(chem, "1", ConversionDirection.KG_TO_L),
          )
        }
      }
    }
  }

  fun buildActiveRecipeSummary(): String {
    val state = _uiState.value
    val lang = state.language
    val str = SoapStrings.get(lang)
    return buildString {
      appendLine("${str.brandTitle} — ${str.brandSubtitle}")
      when (state.activeTab) {
        CalculatorTab.LIQUID -> {
          appendLine(str.liquidTableTitle)
          for (row in state.liquidResult.rows) {
            val unitLabel = if (row.unit == MeasurementUnit.LITER) str.literUnit else str.kgUnit
            appendLine(
              "• ${row.displayName(lang)}: ${SoapCalculator.format(row.actualGrams, 2)} ${str.gramsUnit} (${SoapCalculator.format(row.altValue, 3)} $unitLabel)"
            )
          }
          appendLine("${str.totalBatchBadge}: ${SoapCalculator.format(state.liquidResult.totalBatchKg, 3)} ${str.kgUnit}")
        }
        CalculatorTab.SOLID -> {
          appendLine(str.solidTableTitle)
          for (row in state.solidResult.rows) {
            appendLine(
              "• ${row.displayName(lang)}: ${SoapCalculator.format(row.actualGrams, 2)} ${str.gramsUnit} (${row.primaryAltLabel})"
            )
          }
        }
        CalculatorTab.PASTE -> {
          appendLine(str.pasteTableTitle)
          for (row in state.pasteResult.rows) {
            appendLine(
              "• ${row.displayName(lang)}: ${SoapCalculator.format(row.actualGrams, 2)} ${str.gramsUnit} (${row.primaryAltLabel})"
            )
          }
        }
        CalculatorTab.CONVERTER -> {
          val res = state.conversionResult
          val mainUnit = if (res.direction == ConversionDirection.KG_TO_L) str.literUnit else str.kgUnit
          val subUnit = if (res.direction == ConversionDirection.KG_TO_L) str.mlUnit else str.gramsUnit
          appendLine("${state.selectedChemical.displayName(lang)} (${str.densityLabel}: ${SoapCalculator.format(res.densityUsed, 3)})")
          appendLine("= ${SoapCalculator.format(res.mainValue, 4)} $mainUnit (${SoapCalculator.format(res.subValue, 1)} $subUnit)")
        }
      }
    }.trim()
  }

  private fun mergeOil(list: List<OilEntry>, oilId: String, weight: BigDecimal): List<OilEntry> {
    val existingIndex = list.indexOfFirst { it.oilId == oilId }
    return if (existingIndex >= 0) {
      list.mapIndexed { idx, item ->
        if (idx == existingIndex) item.copy(weightGrams = item.weightGrams.add(weight)) else item
      }
    } else {
      list + OilEntry(oilId, weight)
    }
  }
}
