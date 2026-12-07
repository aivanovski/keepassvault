package com.ivanovsky.passnotes.presentation.gitLog.cells.model

import androidx.compose.runtime.Immutable
import com.ivanovsky.passnotes.presentation.core.compose.cells.CellEvent
import com.ivanovsky.passnotes.presentation.core.compose.cells.CellModel

@Immutable
data class GitCommitCellModel(
    override val id: String,
    val title: String,
    val description: String,
    val shortHash: String
) : CellModel

sealed interface GitCommitCellEvent : CellEvent {
    data class OnClick(val commitHash: String) : GitCommitCellEvent
}