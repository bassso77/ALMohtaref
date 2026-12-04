package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.SoapCalculator
import com.example.model.AppLanguage
import com.example.model.ChemicalDensitySpec
import com.example.model.ConversionDirection
import com.example.model.DensityConversionResult
import com.example.model.SoapCatalog
import com.example.ui.SoapStrings
import com.example.ui.components.DecimalInputField
import com.example.ui.components.DropdownSelectorField
import com.example.ui.components.FormulaDataRow
import com.example.ui.components.FormulaTableContainer
import com.example.ui.components.SectionCard
import com.example.ui.theme.LocalSoapLabColors
import com.example.ui.theme.NumericTextStyle

@Composable
fun DensityConverterScreen(
  selectedChemical: ChemicalDensitySpec,
  direction: ConversionDirection,
  inputValue: String,
  result: DensityConversionResult,
  language: AppLanguage,
  strings: SoapStrings,
  onSelectChemical: (ChemicalDensitySpec) -> Unit,
  onSelectDirection: (ConversionDirection) -> Unit,
  onSwapDirection: () -> Unit,
  onInputValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val labColors = LocalSoapLabColors.current
  val isKgToL = direction == ConversionDirection.KG_TO_L

  Column(
    modifier = modifier
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 14.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    SectionCard(
      title = strings.converterTitle,
      icon = Icons.Rounded.Balance,
      badgeText = strings.specificGravityBadge,
    ) {
      DropdownSelectorField(
        label = strings.selectMaterialLabel,
        selectedLabel = "${selectedChemical.displayName(language)} (${strings.densityLabel}: ${SoapCalculator.format(selectedChemical.density, 3)})",
        items = SoapCatalog.chemicalDensities,
        itemLabel = { chem ->
          "${chem.displayName(language)} (${strings.densityLabel}: ${SoapCalculator.format(chem.density, 3)})"
        },
        onSelect = onSelectChemical,
        testTag = "converter_chemical_dropdown",
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        DropdownSelectorField(
          label = strings.directionLabel,
          selectedLabel = if (isKgToL) strings.dirKgToL else strings.dirLToKg,
          items = ConversionDirection.entries,
          itemLabel = { dir ->
            if (dir == ConversionDirection.KG_TO_L) strings.dirKgToL else strings.dirLToKg
          },
          onSelect = onSelectDirection,
          testTag = "converter_direction_dropdown",
          modifier = Modifier.weight(1f),
        )
        FilledTonalIconButton(
          onClick = onSwapDirection,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .padding(bottom = 2.dp)
            .testTag("converter_swap_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.SwapVert,
            contentDescription = strings.swapDirectionDesc,
          )
        }
      }

      Spacer(Modifier.height(12.dp))

      DecimalInputField(
        label = if (isKgToL) strings.enterKgLabel else strings.enterLLabel,
        value = inputValue,
        onValueChange = onInputValueChange,
        testTag = "converter_value_input",
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(Modifier.height(18.dp))

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = labColors.waterRowBg,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          val titlePrefix = if (isKgToL) strings.equivalentVolTitle else strings.equivalentWeightTitle
          Text(
            text = "$titlePrefix (${strings.densityLabel} ${SoapCalculator.format(result.densityUsed, 3)})",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(8.dp))
          val mainUnit = if (isKgToL) strings.literUnit else strings.kgUnit
          val subUnit = if (isKgToL) strings.mlUnit else strings.gramsUnit
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
              text = "${SoapCalculator.format(result.mainValue, 4)} $mainUnit",
              style = NumericTextStyle.copy(
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              ),
              modifier = Modifier.testTag("converter_main_result"),
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "(${SoapCalculator.format(result.subValue, 1)} $subUnit)",
              style = NumericTextStyle.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary,
              ),
              modifier = Modifier.testTag("converter_sub_result"),
            )
          }
        }
      }
    }

    SectionCard(
      title = strings.specificGravityBadge,
      icon = Icons.Rounded.Balance,
    ) {
      val weights = listOf(2.2f, 1f)
      FormulaTableContainer(
        headers = listOf(strings.colMaterial, strings.densityLabel),
        columnWeights = weights,
      ) {
        SoapCatalog.chemicalDensities.forEachIndexed { idx, chem ->
          FormulaDataRow(
            cells = listOf(
              chem.displayName(language),
              SoapCalculator.format(chem.density, 3),
            ),
            columnWeights = weights,
            isEven = idx % 2 == 1,
            isHighlight = chem.id == selectedChemical.id,
          )
        }
      }
    }

    Spacer(Modifier.height(6.dp))
  }
}
