package com.ivanovsky.passnotes.presentation.gitLog.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.ivanovsky.passnotes.R
import com.ivanovsky.passnotes.presentation.core.compose.ElementMargin
import com.ivanovsky.passnotes.presentation.core.compose.ErrorTextStyle
import com.ivanovsky.passnotes.presentation.core.compose.GroupMargin
import com.ivanovsky.passnotes.presentation.core.compose.HalfMargin
import com.ivanovsky.passnotes.presentation.core.compose.LightTheme
import com.ivanovsky.passnotes.presentation.core.compose.PrimaryMonospaceTextStyle
import com.ivanovsky.passnotes.presentation.core.compose.PrimaryTextStyle
import com.ivanovsky.passnotes.presentation.core.compose.ProgressIndicator
import com.ivanovsky.passnotes.presentation.core.compose.QuarterMargin
import com.ivanovsky.passnotes.presentation.core.compose.SecondaryTextStyle
import com.ivanovsky.passnotes.presentation.core.compose.SmallIconSize
import com.ivanovsky.passnotes.presentation.core.compose.SmallMargin
import com.ivanovsky.passnotes.presentation.core.compose.ThemedPreview
import com.ivanovsky.passnotes.presentation.gitLog.dialog.model.ChangedFilesState
import com.ivanovsky.passnotes.presentation.gitLog.dialog.model.GitCommitDialogState

@Composable
fun GitCommitDialogScreen(viewModel: GitCommitDialogViewModel) {
    val state by viewModel.state.collectAsState()

    GitCommitDialogScreen(
        state = state,
        onCopyHashClick = viewModel::onCopyHashButtonClicked,
        onCloseClick = viewModel::onCloseButtonClicked
    )
}

@Composable
private fun GitCommitDialogScreen(
    state: GitCommitDialogState,
    onCopyHashClick: () -> Unit,
    onCloseClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .defaultMinSize(
                minWidth = dimensionResource(R.dimen.min_dialog_width)
            )
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = ElementMargin,
                vertical = ElementMargin
            )
    ) {
        Text(
            text = state.message,
            style = PrimaryTextStyle()
        )

        Field(
            title = stringResource(R.string.commit),
            value = state.hash,
            isMonospace = true
        )

        Field(
            title = stringResource(R.string.author),
            value = state.author
        )

        if (state.committer != null) {
            Field(
                title = stringResource(R.string.committer),
                value = state.committer
            )
        }

        Field(
            title = stringResource(R.string.date),
            value = state.date
        )

        Text(
            text = stringResource(R.string.changed_files),
            style = SecondaryTextStyle(),
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(top = ElementMargin)
        )

        ChangedFiles(state.changedFiles)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = GroupMargin)
        ) {
            OutlinedButton(
                onClick = onCopyHashClick,
                colors = ButtonDefaults.outlinedButtonColors()
            ) {
                Text(text = stringResource(R.string.copy_hash))
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = SmallMargin)
                        .size(size = SmallIconSize)
                )
            }

            Spacer(
                modifier = Modifier
                    .weight(weight = 1f)
            )

            FilledTonalButton(
                onClick = onCloseClick,
                colors = ButtonDefaults.filledTonalButtonColors()
            ) {
                Text(text = stringResource(R.string.close))
            }
        }
    }
}

@Composable
private fun Field(
    title: String,
    value: String,
    isMonospace: Boolean = false
) {
    Text(
        text = title,
        style = SecondaryTextStyle(),
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .padding(top = ElementMargin)
    )

    Text(
        text = value,
        style = if (isMonospace) PrimaryMonospaceTextStyle() else PrimaryTextStyle(),
        modifier = Modifier
            .padding(top = QuarterMargin)
    )
}

@Composable
private fun ChangedFiles(state: ChangedFilesState) {
    when (state) {
        is ChangedFilesState.Loading -> {
            ProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = HalfMargin)
            )
        }

        is ChangedFilesState.Error -> {
            Text(
                text = state.message,
                style = ErrorTextStyle(
                    isBold = false,
                    fontSize = PrimaryTextStyle().fontSize
                ),
                modifier = Modifier
                    .padding(top = QuarterMargin)
            )
        }

        is ChangedFilesState.Data -> {
            if (state.files.isNotEmpty()) {
                for (file in state.files) {
                    Text(
                        text = file,
                        style = PrimaryTextStyle(),
                        modifier = Modifier
                            .padding(top = QuarterMargin)
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.no_changes),
                    style = PrimaryTextStyle(),
                    modifier = Modifier
                        .padding(top = QuarterMargin)
                )
            }
        }
    }
}

@Preview
@Composable
fun GitCommitDialogPreview() {
    ThemedPreview(theme = LightTheme) {
        GitCommitDialogScreen(
            state = newState(),
            onCopyHashClick = {},
            onCloseClick = {}
        )
    }
}

@Preview
@Composable
fun LoadingGitCommitDialogPreview() {
    ThemedPreview(theme = LightTheme) {
        GitCommitDialogScreen(
            state = newState(changedFiles = ChangedFilesState.Loading),
            onCopyHashClick = {},
            onCloseClick = {}
        )
    }
}

private fun newState(
    changedFiles: ChangedFilesState = ChangedFilesState.Data(
        files = listOf("passwords.kdbx", "README.md")
    )
) = GitCommitDialogState(
    hash = "8f3c2a1d4e5b6c7d8e9f0a1b2c3d4e5f6a7b8c9d",
    author = "KeePassVault <keepassvault@localhost>",
    committer = null,
    date = "01.01.2024 12:00",
    message = "Update passwords.kdbx. Committed with KeePassVault",
    changedFiles = changedFiles
)