package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.SoapStrings
import com.example.ui.theme.LocalSoapLabColors
import com.example.ui.theme.NumericTextStyle

@Composable
fun ApothecaryTopHeader(
  strings: SoapStrings,
  onToggleLanguage: () -> Unit,
  onCopyRecipe: () -> Unit,
  onResetDefaults: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val labColors = LocalSoapLabColors.current
  val gradientBrush = Brush.linearGradient(
    colors = listOf(labColors.headerGradientStart, labColors.headerGradientEnd)
  )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
    shadowElevation = 6.dp,
    color = Color.Transparent,
  ) {
    Box(
      modifier = Modifier
        .background(gradientBrush)
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(RoundedCornerShape(13.dp))
              .background(Color.White.copy(alpha = 0.14f))
              .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Science,
              contentDescription = null,
              tint = Color(0xFFFFE082),
              modifier = Modifier.size(24.dp),
            )
          }
          Spacer(Modifier.width(12.dp))
          Column {
            Text(
              text = strings.brandTitle,
              style = MaterialTheme.typography.titleLarge,
              color = labColors.headerContent,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = strings.brandSubtitle,
              style = MaterialTheme.typography.bodySmall,
              color = labColors.headerSubtle,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          IconButton(
            onClick = onCopyRecipe,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("copy_recipe_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = strings.copyRecipeTooltip,
              tint = labColors.headerContent,
            )
          }
          IconButton(
            onClick = onResetDefaults,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("reset_defaults_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.RestartAlt,
              contentDescription = strings.resetTooltip,
              tint = labColors.headerContent,
            )
          }
          Surface(
            onClick = onToggleLanguage,
            shape = RoundedCornerShape(10.dp),
            color = Color.White.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("language_toggle_button"),
          ) {
            Box(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = strings.langToggleLabel,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun SectionCard(
  title: String,
  icon: ImageVector,
  badgeText: String? = null,
  goldBadge: Boolean = false,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  val labColors = LocalSoapLabColors.current
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    shadowElevation = 2.dp,
    border = BorderStroke(1.dp, labColors.cardBorder),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        if (badgeText != null) {
          Spacer(Modifier.width(8.dp))
          StatusBadgePill(text = badgeText, isGold = goldBadge)
        }
      }
      Spacer(Modifier.height(10.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
      Spacer(Modifier.height(14.dp))
      content()
    }
  }
}

@Composable
fun StatusBadgePill(
  text: String,
  isGold: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val labColors = LocalSoapLabColors.current
  val bg = if (isGold) labColors.goldBadgeBg else MaterialTheme.colorScheme.primaryContainer
  val fg = if (isGold) labColors.goldBadgeText else MaterialTheme.colorScheme.onPrimaryContainer
  val border = if (isGold) BorderStroke(1.dp, labColors.goldBorder) else null

  Surface(
    modifier = modifier,
    shape = CircleShape,
    color = bg,
    border = border,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun DecimalInputField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val labColors = LocalSoapLabColors.current
  Column(modifier = modifier) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(bottom = 5.dp),
    )
    OutlinedTextField(
      value = value,
      onValueChange = onValueChange,
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
      textStyle = NumericTextStyle.copy(
        fontSize = MaterialTheme.typography.bodyLarge.fontSize,
        color = MaterialTheme.colorScheme.onSurface,
      ),
      shape = RoundedCornerShape(12.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = labColors.inputBackground,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = labColors.cardBorder,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .testTag(testTag),
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> DropdownSelectorField(
  label: String,
  selectedLabel: String,
  items: List<T>,
  itemLabel: (T) -> String,
  onSelect: (T) -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val labColors = LocalSoapLabColors.current
  var expanded by remember { mutableStateOf(false) }

  Column(modifier = modifier) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(bottom = 5.dp),
    )
    ExposedDropdownMenuBox(
      expanded = expanded,
      onExpandedChange = { expanded = !expanded },
    ) {
      OutlinedTextField(
        value = selectedLabel,
        onValueChange = {},
        readOnly = true,
        singleLine = true,
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        shape = RoundedCornerShape(12.dp),
        textStyle = MaterialTheme.typography.bodyMedium.copy(
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
        ),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = labColors.inputBackground,
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = labColors.cardBorder,
        ),
        modifier = Modifier
          .menuAnchor(MenuAnchorType.PrimaryNotEditable)
          .fillMaxWidth()
          .testTag(testTag),
      )

      ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
      ) {
        items.forEach { item ->
          DropdownMenuItem(
            text = {
              Text(
                text = itemLabel(item),
                style = MaterialTheme.typography.bodyMedium,
              )
            },
            onClick = {
              onSelect(item)
              expanded = false
            },
          )
        }
      }
    }
  }
}

@Composable
fun FormulaTableContainer(
  headers: List<String>,
  columnWeights: List<Float>,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  val labColors = LocalSoapLabColors.current
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, labColors.cardBorder),
    color = MaterialTheme.colorScheme.surface,
  ) {
    Column {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.primary)
          .padding(horizontal = 10.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        headers.forEachIndexed { idx, header ->
          Text(
            text = header,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
              .weight(columnWeights[idx])
              .padding(horizontal = 4.dp),
          )
        }
      }
      content()
    }
  }
}

@Composable
fun FormulaDataRow(
  cells: List<String>,
  columnWeights: List<Float>,
  isEven: Boolean,
  isWater: Boolean = false,
  isHighlight: Boolean = false,
  isTotal: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val labColors = LocalSoapLabColors.current
  val rowBg by animateColorAsState(
    targetValue = when {
      isTotal -> labColors.totalRowBg
      isWater -> labColors.waterRowBg
      isHighlight -> labColors.highlightRowBg
      isEven -> labColors.subtleRowBg
      else -> MaterialTheme.colorScheme.surface
    },
    label = "rowBg",
  )
  val textColor = when {
    isTotal -> MaterialTheme.colorScheme.primary
    isWater -> labColors.waterRowText
    isHighlight -> labColors.highlightRowText
    else -> MaterialTheme.colorScheme.onSurface
  }

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(rowBg)
        .padding(horizontal = 10.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      cells.forEachIndexed { idx, value ->
        val isNumericCol = idx > 0
        if (isNumericCol) {
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
              text = value,
              style = NumericTextStyle.copy(
                fontSize = MaterialTheme.typography.bodySmall.fontSize,
                fontWeight = if (isTotal || isWater || isHighlight) FontWeight.Bold else FontWeight.SemiBold,
              ),
              color = textColor,
              modifier = Modifier
                .weight(columnWeights[idx])
                .padding(horizontal = 4.dp),
            )
          }
        } else {
          Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
              fontWeight = if (isTotal || isWater || isHighlight) FontWeight.Bold else FontWeight.Medium,
            ),
            color = textColor,
            modifier = Modifier
              .weight(columnWeights[idx])
              .padding(horizontal = 4.dp),
          )
        }
      }
    }
    if (!isTotal) {
      HorizontalDivider(color = labColors.cardBorder, thickness = 0.75.dp)
    }
  }
}

@Composable
fun SafetyNoteBanner(
  title: String,
  body: String,
  modifier: Modifier = Modifier,
) {
  val labColors = LocalSoapLabColors.current
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    color = labColors.alertBg,
    border = BorderStroke(1.dp, labColors.goldBorder),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Box(
        modifier = Modifier
          .width(4.dp)
          .height(48.dp)
          .clip(CircleShape)
          .background(labColors.alertBorder)
      )
      Spacer(Modifier.width(10.dp))
      Icon(
        imageVector = Icons.Rounded.Info,
        contentDescription = null,
        tint = labColors.alertBorder,
        modifier = Modifier
          .size(20.dp)
          .padding(top = 2.dp),
      )
      Spacer(Modifier.width(8.dp))
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          color = labColors.alertText,
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = body,
          style = MaterialTheme.typography.bodySmall,
          color = labColors.alertText,
        )
      }
    }
  }
}

@Composable
fun OilItemCard(
  oilName: String,
  weightInfo: String,
  deleteLabel: String,
  onDelete: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val labColors = LocalSoapLabColors.current
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    color = labColors.subtleRowBg,
    border = BorderStroke(1.dp, labColors.cardBorder),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = oilName,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = weightInfo,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(Modifier.width(8.dp))
      FilledTonalButton(
        onClick = onDelete,
        shape = RoundedCornerShape(10.dp),
        colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
          containerColor = MaterialTheme.colorScheme.errorContainer,
          contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag(testTag),
      ) {
        Icon(
          imageVector = Icons.Rounded.DeleteOutline,
          contentDescription = deleteLabel,
          modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(text = deleteLabel, style = MaterialTheme.typography.labelMedium)
      }
    }
  }
}
