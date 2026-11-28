package com.v2ray.ang.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.v2ray.ang.AppConfig
import com.v2ray.ang.R
import com.v2ray.ang.ui.mobile.base.BaseComponentActivity
import com.v2ray.ang.ui.mobile.main.MainActivity
import com.v2ray.ang.vm.UrlSchemeViewModel
import kotlinx.coroutines.launch

class UrlSchemeActivity : BaseComponentActivity() {

    private val viewModel: UrlSchemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeViewModel()
        viewModel.importFromIntent(intent)
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.viewModelEvent.collect { event ->
                    when (event) {
                        is UrlSchemeViewModel.UrlSchemeViewModelEvent.ImportFinished -> {
                            startActivity(Intent(this@UrlSchemeActivity, MainActivity::class.java).apply {
                                if (event.imported) putExtra(AppConfig.EXTRA_REFRESH_AFTER_IMPORT, true)
                            })
                            finish()
                        }
                    }
                }
            }
        }
    }

    @Composable
    override fun ScreenContent() {
        val pendingImport by viewModel.pendingImport.collectAsStateWithLifecycle()
        if (pendingImport != null) {
            AlertDialog(
                onDismissRequest = { viewModel.cancelImport() },
                title = { Text(stringResource(R.string.title_import_confirm)) },
                text = { Text(stringResource(R.string.msg_import_confirm)) },
                confirmButton = {
                    TextButton(onClick = { viewModel.confirmImport() }) {
                        Text(stringResource(R.string.action_import))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.cancelImport() }) {
                        Text(stringResource(android.R.string.cancel))
                    }
                }
            )
        }
    }
}
