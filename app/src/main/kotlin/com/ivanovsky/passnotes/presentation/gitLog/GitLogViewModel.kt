package com.ivanovsky.passnotes.presentation.gitLog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.terrakok.cicerone.Router
import com.ivanovsky.passnotes.data.entity.OperationError
import com.ivanovsky.passnotes.data.repository.file.git.model.GitCommit
import com.ivanovsky.passnotes.presentation.core.ThemeProvider
import com.ivanovsky.passnotes.presentation.core.compose.cells.CellEventProviderImpl
import com.ivanovsky.passnotes.presentation.core.compose.cells.model.ErrorPanelCellEvent
import com.ivanovsky.passnotes.presentation.core.compose.themeFlow
import com.ivanovsky.passnotes.presentation.core.dialog.reportErrorDialog.ReportErrorDialogArgs
import com.ivanovsky.passnotes.presentation.core.event.SingleLiveEvent
import com.ivanovsky.passnotes.presentation.gitLog.cells.GitLogCellFactory
import com.ivanovsky.passnotes.presentation.gitLog.cells.model.GitCommitCellEvent
import com.ivanovsky.passnotes.presentation.gitLog.dialog.GitCommitDialogArgs
import com.ivanovsky.passnotes.presentation.gitLog.model.GitLogState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class GitLogViewModel(
    private val interactor: GitLogInteractor,
    private val cellFactory: GitLogCellFactory,
    private val themeProvider: ThemeProvider,
    private val router: Router
) : ViewModel() {

    val theme = themeFlow(themeProvider)
    val state = MutableStateFlow<GitLogState>(GitLogState.Loading)
    val showCommitDialogEvent = SingleLiveEvent<GitCommitDialogArgs>()
    val showReportErrorDialogEvent = SingleLiveEvent<ReportErrorDialogArgs>()

    private var commits: Map<String, GitCommit> = emptyMap()
    private val eventProvider = CellEventProviderImpl()

    init {
        subscribeEvents()
    }

    override fun onCleared() {
        super.onCleared()
        eventProvider.unsubscribe(this)
    }

    fun start() {
        loadData()
    }

    fun navigateBack() {
        router.exit()
    }

    private fun subscribeEvents() {
        eventProvider.subscribe(this) { event ->
            when (event) {
                is GitCommitCellEvent.OnClick -> onCommitClicked(event.commitHash)
                is ErrorPanelCellEvent.OnReportButtonClick -> onReportErrorButtonClicked(
                    event.error
                )
            }
        }
    }

    private fun onCommitClicked(commitHash: String) {
        val commit = commits[commitHash] ?: return

        showCommitDialogEvent.call(GitCommitDialogArgs(commit))
    }

    private fun onReportErrorButtonClicked(error: OperationError) {
        showReportErrorDialogEvent.value = ReportErrorDialogArgs(error)
    }

    private fun loadData() {
        state.value = GitLogState.Loading

        viewModelScope.launch {
            interactor.getLog()
                .fold(
                    ifLeft = { error -> setErrorState(error) },
                    ifRight = { commits -> onDataLoaded(commits) }
                )
        }
    }

    private fun setErrorState(error: OperationError) {
        Timber.e(error.throwable)

        state.value = GitLogState.Error(
            cellViewModel = cellFactory.createErrorPanelCell(
                error = error,
                eventProvider = eventProvider
            )
        )
    }

    private fun onDataLoaded(commits: List<GitCommit>) {
        this.commits = commits.associateBy { commit -> commit.hash }

        if (commits.isNotEmpty()) {
            state.value = GitLogState.Data(
                viewModels = cellFactory.createCommitCellViewModels(commits, eventProvider)
            )
        } else {
            state.value = GitLogState.Empty
        }
    }
}