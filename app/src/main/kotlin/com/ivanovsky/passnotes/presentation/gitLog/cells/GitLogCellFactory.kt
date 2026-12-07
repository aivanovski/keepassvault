package com.ivanovsky.passnotes.presentation.gitLog.cells

import com.ivanovsky.passnotes.data.entity.OperationError
import com.ivanovsky.passnotes.data.repository.file.git.model.GitCommit
import com.ivanovsky.passnotes.domain.DateFormatter
import com.ivanovsky.passnotes.presentation.core.compose.cells.CellEventProvider
import com.ivanovsky.passnotes.presentation.core.compose.cells.CellViewModel
import com.ivanovsky.passnotes.presentation.core.compose.cells.model.ErrorPanelCellModel
import com.ivanovsky.passnotes.presentation.core.compose.cells.toId
import com.ivanovsky.passnotes.presentation.core.compose.cells.viewModel.ErrorPanelCellViewModel
import com.ivanovsky.passnotes.presentation.gitLog.cells.model.GitCommitCellModel
import com.ivanovsky.passnotes.presentation.gitLog.cells.viewmodel.GitCommitCellViewModel

class GitLogCellFactory(
    private val dateFormatter: DateFormatter
) {

    fun createErrorPanelCell(
        error: OperationError,
        eventProvider: CellEventProvider
    ): ErrorPanelCellViewModel {
        return ErrorPanelCellViewModel(
            model = ErrorPanelCellModel(
                id = CellIds.ERROR_PANEL,
                error = error,
                isCloseButtonVisible = false,
                background = null
            ),
            eventProvider = eventProvider
        )
    }

    fun createCommitCellViewModels(
        commits: List<GitCommit>,
        eventProvider: CellEventProvider
    ): List<CellViewModel> {
        return commits.map { commit ->
            GitCommitCellViewModel(
                model = GitCommitCellModel(
                    id = commit.hash,
                    title = commit.shortMessage,
                    description = commit.authorName +
                        DESCRIPTION_SEPARATOR +
                        dateFormatter.formatDateAndTime(commit.time),
                    shortHash = commit.shortHash
                ),
                eventProvider = eventProvider
            )
        }
    }

    object CellIds {
        val ERROR_PANEL = 100.toId()
    }

    companion object {
        private const val DESCRIPTION_SEPARATOR = ", "
    }
}