package com.example.team_project.app

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.team_project.R
import com.example.team_project.databinding.ActivityMainBinding
import com.example.team_project.domain.WordDetail
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val vm: WordViewModel by viewModels()
    private val adapter = SearchAdapter { item ->
        vm.loadDetail(item.targetCode)
    }

    private lateinit var wordLabel :String
    private lateinit var pronLabel :String
    private lateinit var detailedView :String
    private lateinit var close :String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvResult.layoutManager = LinearLayoutManager(this)
        binding.rvResult.adapter = adapter

        binding.etQuery.addTextChangedListener { e ->
            vm.observeQuery(e?.toString().orEmpty())
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    vm.state.collect { s->
                        binding.progress.visibility = if (s.isLoading) View.VISIBLE else View.GONE
                        binding.tvError.apply {
                            text = s.error
                            visibility = if (s.error != null) View.VISIBLE else View.GONE
                        }
                        adapter.submitList(s.result)
                    }
                }
                launch {
                    vm.state
                        .map { it.detail }
                        .filterNotNull()
                        .distinctUntilChanged()
                        .collect { d ->
                            showDetailDialog(d)
                            vm.clearDetail()
                        }
                }
            }

        }
    }

    private fun showDetailDialog(d: WordDetail) {
        wordLabel = getString(R.string.word)
        pronLabel = getString(R.string.pronounce)
        detailedView = getString(R.string.detailed_view)
        close = getString(R.string.close)

        val message = buildString {
            appendLine("$wordLabel : ${d.word}")
            appendLine("$pronLabel : ${d.pronunciation ?: "-"}")
            if (d.sense.isNotEmpty()) {
                appendLine()
                d.sense.take(5).forEach { s ->
                    appendLine("* ${s.definition ?: ""} (${s.pos ?: "-"})")
                }
                if (d.sense.size > 5) appendLine("...")
            }
        }
        AlertDialog.Builder(this@MainActivity)
            .setTitle(detailedView)
            .setMessage(message)
            .setPositiveButton(close) {
                dlg, _ -> dlg.dismiss()
            }
            .show()
    }


}

