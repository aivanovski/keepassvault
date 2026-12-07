package com.ivanovsky.passnotes.presentation.gitLog.dialog

import android.os.Parcelable
import com.ivanovsky.passnotes.data.repository.file.git.model.GitCommit
import kotlinx.parcelize.Parcelize

@Parcelize
data class GitCommitDialogArgs(
    val commit: GitCommit
) : Parcelable