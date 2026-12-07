package com.ivanovsky.passnotes.presentation.gitLog.dialog

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelProvider
import com.ivanovsky.passnotes.presentation.core.ViewModelFactory
import com.ivanovsky.passnotes.presentation.core.dialog.BaseComposeDialog
import com.ivanovsky.passnotes.presentation.core.extensions.getMandatoryArgument
import com.ivanovsky.passnotes.presentation.core.extensions.showToastMessage
import com.ivanovsky.passnotes.presentation.core.extensions.withArguments

class GitCommitDialog : BaseComposeDialog<GitCommitDialogViewModel>() {

    private val args: GitCommitDialogArgs by lazy {
        getMandatoryArgument(ARGUMENTS)
    }

    override val viewModel: GitCommitDialogViewModel by lazy {
        ViewModelProvider(
            owner = this,
            factory = ViewModelFactory(args)
        )[GitCommitDialogViewModel::class.java]
    }

    @Composable
    override fun RenderDialog() {
        GitCommitDialogScreen(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        subscribeToEvents()
    }

    private fun subscribeToEvents() {
        viewModel.showToastEvent.observe(viewLifecycleOwner) { message ->
            showToastMessage(message)
        }
        viewModel.dismissEvent.observe(viewLifecycleOwner) {
            dismiss()
        }
    }

    companion object {
        val TAG = GitCommitDialog::class.java.simpleName

        private const val ARGUMENTS = "arguments"

        fun newInstance(args: GitCommitDialogArgs) =
            GitCommitDialog()
                .withArguments {
                    putParcelable(ARGUMENTS, args)
                }
    }
}