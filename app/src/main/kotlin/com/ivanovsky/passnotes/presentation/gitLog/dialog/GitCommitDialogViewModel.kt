package com.ivanovsky.passnotes.presentation.gitLog.dialog

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivanovsky.passnotes.R
import com.ivanovsky.passnotes.data.repository.file.git.model.GitCommit
import com.ivanovsky.passnotes.domain.DateFormatter
import com.ivanovsky.passnotes.domain.ResourceProvider
import com.ivanovsky.passnotes.extensions.formatReadableMessage
import com.ivanovsky.passnotes.presentation.core.event.SingleLiveEvent
import com.ivanovsky.passnotes.presentation.gitLog.GitLogInteractor
import com.ivanovsky.passnotes.presentation.gitLog.dialog.model.ChangedFilesState
import com.ivanovsky.passnotes.presentation.gitLog.dialog.model.GitCommitDialogState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class GitCommitDialogViewModel(
    private val interactor: GitLogInteractor,
    private val resourceProvider: ResourceProvider,
    private val dateFormatter: DateFormatter,
    private val args: GitCommitDialogArgs
) : ViewModel() {

    val state = MutableStateFlow(createState(args.commit))
    val showToastEvent = SingleLiveEvent<String>()
    val dismissEvent = SingleLiveEvent<Unit>()

    init {
        loadChangedFiles()
    }

    fun onCopyHashButtonClicked() {
        interactor.copyToClipboard(args.commit.hash)
        if (Build.VERSION.SDK_INT < 33) {
            showToastEvent.call(resourceProvider.getString(R.string.copied))
        }
    }

    fun onCloseButtonClicked() {
        dismissEvent.call(Unit)
    }

    private fun loadChangedFiles() {
        viewModelScope.launch {
            val changedFiles = interactor.getChangedFiles(args.commit.hash)
                .fold(
                    ifLeft = { error ->
                        Timber.e(error.throwable)
                        ChangedFilesState.Error(error.formatReadableMessage(resourceProvider))
                    },
                    ifRight = { files -> ChangedFilesState.Data(files) }
                )

            state.value = state.value.copy(changedFiles = changedFiles)
        }
    }

    private fun createState(commit: GitCommit): GitCommitDialogState {
        val author = formatPerson(commit.authorName, commit.authorEmail)
        val committer = formatPerson(commit.committerName, commit.committerEmail)

        return GitCommitDialogState(
            hash = commit.hash,
            author = author,
            committer = if (committer != author) committer else null,
            date = dateFormatter.formatDateAndTime(commit.time),
            message = commit.fullMessage.trim(),
            changedFiles = ChangedFilesState.Loading
        )
    }

    private fun formatPerson(name: String, email: String): String {
        return if (email.isNotEmpty()) "$name <$email>" else name
    }
}