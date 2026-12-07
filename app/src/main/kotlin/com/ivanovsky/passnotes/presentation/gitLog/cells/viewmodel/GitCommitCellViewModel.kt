package com.ivanovsky.passnotes.presentation.gitLog.cells.viewmodel

import androidx.compose.runtime.Immutable
import com.ivanovsky.passnotes.presentation.core.compose.cells.CellEventProvider
import com.ivanovsky.passnotes.presentation.core.compose.cells.CellViewModel
import com.ivanovsky.passnotes.presentation.gitLog.cells.model.GitCommitCellEvent
import com.ivanovsky.passnotes.presentation.gitLog.cells.model.GitCommitCellModel

@Immutable
class GitCommitCellViewModel(
    override val model: GitCommitCellModel,
    private val eventProvider: CellEventProvider
) : CellViewModel {

    fun onClicked() {
        eventProvider.sendEvent(GitCommitCellEvent.OnClick(model.id))
    }
}