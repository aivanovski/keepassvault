package com.ivanovsky.passnotes.presentation.gitLog.cells.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.ivanovsky.passnotes.presentation.core.compose.DarkTheme
import com.ivanovsky.passnotes.presentation.core.compose.ElementMargin
import com.ivanovsky.passnotes.presentation.core.compose.HalfMargin
import com.ivanovsky.passnotes.presentation.core.compose.LightTheme
import com.ivanovsky.passnotes.presentation.core.compose.PrimaryTextStyle
import com.ivanovsky.passnotes.presentation.core.compose.QuarterMargin
import com.ivanovsky.passnotes.presentation.core.compose.SecondaryMonospaceTextStyle
import com.ivanovsky.passnotes.presentation.core.compose.SecondaryTextStyle
import com.ivanovsky.passnotes.presentation.core.compose.ThemedScreenPreview
import com.ivanovsky.passnotes.presentation.core.compose.TwoLineListItemHeight
import com.ivanovsky.passnotes.presentation.core.compose.newCellEventProvider
import com.ivanovsky.passnotes.presentation.gitLog.cells.model.GitCommitCellModel
import com.ivanovsky.passnotes.presentation.gitLog.cells.viewmodel.GitCommitCellViewModel

@Composable
fun GitCommitCell(viewModel: GitCommitCellViewModel) {
    val model = viewModel.model

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = TwoLineListItemHeight)
            .clickable { viewModel.onClicked() }
            .padding(
                horizontal = ElementMargin,
                vertical = HalfMargin
            )
    ) {
        Column(
            modifier = Modifier
                .weight(weight = 1f)
        ) {
            Text(
                text = model.title,
                style = PrimaryTextStyle(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = model.description,
                style = SecondaryTextStyle(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(top = QuarterMargin)
            )
        }

        Text(
            text = model.shortHash,
            style = SecondaryMonospaceTextStyle(),
            modifier = Modifier
                .padding(start = ElementMargin)
        )
    }
}

@Preview
@Composable
fun LightGitCommitCellPreview() {
    ThemedScreenPreview(theme = LightTheme) {
        GitCommitCell(newGitCommitCell())
    }
}

@Preview
@Composable
fun DarkGitCommitCellPreview() {
    ThemedScreenPreview(theme = DarkTheme) {
        GitCommitCell(newGitCommitCell())
    }
}

fun newGitCommitCell(
    title: String = "Update database.kdbx. Committed with KeePassVault",
    description: String = "KeePassVault, 01.01.2024 12:00"
) = GitCommitCellViewModel(
    model = GitCommitCellModel(
        id = "8f3c2a1d4e5b6c7d8e9f0a1b2c3d4e5f6a7b8c9d",
        title = title,
        description = description,
        shortHash = "8f3c2a1"
    ),
    eventProvider = newCellEventProvider()
)