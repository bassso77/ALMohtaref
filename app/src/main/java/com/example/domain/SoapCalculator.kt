package com.example.domain

import com.example.model.AppLanguage
import com.example.model.ChemicalDensitySpec
import com.example.model.ConversionDirection
import com.example.model.DensityConversionResult
import com.example.model.LiquidFormulaRow
import com.example.model.LiquidSoapInputs
import com.example.model.LiquidSoapResult
import com.example.model.MeasurementUnit
import com.example.model.NeutralizerType
import com.example.model.SaponificationInputs
import com.example.model.SaponificationResult
import com.example.model.SaponificationRow
import com.example.model.SoapCatalog
import com.example.model.SoapQualityMetrics
import java.math.BigDecimal
import java.math.RoundingMode

object SoapCalculator {

  private const val INTERNAL_SCALE = 10
  private val DEC_100 = BigDecimal("100")
  private val DEC_1000 = BigDecimal("1000")

  fun parseDecimal(raw: String): BigDecimal {
    val normalized = buildString {
      for (ch in raw.trim()) {
        when (ch) {
          in '0'..'9' -> append(ch)
          in '\u0660'..'\u0669' -> append(('0'.code + (ch.code - '\u0660'.code)).toChar())
          in '\u06F0'..'\u06F9' -> append(('0'.code + (ch.code - '\u06F0'.code)).toChar())
          '.', ',', '\u066B', '\u060C' -> append('.')
          '-' -> if (isEmpty()) append('-')
        }
      }
    }
    if (normalized.isEmpty() || normalized == "." || normalized == "-") return BigDecimal.ZERO
    // Keep only the first decimal point if multiple exist
    val firstDot = normalized.indexOf('.')
    val clean = if (firstDot >= 0) {
      val intPart = normalized.substring(0, firstDot)
      val fracPart = normalized.substring(firstDot + 1).replace(".", "")
      "$intPart.$fracPart"
    } else {
      normalized
    }
    return clean.toBigDecimalOrNull() ?: BigDecimal.ZERO
  }

  fun format(value: BigDecimal, decimals: Int = 2): String =
    value.setScale(decimals, RoundingMode.HALF_UP).toPlainString()

  fun calculateLiquidSoap(inputs: LiquidSoapInputs): LiquidSoapResult {
    var waterLiters = parseDecimal(inputs.waterLiters)
    if (waterLiters <= BigDecimal.ZERO) waterLiters = BigDecimal.ONE

    var labsaConc = parseDecimal(inputs.labsaConc)
    if (labsaConc <= BigDecimal.ZERO || labsaConc > DEC_100) labsaConc = DEC_100

    var neutConc = parseDecimal(inputs.neutConc)
    if (neutConc <= BigDecimal.ZERO || neutConc > DEC_100) neutConc = DEC_100

    val labsaPerL = parseDecimal(inputs.labsaPerL).coerceAtLeastZero()
    val slesPerL = parseDecimal(inputs.slesPerL).coerceAtLeastZero()
    val betainePerL = parseDecimal(inputs.betainePerL).coerceAtLeastZero()
    val cdePerL = parseDecimal(inputs.cdePerL).coerceAtLeastZero()
    val glycPerL = parseDecimal(inputs.glycerinPerL).coerceAtLeastZero()
    val saltPerL = parseDecimal(inputs.saltPerL).coerceAtLeastZero()
    val perfPerL = parseDecimal(inputs.perfumePerL).coerceAtLeastZero()
    val presPerL = parseDecimal(inputs.preservativePerL).coerceAtLeastZero()

    val pureLabsaPerL = labsaPerL.multiply(labsaConc.divide(DEC_100, INTERNAL_SCALE, RoundingMode.HALF_UP))
    val pureNeutPerL = pureLabsaPerL.multiply(inputs.neutralizerType.factor)
    val commNeutPerL = pureNeutPerL.divide(neutConc.divide(DEC_100, INTERNAL_SCALE, RoundingMode.HALF_UP), INTERNAL_SCALE, RoundingMode.HALF_UP)

    val neutNameAr = if (inputs.neutralizerType == NeutralizerType.TEA) {
      "تراي إيثانول أمين (للتعادل)"
    } else {
      "الصودا الكاوية (للتعادل)"
    }
    val neutNameEn = if (inputs.neutralizerType == NeutralizerType.TEA) {
      "Triethanolamine TEA (Neutralizer)"
    } else {
      "Caustic Soda NaOH (Neutralizer)"
    }

    data class Spec(
      val id: String,
      val nameAr: String,
      val nameEn: String,
      val perL: BigDecimal,
      val density: BigDecimal,
      val unit: MeasurementUnit,
      val isWater: Boolean = false,
      val isHighlight: Boolean = false,
    )

    val specs = listOf(
      Spec("water", "الماء المقطر (الأساس)", "Distilled Water (Base)", DEC_1000, BigDecimal("1.000"), MeasurementUnit.LITER, isWater = true),
      Spec("neutralizer", neutNameAr, neutNameEn, commNeutPerL, BigDecimal("1.000"), MeasurementUnit.KG, isHighlight = true),
      Spec("labsa", "حمض السلفونيك (LABSA)", "Sulfonic Acid (LABSA)", labsaPerL, BigDecimal("1.050"), MeasurementUnit.LITER, isHighlight = true),
      Spec("sles", "تكسابون (SLES)", "Texapon (SLES)", slesPerL, BigDecimal("1.040"), MeasurementUnit.LITER),
      Spec("betaine", "بيتاين (معزز رغوة)", "Betaine (Foam Booster)", betainePerL, BigDecimal("1.045"), MeasurementUnit.LITER),
      Spec("cde", "كمبرلان (CDE)", "Comperlan (CDE)", cdePerL, BigDecimal("0.990"), MeasurementUnit.LITER),
      Spec("glycerin", "جلسرين نباتي", "Vegetable Glycerin", glycPerL, BigDecimal("1.260"), MeasurementUnit.LITER),
      Spec("salt", "ملح الطعام (مغلظ)", "Table Salt (Thickener)", saltPerL, BigDecimal("1.000"), MeasurementUnit.KG),
      Spec("perfume", "عطر زيتي مركز", "Concentrated Fragrance", perfPerL, BigDecimal("0.950"), MeasurementUnit.LITER),
      Spec("preservative", "مادة حافظة", "Preservative", presPerL, BigDecimal("1.000"), MeasurementUnit.KG),
    )

    var totalBatchGrams = BigDecimal.ZERO
    val rows = specs.map { spec ->
      val actualGrams = spec.perL.multiply(waterLiters)
      totalBatchGrams = totalBatchGrams.add(actualGrams)
      val altVal = if (spec.unit == MeasurementUnit.LITER) {
        actualGrams.divide(DEC_1000, INTERNAL_SCALE, RoundingMode.HALF_UP)
          .divide(spec.density, INTERNAL_SCALE, RoundingMode.HALF_UP)
      } else {
        actualGrams.divide(DEC_1000, INTERNAL_SCALE, RoundingMode.HALF_UP)
      }
      LiquidFormulaRow(
        id = spec.id,
        nameAr = spec.nameAr,
        nameEn = spec.nameEn,
        perLiterGrams = spec.perL,
        actualGrams = actualGrams,
        altValue = altVal,
        unit = spec.unit,
        isWater = spec.isWater,
        isHighlight = spec.isHighlight,
      )
    }

    return LiquidSoapResult(
      rows = rows,
      totalBatchKg = totalBatchGrams.divide(DEC_1000, INTERNAL_SCALE, RoundingMode.HALF_UP),
      effectiveWaterLiters = waterLiters,
    )
  }

  fun calculateSaponification(
    inputs: SaponificationInputs,
    isSolidBar: Boolean,
    language: AppLanguage,
  ): SaponificationResult {
    var purity = parseDecimal(inputs.purity)
    if (purity <= BigDecimal.ZERO || purity > DEC_100) purity = DEC_100

    var superfat = parseDecimal(inputs.superfat)
    if (superfat < BigDecimal.ZERO || superfat >= DEC_100) superfat = BigDecimal.ZERO

    var waterRatio = parseDecimal(inputs.waterRatio)
    if (waterRatio <= BigDecimal.ZERO) waterRatio = BigDecimal("2.0")

    var totalOilsGrams = BigDecimal.ZERO
    var pureAlkaliGrams = BigDecimal.ZERO
    var wHard = BigDecimal.ZERO
    var wClean = BigDecimal.ZERO
    var wCond = BigDecimal.ZERO
    var wBub = BigDecimal.ZERO
    var wCream = BigDecimal.ZERO

    for (entry in inputs.oils) {
      val oil = SoapCatalog.findOil(entry.oilId) ?: continue
      val weight = entry.weightGrams.coerceAtLeastZero()
      val sap = if (isSolidBar) oil.sapNaoh else oil.sapKoh
      totalOilsGrams = totalOilsGrams.add(weight)
      pureAlkaliGrams = pureAlkaliGrams.add(weight.multiply(sap))

      if (isSolidBar) {
        wHard = wHard.add(weight.multiply(BigDecimal(oil.hardness)))
        wClean = wClean.add(weight.multiply(BigDecimal(oil.cleansing)))
        wCond = wCond.add(weight.multiply(BigDecimal(oil.conditioning)))
        wBub = wBub.add(weight.multiply(BigDecimal(oil.bubbly)))
        wCream = wCream.add(weight.multiply(BigDecimal(oil.creamy)))
      }
    }

    val superfatFactor = BigDecimal.ONE.subtract(superfat.divide(DEC_100, INTERNAL_SCALE, RoundingMode.HALF_UP))
    val adjustedAlkali = pureAlkaliGrams.multiply(superfatFactor)
    val finalAlkaliGrams = adjustedAlkali.divide(purity.divide(DEC_100, INTERNAL_SCALE, RoundingMode.HALF_UP), INTERNAL_SCALE, RoundingMode.HALF_UP)

    val waterGrams = finalAlkaliGrams.multiply(waterRatio)
    val waterLiters = waterGrams.divide(DEC_1000, INTERNAL_SCALE, RoundingMode.HALF_UP)
    val perLiterWaterFactor = if (waterLiters > BigDecimal.ZERO) {
      BigDecimal.ONE.divide(waterLiters, INTERNAL_SCALE, RoundingMode.HALF_UP)
    } else {
      BigDecimal.ZERO
    }

    val literUnit = if (language == AppLanguage.AR) "لتر" else "L"
    val kgUnit = if (language == AppLanguage.AR) "كجم" else "kg"

    val rows = mutableListOf<SaponificationRow>()
    rows += SaponificationRow(
      id = "water",
      nameAr = "الماء المقطر (المذيب)",
      nameEn = "Distilled Water (Solvent)",
      actualGrams = waterGrams,
      primaryAltLabel = "${format(waterLiters, 3)} $literUnit",
      perLiterWaterGrams = DEC_1000,
      isWater = true,
    )

    val alkaliPerL = finalAlkaliGrams.multiply(perLiterWaterFactor)
    rows += SaponificationRow(
      id = "alkali",
      nameAr = if (isSolidBar) "هيدروكسيد الصوديوم (NaOH)" else "هيدروكسيد البوتاسيوم (KOH)",
      nameEn = if (isSolidBar) "Sodium Hydroxide (NaOH)" else "Potassium Hydroxide (KOH)",
      actualGrams = finalAlkaliGrams,
      primaryAltLabel = "${format(finalAlkaliGrams.divide(DEC_1000, INTERNAL_SCALE, RoundingMode.HALF_UP), 3)} $kgUnit",
      perLiterWaterGrams = alkaliPerL,
      isHighlight = true,
    )

    for (entry in inputs.oils) {
      val oil = SoapCatalog.findOil(entry.oilId) ?: continue
      val weightKg = entry.weightGrams.divide(DEC_1000, INTERNAL_SCALE, RoundingMode.HALF_UP)
      val volLiters = weightKg.divide(oil.density, INTERNAL_SCALE, RoundingMode.HALF_UP)
      val perL = entry.weightGrams.multiply(perLiterWaterFactor)
      rows += SaponificationRow(
        id = "oil_${oil.id}",
        nameAr = oil.nameAr,
        nameEn = oil.nameEn,
        actualGrams = entry.weightGrams,
        primaryAltLabel = "${format(weightKg, 3)} $kgUnit (${format(volLiters, 2)} $literUnit)",
        perLiterWaterGrams = perL,
      )
    }

    val totalBatchGrams = totalOilsGrams.add(finalAlkaliGrams).add(waterGrams)
    val totalBatchKg = totalBatchGrams.divide(DEC_1000, INTERNAL_SCALE, RoundingMode.HALF_UP)
    rows += SaponificationRow(
      id = "total",
      nameAr = "الإجمالي الكلي للتشغيلة",
      nameEn = "Total Batch Weight",
      actualGrams = totalBatchGrams,
      primaryAltLabel = "${format(totalBatchKg, 3)} $kgUnit",
      perLiterWaterGrams = totalBatchGrams.multiply(perLiterWaterFactor),
      isTotal = true,
    )

    val quality = if (isSolidBar && totalOilsGrams > BigDecimal.ZERO) {
      SoapQualityMetrics(
        hardness = wHard.divide(totalOilsGrams, 0, RoundingMode.HALF_UP).toInt(),
        cleansing = wClean.divide(totalOilsGrams, 0, RoundingMode.HALF_UP).toInt(),
        conditioning = wCond.divide(totalOilsGrams, 0, RoundingMode.HALF_UP).toInt(),
        bubbly = wBub.divide(totalOilsGrams, 0, RoundingMode.HALF_UP).toInt(),
        creamy = wCream.divide(totalOilsGrams, 0, RoundingMode.HALF_UP).toInt(),
      )
    } else {
      null
    }

    return SaponificationResult(
      rows = rows,
      totalOilsGrams = totalOilsGrams,
      totalBatchKg = totalBatchKg,
      finalAlkaliGrams = finalAlkaliGrams,
      waterGrams = waterGrams,
      quality = quality,
    )
  }

  fun calculateDensityConversion(
    chemical: ChemicalDensitySpec,
    rawInput: String,
    direction: ConversionDirection,
  ): DensityConversionResult {
    val value = parseDecimal(rawInput).coerceAtLeastZero()
    val density = chemical.density
    return when (direction) {
      ConversionDirection.KG_TO_L -> {
        val liters = value.divide(density, INTERNAL_SCALE, RoundingMode.HALF_UP)
        val ml = liters.multiply(DEC_1000)
        DensityConversionResult(
          mainValue = liters,
          subValue = ml,
          densityUsed = density,
          direction = direction,
        )
      }
      ConversionDirection.L_TO_KG -> {
        val kg = value.multiply(density)
        val grams = kg.multiply(DEC_1000)
        DensityConversionResult(
          mainValue = kg,
          subValue = grams,
          densityUsed = density,
          direction = direction,
        )
      }
    }
  }

  private fun BigDecimal.coerceAtLeastZero(): BigDecimal =
    if (this < BigDecimal.ZERO) BigDecimal.ZERO else this
}
