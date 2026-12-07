package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pdf.NdtPdfPrinter
import com.example.ui.components.AcceptanceCodeBar
import com.example.ui.components.ActiveMethodsSequenceBar
import com.example.ui.components.NdtTopHeader
import com.example.ui.screens.DefectsAndEvalTab
import com.example.ui.screens.ParamsAndDiagramTab
import com.example.ui.screens.ProjectDataTab
import com.example.ui.screens.ReportPreviewTab
import com.example.ui.theme.NdtInspectorTheme
import com.example.viewmodel.NdtViewModel
import com.example.viewmodel.WorkspaceTab

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NdtInspectorTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    NdtInspectorApp()
                }
            }
        }
    }
}

private data class NavItem(
    val tab: WorkspaceTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val NAV_ITEMS = listOf(
    NavItem(WorkspaceTab.PROJECT, Icons.Filled.Engineering, Icons.Outlined.Engineering),
    NavItem(WorkspaceTab.PARAMS_DIAGRAM, Icons.Filled.Tune, Icons.Outlined.Tune),
    NavItem(WorkspaceTab.DEFECTS_EVAL, Icons.Filled.Assessment, Icons.Outlined.Assessment),
    NavItem(WorkspaceTab.REPORT_PREVIEW, Icons.Filled.Description, Icons.Outlined.Description),
)

@Composable
fun NdtInspectorApp(
    viewModel: NdtViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    val onBatchPdf: () -> Unit = {
        viewModel.showToast("جاري تجهيز ${uiState.activeSequence.size} تقارير للطباعة بصيغة PDF...")
        NdtPdfPrinter.printReport(context, uiState, batchAllActive = true)
    }

    val onSinglePdf: () -> Unit = {
        NdtPdfPrinter.printReport(context, uiState, batchAllActive = false)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = uiState.selectedTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.tab.titleAr,
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.tab.titleAr,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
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
                if (isExpanded) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = uiState.selectedTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                modifier = Modifier.testTag("rail_${item.tab.name.lowercase()}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.tab.titleAr,
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.tab.titleAr,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    NdtTopHeader(onBatchPdfClick = onBatchPdf)

                    AcceptanceCodeBar(
                        selectedCode = uiState.selectedCode,
                        onSelectCode = viewModel::selectCode,
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 1040.dp)
                                .padding(bottom = 24.dp),
                        ) {
                            ActiveMethodsSequenceBar(
                                activeSequence = uiState.activeSequence,
                                removedSequence = uiState.removedSequence,
                                activeMethod = uiState.activeMethod,
                                methodStatusProvider = uiState::methodStatus,
                                onSelectMethod = viewModel::switchMethod,
                                onRemoveMethod = viewModel::removeMethodFromSequence,
                                onRestoreMethod = viewModel::restoreMethodToSequence,
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                            ) {
                                when (uiState.selectedTab) {
                                    WorkspaceTab.PROJECT -> ProjectDataTab(
                                        projectData = uiState.projectData,
                                        onUpdate = viewModel::updateProjectData,
                                    )

                                    WorkspaceTab.PARAMS_DIAGRAM -> ParamsAndDiagramTab(
                                        methodState = uiState.activeMethodState,
                                        thicknessMm = uiState.thicknessMm,
                                        selectedCode = uiState.selectedCode,
                                        onUpdateVt = viewModel::updateVtParams,
                                        onUpdatePt = viewModel::updatePtParams,
                                        onUpdateMt = viewModel::updateMtParams,
                                        onUpdateUt = viewModel::updateUtParams,
                                        onUpdateRt = viewModel::updateRtParams,
                                    )

                                    WorkspaceTab.DEFECTS_EVAL -> DefectsAndEvalTab(
                                        methodState = uiState.activeMethodState,
                                        selectedCode = uiState.selectedCode,
                                        thicknessMm = uiState.thicknessMm,
                                        draftDefect = uiState.draftDefect,
                                        liveFourCodePreview = uiState.liveFourCodePreview(),
                                        onUpdateDraft = viewModel::updateDraftDefect,
                                        onAddDefect = viewModel::addDefectToActiveMethod,
                                        onRemoveDefect = viewModel::removeDefectFromActiveMethod,
                                        onClearDefects = viewModel::clearActiveMethodDefects,
                                    )

                                    WorkspaceTab.REPORT_PREVIEW -> ReportPreviewTab(
                                        uiState = uiState,
                                        onExportSinglePdf = onSinglePdf,
                                        onExportBatchPdf = onBatchPdf,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
