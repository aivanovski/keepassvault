package com.ivanovsky.passnotes.presentation.gitLog.dialog.model

import androidx.compose.runtime.Immutable

@Immutable
data class GitCommitDialogState(
    val hash: String,
    val author: String,
    val committer: String?,
    val date: String,
    val message: String,
    val changedFiles: ChangedFilesState
)

@Immutable
sealed interface ChangedFilesState {

    @Immutable
    data object Loading : ChangedFilesState

    @Immutable
    data class Error(
        val message: String
    ) : ChangedFilesState

    @Immutable
    data class Data(
        val files: List<String>
    ) : ChangedFilesState
}