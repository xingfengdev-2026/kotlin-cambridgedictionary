package com.example.cambridgedictionary

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WordAdapter(
    private val onWordClick: (String) -> Unit,
    private val onWordLongClick: (String) -> Unit
) : RecyclerView.Adapter<WordAdapter.WordViewHolder>() {

    private val items = mutableListOf<String>()

    fun submitList(words: List<String>) {
        items.clear()
        items.addAll(words)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_word, parent, false) as TextView
        return WordViewHolder(view)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class WordViewHolder(private val textView: TextView) : RecyclerView.ViewHolder(textView) {
        fun bind(word: String) {
            textView.text = word
            textView.setOnClickListener { onWordClick(word) }
            textView.setOnLongClickListener {
                onWordLongClick(word)
                true
            }
        }
    }
}
