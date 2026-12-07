package com.ivanovsky.passnotes.data.repository.file.git.model

import android.os.Parcelable
import java.util.Date
import kotlinx.parcelize.Parcelize

@Parcelize
data class GitCommit(
    val hash: String,
    val shortMessage: String,
    val fullMessage: String,
    val authorName: String,
    val authorEmail: String,
    val committerName: String,
    val committerEmail: String,
    val time: Date
) : Parcelable {

    val shortHash: String
        get() = hash.take(SHORT_HASH_LENGTH)

    companion object {
        private const val SHORT_HASH_LENGTH = 7
    }
}