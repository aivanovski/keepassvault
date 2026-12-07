package com.ivanovsky.passnotes.presentation.gitLog

import arrow.core.Either
import com.ivanovsky.passnotes.data.entity.OperationError
import com.ivanovsky.passnotes.data.repository.file.git.model.GitCommit
import com.ivanovsky.passnotes.domain.ClipboardInteractor
import com.ivanovsky.passnotes.domain.usecases.git.GitLogUseCases

class GitLogInteractor(
    private val gitLogUseCases: GitLogUseCases,
    private val clipboardInteractor: ClipboardInteractor
) {

    suspend fun getLog(): Either<OperationError, List<GitCommit>> =
        gitLogUseCases.getLog()

    suspend fun getChangedFiles(commitHash: String): Either<OperationError, List<String>> =
        gitLogUseCases.getChangedFiles(commitHash)

    fun copyToClipboard(text: String) {
        clipboardInteractor.copy(text, isProtected = false)
    }
}