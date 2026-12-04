package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.SoapCalculator
import com.example.model.AppLanguage
import com.example.model.SaponificationInputs
import com.example.model.SaponificationResult
import com.example.model.SoapCatalog
import com.example.model.SoapQualityMetrics
import com.example.ui.SoapStrings
import com.example.ui.components.DecimalInputField
import com.example.ui.components.DropdownSelectorField
import com.example.ui.components.FormulaDataRow
import com.example.ui.components.FormulaTableContainer
import com.example.ui.components.OilItemCard
import com.example.ui.components.SafetyNoteBanner
import com.example.ui.components.SectionCard
import com.example.ui.theme.LocalSoapLabColors
import com.example.ui.theme.NumericTextStyle
import java.math.BigDecimal
import java.math.RoundingMode

@Composable
fun SaponificationScreen(
  isSolidBar: Boolean,
  inputs: SaponificationInputs,
  selectedOilId: String,
  oilWeightInput: String,
  result: SaponificationResult,
  language: AppLanguage,
  strings: SoapStrings,
  onUpdateParams: (String, String, String) -> Unit,
  onSelectOil: (String) -> Unit,
  onOilWeightChange: (String) -> Unit,
  onAddOil: () -> Unit,
  onRemoveOil: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val prefix = if (isSolidBar) "solid" else "paste"
  val labColors = LocalSoapLabColors.current
  val selectedOil = SoapCatalog.findOil(selectedOilId) ?: SoapCatalog.oils.first()

  Column(
    modifier = modifier
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 14.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    SectionCard(
      title = if (isSolidBar) strings.solidCardTitle else strings.pasteCardTitle,
      icon = if (isSolidBar) Icons.Rounded.Spa else Icons.Rounded.LocalDrink,
      badgeText = if (isSolidBar) strings.solidSapBadge else strings.pasteKohBadge,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        DecimalInputField(
          label = if (isSolidBar) strings.naohPurityLabel else strings.kohPurityLabel,
          value = inputs.purity,
          onValueChange = { onUpdateParams(it, inputs.superfat, inputs.waterRatio) },
          testTag = "${prefix}_purity_input",
          modifier = Modifier.weight(1f),
        )
        DecimalInputField(
          label = strings.superfatLabel,
          value = inputs.superfat,
          onValueChange = { onUpdateParams(inputs.purity, it, inputs.waterRatio) },
          testTag = "${prefix}_superfat_input",
          modifier = Modifier.weight(1f),
        )
        DecimalInputField(
          label = if (isSolidBar) strings.waterRatioLabel else strings.pasteWaterRatioLabel,
          value = inputs.waterRatio,
          onValueChange = { onUpdateParams(inputs.purity, inputs.superfat, it) },
          testTag = "${prefix}_water_ratio_input",
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(Modifier.height(16.dp))

      Text(
        text = if (isSolidBar) strings.addOilsTitle else strings.addPasteOilsTitle,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(Modifier.height(8.dp))

      DropdownSelectorField(
        label = strings.selectOilLabel,
        selectedLabel = selectedOil.displayName(language),
        items = SoapCatalog.oils,
        itemLabel = { it.displayName(language) },
        onSelect = { onSelectOil(it.id) },
        testTag = "${prefix}_oil_dropdown",
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        DecimalInputField(
          label = strings.weightGramsLabel,
          value = oilWeightInput,
          onValueChange = onOilWeightChange,
          testTag = "${prefix}_oil_weight_input",
          modifier = Modifier.weight(1f),
        )
        Button(
          onClick = onAddOil,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
          modifier = Modifier
            .height(54.dp)
            .minimumInteractiveComponentSize()
            .testTag("${prefix}_add_oil_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            text = strings.addOilButton,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      Spacer(Modifier.height(14.dp))

      if (inputs.oils.isEmpty()) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = labColors.subtleRowBg,
          border = BorderStroke(1.dp, labColors.cardBorder),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(
              imageVector = Icons.Rounded.WaterDrop,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(28.dp),
            )
            Spacer(Modifier.height(6.dp))
            Text(
              text = strings.emptyOilsHint,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          inputs.oils.forEachIndexed { idx, entry ->
            val oil = SoapCatalog.findOil(entry.oilId)
            val pct = if (result.totalOilsGrams > BigDecimal.ZERO) {
              entry.weightGrams.multiply(BigDecimal("100"))
                .divide(result.totalOilsGrams, 1, RoundingMode.HALF_UP)
            } else {
              BigDecimal.ZERO
            }
            val weightKg = entry.weightGrams.divide(BigDecimal("1000"), 3, RoundingMode.HALF_UP)
            val infoText =
              "${strings.weightPrefix}: ${SoapCalculator.format(entry.weightGrams, 2)} ${strings.gramsUnit} " +
                "(${SoapCalculator.format(weightKg, 3)} ${strings.kgUnit}) | " +
                "${strings.ratioPrefix}: ${SoapCalculator.format(pct, 1)}%"

            OilItemCard(
              oilName = oil?.displayName(language) ?: entry.oilId,
              weightInfo = infoText,
              deleteLabel = strings.deleteOilButton,
              onDelete = { onRemoveOil(idx) },
              testTag = "${prefix}_remove_oil_${idx}",
            )
          }
        }
      }
    }

    SectionCard(
      title = if (isSolidBar) strings.solidTableTitle else strings.pasteTableTitle,
      icon = Icons.Rounded.TableChart,
      badgeText = if (isSolidBar) strings.solidQualityBadge else strings.precisionBadge,
      goldBadge = isSolidBar,
    ) {
      val weights = listOf(1.5f, 0.9f, 1.25f, 0.95f)
      FormulaTableContainer(
        headers = listOf(
          strings.colIngredient,
          strings.colActual,
          strings.colKgLiter,
          strings.colVs1LWater,
        ),
        columnWeights = weights,
      ) {
        result.rows.forEachIndexed { idx, row ->
          val perLiterLabel = if (row.isWater) {
            "1000.00 ${strings.gramsUnit} (1 ${strings.literUnit})"
          } else {
            "${SoapCalculator.format(row.perLiterWaterGrams, 2)} ${strings.gramsUnit}"
          }
          FormulaDataRow(
            cells = listOf(
              row.displayName(language),
              "${SoapCalculator.format(row.actualGrams, 2)} ${strings.gramsUnit}",
              row.primaryAltLabel,
              perLiterLabel,
            ),
            columnWeights = weights,
            isEven = idx % 2 == 1,
            isWater = row.isWater,
            isHighlight = row.isHighlight,
            isTotal = row.isTotal,
          )
        }
      }

      if (!isSolidBar) {
        Spacer(Modifier.height(12.dp))
        SafetyNoteBanner(
          title = strings.pasteNoteTitle,
          body = strings.pasteNoteBody,
        )
      }
    }

    if (isSolidBar) {
      SoapQualityCard(
        quality = result.quality,
        strings = strings,
      )
    }

    Spacer(Modifier.height(6.dp))
  }
}

@Composable
private fun SoapQualityCard(
  quality: SoapQualityMetrics?,
  strings: SoapStrings,
) {
  SectionCard(
    title = strings.qualityMetricsTitle,
    icon = Icons.Rounded.Analytics,
    badgeText = strings.solidQualityBadge,
  ) {
    if (quality == null) {
      Text(
        text = strings.qualityEmptyHint,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    } else {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        QualityMetricBar(
          label = strings.metricHardness,
          value = quality.hardness,
          idealRange = "${strings.idealPrefix}: 29–54",
          isInIdealRange = quality.hardness in 29..54,
        )
        QualityMetricBar(
          label = strings.metricCleansing,
          value = quality.cleansing,
          idealRange = "${strings.idealPrefix}: 12–22",
          isInIdealRange = quality.cleansing in 12..22,
        )
        QualityMetricBar(
          label = strings.metricConditioning,
          value = quality.conditioning,
          idealRange = "${strings.idealPrefix}: 44–69",
          isInIdealRange = quality.conditioning in 44..69,
        )
        QualityMetricBar(
          label = strings.metricBubbly,
          value = quality.bubbly,
          idealRange = "${strings.idealPrefix}: 14–46",
          isInIdealRange = quality.bubbly in 14..46,
        )
        QualityMetricBar(
          label = strings.metricCreamy,
          value = quality.creamy,
          idealRange = "${strings.idealPrefix}: 16–48",
          isInIdealRange = quality.creamy in 16..48,
        )
      }
    }
  }
}

@Composable
private fun QualityMetricBar(
  label: String,
  value: Int,
  idealRange: String,
  isInIdealRange: Boolean,
) {
  val progress by animateFloatAsState(
    targetValue = (value.coerceIn(0, 100) / 100f),
    animationSpec = tween(durationMillis = 320),
    label = "metricProgress",
  )
  val barColor = if (isInIdealRange) {
    MaterialTheme.colorScheme.primary
  } else {
    MaterialTheme.colorScheme.tertiary
  }

  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface,
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = idealRange,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = value.toString(),
          style = NumericTextStyle.copy(
            fontSize = MaterialTheme.typography.titleSmall.fontSize,
            color = barColor,
          ),
        )
      }
    }
    Spacer(Modifier.height(5.dp))
    LinearProgressIndicator(
      progress = { progress },
      modifier = Modifier
        .fillMaxWidth()
        .height(8.dp)
        .clip(RoundedCornerShape(4.dp)),
      color = barColor,
      trackColor = MaterialTheme.colorScheme.surfaceVariant,
      strokeCap = StrokeCap.Round,
    )
  }
}
