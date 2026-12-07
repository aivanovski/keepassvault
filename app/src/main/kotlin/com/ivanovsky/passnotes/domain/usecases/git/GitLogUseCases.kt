package com.ivanovsky.passnotes.domain.usecases.git

import arrow.core.Either
import arrow.core.raise.either
import com.ivanovsky.passnotes.data.entity.FSAuthority
import com.ivanovsky.passnotes.data.entity.FSType
import com.ivanovsky.passnotes.data.entity.OperationError
import com.ivanovsky.passnotes.data.entity.OperationError.GENERIC_MESSAGE_NOT_FOUND
import com.ivanovsky.passnotes.data.entity.OperationError.newGenericError
import com.ivanovsky.passnotes.data.repository.db.dao.GitRootDao
import com.ivanovsky.passnotes.data.repository.file.git.GitRepository
import com.ivanovsky.passnotes.data.repository.file.git.model.GitCommit
import com.ivanovsky.passnotes.domain.DispatcherProvider
import com.ivanovsky.passnotes.domain.entity.exception.Stacktrace
import com.ivanovsky.passnotes.domain.usecases.GetDatabaseUseCase
import com.ivanovsky.passnotes.extensions.toEither
import java.io.File
import kotlinx.coroutines.withContext

/**
 * Reads Git Log of the repository which holds currently opened database.
 * Only local clone of the repository is used, no network requests are made.
 */
class GitLogUseCases(
    private val dispatchers: DispatcherProvider,
    private val getDbUseCase: GetDatabaseUseCase,
    private val gitRootDao: GitRootDao
) {

    suspend fun getLog(): Either<OperationError, List<GitCommit>> =
        withContext(dispatchers.IO) {
            either {
                openLocalRepository().bind().use { repository ->
                    repository.getLog().toEither().bind()
                }
            }
        }

    suspend fun getChangedFiles(commitHash: String): Either<OperationError, List<String>> =
        withContext(dispatchers.IO) {
            either {
                openLocalRepository().bind().use { repository ->
                    repository.getChangedFiles(commitHash).toEither().bind()
                }
            }
        }

    private fun openLocalRepository(): Either<OperationError, GitRepository> =
        either {
            val db = getDbUseCase.getDatabaseSynchronously().toEither().bind()
            val fsAuthority = db.getFile().fsAuthority

            if (fsAuthority.type != FSType.GIT) {
                raise(newGenericError(MESSAGE_NOT_A_GIT_REPOSITORY, Stacktrace()))
            }

            val root = findLocalRoot(fsAuthority)
                ?: raise(
                    newGenericError(
                        GENERIC_MESSAGE_NOT_FOUND.format(LOCAL_REPOSITORY),
                        Stacktrace()
                    )
                )

            GitRepository.open(
                dir = root,
                sshKey = null
            ).toEither().bind()
        }

    private fun findLocalRoot(fsAuthority: FSAuthority): File? {
        val gitRoot = gitRootDao.getAll()
            .firstOrNull { root -> root.fsAuthority == fsAuthority }
            ?: return null

        val root = File(gitRoot.path)

        // GitRepository.open() initializes a new repository if it doesn't exist
        return if (File(root, GIT_DIRECTORY).exists()) root else null
    }

    companion object {
        private const val GIT_DIRECTORY = ".git"
        private const val LOCAL_REPOSITORY = "Local Git repository"
        private const val MESSAGE_NOT_A_GIT_REPOSITORY = "Database is not stored in Git repository"
    }
}