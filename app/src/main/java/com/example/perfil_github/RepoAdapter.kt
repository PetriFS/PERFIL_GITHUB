package com.example.perfil_github

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RepoAdapter(private val repoList: List<Repo>) :
    RecyclerView.Adapter<RepoAdapter.RepoViewHolder>() {
    class RepoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textView: TextView = itemView.findViewById(R.id.repoNameTextView)
        val shareButton: ImageButton = itemView.findViewById(R.id.shareButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RepoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.repo_item, parent, false) // Infla o novo layout
        return RepoViewHolder(view)
    }

    override fun onBindViewHolder(holder: RepoViewHolder, position: Int) {
        val repo = repoList[position]
        val context = holder.itemView.context
        holder.textView.text = repo.name
        holder.textView.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse(repo.html_url)
            context.startActivity(intent)
        }
        holder.shareButton.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain" // Define o tipo de conteúdo
                putExtra(Intent.EXTRA_SUBJECT, "Confira este repositório do GitHub")
                putExtra(Intent.EXTRA_TEXT, repo.html_url) // O link a ser compartilhado
            }
            context.startActivity(
                Intent.createChooser(shareIntent, "Compartilhar link via...")
            )
        }
    }

    override fun getItemCount() = repoList.size
}
