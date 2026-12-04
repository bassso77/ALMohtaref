package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.domain.SoapCalculator
import com.example.model.AppLanguage
import com.example.model.LiquidSoapInputs
import com.example.model.LiquidSoapResult
import com.example.model.MeasurementUnit
import com.example.model.NeutralizerType
import com.example.ui.SoapStrings
import com.example.ui.components.DecimalInputField
import com.example.ui.components.DropdownSelectorField
import com.example.ui.components.FormulaDataRow
import com.example.ui.components.FormulaTableContainer
import com.example.ui.components.SafetyNoteBanner
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusBadgePill

@Composable
fun LiquidSoapScreen(
  inputs: LiquidSoapInputs,
  result: LiquidSoapResult,
  language: AppLanguage,
  strings: SoapStrings,
  onUpdateInputs: ((LiquidSoapInputs) -> LiquidSoapInputs) -> Unit,
  onSelectNeutralizer: (NeutralizerType) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 14.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    SectionCard(
      title = strings.liquidCardTitle,
      icon = Icons.Rounded.WaterDrop,
      badgeText = strings.liquidPhBadge,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        DecimalInputField(
          label = strings.waterLitersLabel,
          value = inputs.waterLiters,
          onValueChange = { v -> onUpdateInputs { it.copy(waterLiters = v) } },
          testTag = "liquid_water_liters_input",
          modifier = Modifier.weight(1f),
        )
        DropdownSelectorField(
          label = strings.neutralizerTypeLabel,
          selectedLabel = if (inputs.neutralizerType == NeutralizerType.NAOH) {
            strings.neutralizerNaoh
          } else {
            strings.neutralizerTea
          },
          items = NeutralizerType.entries,
          itemLabel = { type ->
            if (type == NeutralizerType.NAOH) strings.neutralizerNaoh else strings.neutralizerTea
          },
          onSelect = onSelectNeutralizer,
          testTag = "liquid_neutralizer_dropdown",
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        DecimalInputField(
          label = strings.labsaConcLabel,
          value = inputs.labsaConc,
          onValueChange = { v -> onUpdateInputs { it.copy(labsaConc = v) } },
          testTag = "liquid_labsa_conc_input",
          modifier = Modifier.weight(1f),
        )
        DecimalInputField(
          label = if (inputs.neutralizerType == NeutralizerType.TEA) {
            strings.teaConcLabel
          } else {
            strings.naohConcLabel
          },
          value = inputs.neutConc,
          onValueChange = { v -> onUpdateInputs { it.copy(neutConc = v) } },
          testTag = "liquid_neut_conc_input",
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.perLiterSectionTitle,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        StatusBadgePill(text = strings.editableBadge, isGold = true)
      }

      Spacer(Modifier.height(10.dp))

      val additiveFields = listOf(
        Triple(strings.labsaPerLLabel, inputs.labsaPerL, "liquid_labsa_per_l_input") to
          { v: String -> onUpdateInputs { it.copy(labsaPerL = v) } },
        Triple(strings.slesPerLLabel, inputs.slesPerL, "liquid_sles_per_l_input") to
          { v: String -> onUpdateInputs { it.copy(slesPerL = v) } },
        Triple(strings.betainePerLLabel, inputs.betainePerL, "liquid_betaine_per_l_input") to
          { v: String -> onUpdateInputs { it.copy(betainePerL = v) } },
        Triple(strings.cdePerLLabel, inputs.cdePerL, "liquid_cde_per_l_input") to
          { v: String -> onUpdateInputs { it.copy(cdePerL = v) } },
        Triple(strings.glycerinPerLLabel, inputs.glycerinPerL, "liquid_glycerin_per_l_input") to
          { v: String -> onUpdateInputs { it.copy(glycerinPerL = v) } },
        Triple(strings.saltPerLLabel, inputs.saltPerL, "liquid_salt_per_l_input") to
          { v: String -> onUpdateInputs { it.copy(saltPerL = v) } },
        Triple(strings.perfumePerLLabel, inputs.perfumePerL, "liquid_perfume_per_l_input") to
          { v: String -> onUpdateInputs { it.copy(perfumePerL = v) } },
        Triple(strings.preservativePerLLabel, inputs.preservativePerL, "liquid_preservative_per_l_input") to
          { v: String -> onUpdateInputs { it.copy(preservativePerL = v) } },
      )

      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 560.dp) 4 else 2
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          additiveFields.chunked(columns).forEach { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              rowItems.forEach { (meta, setter) ->
                DecimalInputField(
                  label = meta.first,
                  value = meta.second,
                  onValueChange = setter,
                  testTag = meta.third,
                  modifier = Modifier.weight(1f),
                )
              }
              repeat(columns - rowItems.size) {
                Spacer(Modifier.weight(1f))
              }
            }
          }
        }
      }
    }

    SectionCard(
      title = strings.liquidTableTitle,
      icon = Icons.Rounded.TableChart,
      badgeText = "${strings.totalBatchBadge}: ${SoapCalculator.format(result.totalBatchKg, 3)} ${strings.kgUnit}",
    ) {
      val weights = listOf(1.65f, 0.95f, 1.0f, 0.95f)
      FormulaTableContainer(
        headers = listOf(
          strings.colMaterial,
          strings.colPerLiter,
          strings.colActualGrams,
          strings.colAltUnit,
        ),
        columnWeights = weights,
      ) {
        result.rows.forEachIndexed { idx, row ->
          val altUnitStr = if (row.unit == MeasurementUnit.LITER) strings.literUnit else strings.kgUnit
          FormulaDataRow(
            cells = listOf(
              row.displayName(language),
              "${SoapCalculator.format(row.perLiterGrams, 2)} ${strings.gramsUnit}",
              "${SoapCalculator.format(row.actualGrams, 2)} ${strings.gramsUnit}",
              "${SoapCalculator.format(row.altValue, 3)} $altUnitStr",
            ),
            columnWeights = weights,
            isEven = idx % 2 == 1,
            isWater = row.isWater,
            isHighlight = row.isHighlight,
          )
        }
      }

      Spacer(Modifier.height(12.dp))

      SafetyNoteBanner(
        title = strings.liquidSafetyTitle,
        body = strings.liquidSafetyBody,
      )
    }

    Spacer(Modifier.height(6.dp))
  }
}
