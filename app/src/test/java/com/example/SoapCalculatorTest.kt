package com.example

import com.example.domain.SoapCalculator
import com.example.model.AppLanguage
import com.example.model.ConversionDirection
import com.example.model.LiquidSoapInputs
import com.example.model.NeutralizerType
import com.example.model.SaponificationInputs
import com.example.model.SoapCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.math.BigDecimal

class SoapCalculatorTest {

  @Test
  fun liquidSoapDefaultNaohCalculationMatchesFormula() {
    val result = SoapCalculator.calculateLiquidSoap(LiquidSoapInputs())
    // Water 1000 + NaOH (100 * 0.96 * 0.125 / 0.98 = 12.244898) + 100 + 60 + 25 + 15 + 10 + 14 + 3 + 1 = 1240.244898 g -> 1.240 kg
    val neutRow = result.rows.first { it.id == "neutralizer" }
    assertEquals("12.24", SoapCalculator.format(neutRow.actualGrams, 2))
    assertEquals("1.240", SoapCalculator.format(result.totalBatchKg, 3))
  }

  @Test
  fun liquidSoapTeaNeutralizerCalculationMatchesFormula() {
    val result = SoapCalculator.calculateLiquidSoap(
      LiquidSoapInputs(
        waterLiters = "2",
        neutralizerType = NeutralizerType.TEA,
        neutConc = "99",
      )
    )
    // perL = 100 * 0.96 * 0.460 / 0.99 = 44.60606..., x2L = 89.21 g
    val neutRow = result.rows.first { it.id == "neutralizer" }
    assertEquals("44.61", SoapCalculator.format(neutRow.perLiterGrams, 2))
    assertEquals("89.21", SoapCalculator.format(neutRow.actualGrams, 2))
  }

  @Test
  fun solidBarSaponificationCalculatesLyeWaterAndQuality() {
    val inputs = SaponificationInputs(
      purity = "99",
      superfat = "5",
      waterRatio = "2.2",
      oils = SoapCatalog.defaultSolidOils,
    )
    val result = SoapCalculator.calculateSaponification(inputs, isSolidBar = true, language = AppLanguage.EN)
    // Pure NaOH = 500*0.135 + 250*0.183 + 250*0.142 = 67.5 + 45.75 + 35.5 = 148.75
    // Superfat 5% -> 148.75 * 0.95 = 141.3125
    // Purity 99% -> 141.3125 / 0.99 = 142.7398989... -> 142.74 g
    // Water = 142.7398989 * 2.2 = 314.02777... -> 314.03 g
    assertEquals("142.74", SoapCalculator.format(result.finalAlkaliGrams, 2))
    assertEquals("314.03", SoapCalculator.format(result.waterGrams, 2))
    val quality = result.quality
    assertNotNull(quality)
    // Hardness: (500*17 + 250*79 + 250*50)/1000 = (8500 + 19750 + 12500)/1000 = 40.75 -> 41
    assertEquals(41, quality!!.hardness)
  }

  @Test
  fun pasteSoapKohSaponificationCompensatesPurity() {
    val inputs = SaponificationInputs(
      purity = "90",
      superfat = "3",
      waterRatio = "3.0",
      oils = SoapCatalog.defaultPasteOils,
    )
    val result = SoapCalculator.calculateSaponification(inputs, isSolidBar = false, language = AppLanguage.AR)
    // Pure KOH = 800*0.190 + 200*0.257 = 152 + 51.4 = 203.4
    // Superfat 3% -> 203.4 * 0.97 = 197.298
    // Purity 90% -> 197.298 / 0.90 = 219.22 g
    assertEquals("219.22", SoapCalculator.format(result.finalAlkaliGrams, 2))
    assertEquals("657.66", SoapCalculator.format(result.waterGrams, 2))
  }

  @Test
  fun densityConverterBidirectionalAndArabicNumerals() {
    val labsa = SoapCatalog.chemicalDensities.first { it.id == "labsa" }
    val kgToL = SoapCalculator.calculateDensityConversion(labsa, "١٫٠٥", ConversionDirection.KG_TO_L)
    assertEquals("1.0000", SoapCalculator.format(kgToL.mainValue, 4))
    assertEquals("1000.0", SoapCalculator.format(kgToL.subValue, 1))

    val lToKg = SoapCalculator.calculateDensityConversion(labsa, "2", ConversionDirection.L_TO_KG)
    assertEquals("2.1000", SoapCalculator.format(lToKg.mainValue, 4))
    assertEquals(BigDecimal("2100.000").setScale(1), lToKg.subValue.setScale(1))
  }
}
