package com.example.model

import java.math.BigDecimal

enum class AppLanguage {
  AR,
  EN,
}

enum class CalculatorTab {
  LIQUID,
  SOLID,
  PASTE,
  CONVERTER,
}

enum class NeutralizerType(val factor: BigDecimal, val defaultConc: String) {
  NAOH(BigDecimal("0.125"), "98"),
  TEA(BigDecimal("0.460"), "99"),
}

enum class ConversionDirection {
  KG_TO_L,
  L_TO_KG,
}

enum class MeasurementUnit {
  LITER,
  KG,
}

data class OilSpec(
  val id: String,
  val nameAr: String,
  val nameEn: String,
  val sapNaoh: BigDecimal,
  val sapKoh: BigDecimal,
  val density: BigDecimal,
  val hardness: Int,
  val cleansing: Int,
  val conditioning: Int,
  val bubbly: Int,
  val creamy: Int,
) {
  fun displayName(language: AppLanguage): String =
    if (language == AppLanguage.AR) nameAr else nameEn
}

data class OilEntry(
  val oilId: String,
  val weightGrams: BigDecimal,
)

data class ChemicalDensitySpec(
  val id: String,
  val nameAr: String,
  val nameEn: String,
  val density: BigDecimal,
) {
  fun displayName(language: AppLanguage): String =
    if (language == AppLanguage.AR) nameAr else nameEn
}

data class LiquidSoapInputs(
  val waterLiters: String = "1",
  val neutralizerType: NeutralizerType = NeutralizerType.NAOH,
  val labsaConc: String = "96",
  val neutConc: String = "98",
  val labsaPerL: String = "100",
  val slesPerL: String = "60",
  val betainePerL: String = "25",
  val cdePerL: String = "15",
  val glycerinPerL: String = "10",
  val saltPerL: String = "14",
  val perfumePerL: String = "3",
  val preservativePerL: String = "1",
)

data class LiquidFormulaRow(
  val id: String,
  val nameAr: String,
  val nameEn: String,
  val perLiterGrams: BigDecimal,
  val actualGrams: BigDecimal,
  val altValue: BigDecimal,
  val unit: MeasurementUnit,
  val isWater: Boolean = false,
  val isHighlight: Boolean = false,
) {
  fun displayName(language: AppLanguage): String =
    if (language == AppLanguage.AR) nameAr else nameEn
}

data class LiquidSoapResult(
  val rows: List<LiquidFormulaRow>,
  val totalBatchKg: BigDecimal,
  val effectiveWaterLiters: BigDecimal,
)

data class SaponificationInputs(
  val purity: String,
  val superfat: String,
  val waterRatio: String,
  val oils: List<OilEntry>,
)

data class SaponificationRow(
  val id: String,
  val nameAr: String,
  val nameEn: String,
  val actualGrams: BigDecimal,
  val primaryAltLabel: String,
  val perLiterWaterGrams: BigDecimal,
  val isWater: Boolean = false,
  val isHighlight: Boolean = false,
  val isTotal: Boolean = false,
) {
  fun displayName(language: AppLanguage): String =
    if (language == AppLanguage.AR) nameAr else nameEn
}

data class SoapQualityMetrics(
  val hardness: Int,
  val cleansing: Int,
  val conditioning: Int,
  val bubbly: Int,
  val creamy: Int,
)

data class SaponificationResult(
  val rows: List<SaponificationRow>,
  val totalOilsGrams: BigDecimal,
  val totalBatchKg: BigDecimal,
  val finalAlkaliGrams: BigDecimal,
  val waterGrams: BigDecimal,
  val quality: SoapQualityMetrics?,
)

data class DensityConversionResult(
  val mainValue: BigDecimal,
  val subValue: BigDecimal,
  val densityUsed: BigDecimal,
  val direction: ConversionDirection,
)
