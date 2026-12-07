package com.ivanovsky.passnotes.presentation.gitLog.model

import androidx.compose.runtime.Immutable
import com.ivanovsky.passnotes.presentation.core.compose.cells.CellViewModel
import com.ivanovsky.passnotes.presentation.core.compose.cells.viewModel.ErrorPanelCellViewModel

@Immutable
sealed interface GitLogState {

    @Immutable
    data object Loading : GitLogState

    @Immutable
    data object Empty : GitLogState

    @Immutable
    data class Error(
        val cellViewModel: ErrorPanelCellViewModel
    ) : GitLogState

    @Immutable
    data class Data(
        val viewModels: List<CellViewModel>
    ) : GitLogState
}