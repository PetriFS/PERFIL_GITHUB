package com.example.perfil_github

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var inputUser: EditText
    private lateinit var actionButton: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RepoAdapter
    private var repoList: MutableList<Repo> = mutableListOf()
    private lateinit var fabScrollToTop: FloatingActionButton
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.github.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val service = retrofit.create(GitHubApi::class.java)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        inputUser = findViewById(R.id.inputUser)
        actionButton = findViewById(R.id.actionButton)
        recyclerView = findViewById(R.id.recyclerViewRepos)
        fabScrollToTop = findViewById(R.id.fabScrollToTop)

        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = RepoAdapter(repoList)
        recyclerView.adapter = adapter

        recyclerView.addItemDecoration(
            androidx.recyclerview.widget.DividerItemDecoration(
                this,
                LinearLayoutManager.VERTICAL
            )
        )

        fabScrollToTop.setOnClickListener {
            inputUser.requestFocus()
            recyclerView.smoothScrollToPosition(0)
        }

        actionButton.setOnClickListener {
            val username = inputUser.text.toString().trim()
            if (username.isNotEmpty()) {
                fetchRepos(username)
            }
        }
    }

    private fun fetchRepos(username: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {

                val repos: List<Repo> = service.listRepos(username)

                repoList.clear()

                repoList.addAll(repos)

                withContext(Dispatchers.Main) {
                    // 'notifyDataSetChanged' funciona
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    // Tratamento de erro simples
                    repoList.clear()
                    adapter.notifyDataSetChanged()
                    inputUser.error = "Usuário não encontrado ou erro de rede"
                }
            }
        }
    }
}

