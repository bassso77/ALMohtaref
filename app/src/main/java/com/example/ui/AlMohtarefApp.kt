package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppLanguage
import com.example.model.CalculatorTab
import com.example.ui.components.ApothecaryTopHeader
import com.example.ui.screens.DensityConverterScreen
import com.example.ui.screens.LiquidSoapScreen
import com.example.ui.screens.SaponificationScreen
import com.example.ui.state.SoapUiState
import com.example.ui.state.SoapViewModel
import kotlinx.coroutines.launch

private data class NavDestinationItem(
  val tab: CalculatorTab,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@Composable
fun AlMohtarefApp(
  viewModel: SoapViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val strings = remember(uiState.language) { SoapStrings.get(uiState.language) }
  val layoutDirection = if (uiState.language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  @Suppress("DEPRECATION")
  val clipboardManager = LocalClipboardManager.current

  val destinations = remember(strings) {
    listOf(
      NavDestinationItem(
        tab = CalculatorTab.LIQUID,
        label = strings.tabLiquid,
        selectedIcon = Icons.Rounded.WaterDrop,
        unselectedIcon = Icons.Outlined.WaterDrop,
        testTag = "nav_tab_liquid",
      ),
      NavDestinationItem(
        tab = CalculatorTab.SOLID,
        label = strings.tabSolid,
        selectedIcon = Icons.Rounded.Spa,
        unselectedIcon = Icons.Outlined.Spa,
        testTag = "nav_tab_solid",
      ),
      NavDestinationItem(
        tab = CalculatorTab.PASTE,
        label = strings.tabPaste,
        selectedIcon = Icons.Rounded.LocalDrink,
        unselectedIcon = Icons.Outlined.LocalDrink,
        testTag = "nav_tab_paste",
      ),
      NavDestinationItem(
        tab = CalculatorTab.CONVERTER,
        label = strings.tabConverter,
        selectedIcon = Icons.Rounded.Balance,
        unselectedIcon = Icons.Outlined.Balance,
        testTag = "nav_tab_converter",
      ),
    )
  }

  CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavRail = maxWidth >= 600.dp

      Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          ApothecaryTopHeader(
            strings = strings,
            onToggleLanguage = viewModel::toggleLanguage,
            onCopyRecipe = {
              val summary = viewModel.buildActiveRecipeSummary()
              clipboardManager.setText(AnnotatedString(summary))
              coroutineScope.launch {
                snackbarHostState.showSnackbar(strings.copiedRecipeToast)
              }
            },
            onResetDefaults = viewModel::resetActiveTabDefaults,
          )
        },
        bottomBar = {
          if (!useNavRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 4.dp,
              windowInsets = WindowInsets.navigationBars,
            ) {
              destinations.forEach { dest ->
                val selected = uiState.activeTab == dest.tab
                NavigationBarItem(
                  selected = selected,
                  onClick = { viewModel.selectTab(dest.tab) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.label,
                    )
                  },
                  label = {
                    Text(
                      text = dest.label,
                      style = MaterialTheme.typography.labelSmall,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          if (useNavRail) {
            NavigationRail(
              containerColor = MaterialTheme.colorScheme.surface,
              modifier = Modifier
                .fillMaxHeight()
                .windowInsetsPadding(WindowInsets.navigationBars),
            ) {
              destinations.forEach { dest ->
                val selected = uiState.activeTab == dest.tab
                NavigationRailItem(
                  selected = selected,
                  onClick = { viewModel.selectTab(dest.tab) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.label,
                    )
                  },
                  label = {
                    Text(
                      text = dest.label,
                      style = MaterialTheme.typography.labelSmall,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                  colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }

          Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 860.dp),
            ) {
              ActiveCalculatorContent(
                uiState = uiState,
                strings = strings,
                viewModel = viewModel,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ActiveCalculatorContent(
  uiState: SoapUiState,
  strings: SoapStrings,
  viewModel: SoapViewModel,
) {
  Crossfade(
    targetState = uiState.activeTab,
    animationSpec = tween(durationMillis = 200),
    label = "tabCrossfade",
  ) { tab ->
    when (tab) {
      CalculatorTab.LIQUID -> LiquidSoapScreen(
        inputs = uiState.liquidInputs,
        result = uiState.liquidResult,
        language = uiState.language,
        strings = strings,
        onUpdateInputs = viewModel::updateLiquidInputs,
        onSelectNeutralizer = viewModel::selectNeutralizer,
      )
      CalculatorTab.SOLID -> SaponificationScreen(
        isSolidBar = true,
        inputs = uiState.solidInputs,
        selectedOilId = uiState.solidSelectedOilId,
        oilWeightInput = uiState.solidOilWeightInput,
        result = uiState.solidResult,
        language = uiState.language,
        strings = strings,
        onUpdateParams = viewModel::updateSolidParams,
        onSelectOil = viewModel::selectSolidOil,
        onOilWeightChange = viewModel::updateSolidOilWeightInput,
        onAddOil = viewModel::addSolidOil,
        onRemoveOil = viewModel::removeSolidOil,
      )
      CalculatorTab.PASTE -> SaponificationScreen(
        isSolidBar = false,
        inputs = uiState.pasteInputs,
        selectedOilId = uiState.pasteSelectedOilId,
        oilWeightInput = uiState.pasteOilWeightInput,
        result = uiState.pasteResult,
        language = uiState.language,
        strings = strings,
        onUpdateParams = viewModel::updatePasteParams,
        onSelectOil = viewModel::selectPasteOil,
        onOilWeightChange = viewModel::updatePasteOilWeightInput,
        onAddOil = viewModel::addPasteOil,
        onRemoveOil = viewModel::removePasteOil,
      )
      CalculatorTab.CONVERTER -> DensityConverterScreen(
        selectedChemical = uiState.selectedChemical,
        direction = uiState.conversionDirection,
        inputValue = uiState.converterInput,
        result = uiState.conversionResult,
        language = uiState.language,
        strings = strings,
        onSelectChemical = viewModel::selectChemical,
        onSelectDirection = viewModel::setConversionDirection,
        onSwapDirection = viewModel::swapConversionDirection,
        onInputValueChange = viewModel::updateConverterInput,
      )
    }
  }
}
