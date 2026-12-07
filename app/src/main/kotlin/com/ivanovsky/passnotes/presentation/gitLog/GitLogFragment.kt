package com.ivanovsky.passnotes.presentation.gitLog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.ivanovsky.passnotes.R
import com.ivanovsky.passnotes.databinding.CoreComposeFragmentBinding
import com.ivanovsky.passnotes.presentation.core.BaseFragment
import com.ivanovsky.passnotes.presentation.core.DatabaseInteractionWatcher
import com.ivanovsky.passnotes.presentation.core.compose.AppTheme
import com.ivanovsky.passnotes.presentation.core.compose.getComposeTheme
import com.ivanovsky.passnotes.presentation.core.extensions.setupActionBar
import com.ivanovsky.passnotes.presentation.core.extensions.showReportErrorDialog
import com.ivanovsky.passnotes.presentation.gitLog.dialog.GitCommitDialog
import com.ivanovsky.passnotes.presentation.gitLog.dialog.GitCommitDialogArgs
import org.koin.androidx.viewmodel.ext.android.viewModel

class GitLogFragment : BaseFragment() {

    private val viewModel: GitLogViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = CoreComposeFragmentBinding.inflate(inflater, container, false)

        binding.composeView.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)

            setContent {
                val theme by viewModel.theme.collectAsState(initial = context.getComposeTheme())

                AppTheme(theme = theme) {
                    GitLogScreen(viewModel)
                }
            }
        }

        return binding.root
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                viewModel.navigateBack()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycle.addObserver(DatabaseInteractionWatcher(this))

        subscribeToEvents()

        setupActionBar {
            title = getString(R.string.git_log)
            setHomeAsUpIndicator(null)
            setDisplayHomeAsUpEnabled(true)
        }

        viewModel.start()
    }

    private fun subscribeToEvents() {
        viewModel.showCommitDialogEvent.observe(viewLifecycleOwner) { args ->
            showCommitDialog(args)
        }
        viewModel.showReportErrorDialogEvent.observe(viewLifecycleOwner) { args ->
            showReportErrorDialog(args)
        }
    }

    private fun showCommitDialog(args: GitCommitDialogArgs) {
        val dialog = GitCommitDialog.newInstance(args)
        dialog.show(childFragmentManager, GitCommitDialog.TAG)
    }

    companion object {
        fun newInstance() = GitLogFragment()
    }
}