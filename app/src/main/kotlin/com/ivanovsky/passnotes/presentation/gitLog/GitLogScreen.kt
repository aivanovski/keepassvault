package com.ivanovsky.passnotes.presentation.gitLog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ivanovsky.passnotes.R
import com.ivanovsky.passnotes.presentation.core.compose.CenteredBox
import com.ivanovsky.passnotes.presentation.core.compose.ComposeTheme
import com.ivanovsky.passnotes.presentation.core.compose.ComposeThemeProvider
import com.ivanovsky.passnotes.presentation.core.compose.EmptyState
import com.ivanovsky.passnotes.presentation.core.compose.ProgressIndicator
import com.ivanovsky.passnotes.presentation.core.compose.ThemedScreenPreview
import com.ivanovsky.passnotes.presentation.core.compose.cells.CellViewModel
import com.ivanovsky.passnotes.presentation.core.compose.cells.ui.ErrorPanelCell
import com.ivanovsky.passnotes.presentation.core.compose.cells.ui.newErrorStateCell
import com.ivanovsky.passnotes.presentation.gitLog.cells.ui.GitCommitCell
import com.ivanovsky.passnotes.presentation.gitLog.cells.ui.newGitCommitCell
import com.ivanovsky.passnotes.presentation.gitLog.cells.viewmodel.GitCommitCellViewModel
import com.ivanovsky.passnotes.presentation.gitLog.model.GitLogState

@Composable
fun GitLogScreen(
    viewModel: GitLogViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    GitLogScreen(state = state)
}

@Composable
private fun GitLogScreen(
    state: GitLogState
) {
    when (state) {
        is GitLogState.Loading -> {
            ProgressIndicator()
        }

        is GitLogState.Empty -> {
            EmptyState(
                message = stringResource(R.string.no_commits)
            )
        }

        is GitLogState.Error -> {
            CenteredBox {
                ErrorPanelCell(state.cellViewModel)
            }
        }

        is GitLogState.Data -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = state.viewModels,
                    key = { viewModel -> viewModel.model.id }
                ) { viewModel ->
                    CreateCell(viewModel)
                }
            }
        }
    }
}

@Composable
private fun CreateCell(viewModel: CellViewModel) {
    when (viewModel) {
        is GitCommitCellViewModel -> GitCommitCell(viewModel)
    }
}

@Preview
@Composable
fun GitLogPreview_Data(
    @PreviewParameter(ComposeThemeProvider::class) theme: ComposeTheme
) {
    ThemedScreenPreview(theme) {
        GitLogScreen(
            state = GitLogState.Data(
                viewModels = listOf(
                    newGitCommitCell(),
                    newGitCommitCell(title = "Initial commit")
                )
            )
        )
    }
}

@Preview
@Composable
fun GitLogPreview_Error(
    @PreviewParameter(ComposeThemeProvider::class) theme: ComposeTheme
) {
    ThemedScreenPreview(theme) {
        GitLogScreen(
            state = GitLogState.Error(
                cellViewModel = newErrorStateCell()
            )
        )
    }
}

@Preview
@Composable
fun GitLogPreview_Empty(
    @PreviewParameter(ComposeThemeProvider::class) theme: ComposeTheme
) {
    ThemedScreenPreview(theme) {
        GitLogScreen(state = GitLogState.Empty)
    }
}

@Preview
@Composable
fun GitLogPreview_Loading(
    @PreviewParameter(ComposeThemeProvider::class) theme: ComposeTheme
) {
    ThemedScreenPreview(theme) {
        GitLogScreen(state = GitLogState.Loading)
    }
}