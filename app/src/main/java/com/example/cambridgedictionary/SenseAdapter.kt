package com.example.cambridgedictionary

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView

class SenseAdapter : RecyclerView.Adapter<SenseAdapter.SenseViewHolder>() {

    private val items = mutableListOf<DictionarySense>()

    fun submitList(senses: List<DictionarySense>) {
        items.clear()
        items.addAll(senses)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SenseViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_sense, parent, false)
        return SenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: SenseViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class SenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val englishDefinition: TextView = itemView.findViewById(R.id.englishDefinition)
        private val chineseDefinition: TextView = itemView.findViewById(R.id.chineseDefinition)
        private val examplesContainer: LinearLayout = itemView.findViewById(R.id.examplesContainer)

        fun bind(item: DictionarySense) {
            englishDefinition.text = item.englishDefinition
            chineseDefinition.text = item.chineseDefinition.orEmpty()
            chineseDefinition.isVisible = !item.chineseDefinition.isNullOrBlank()

            examplesContainer.removeAllViews()
            val inflater = LayoutInflater.from(itemView.context)
            item.examples.take(3).forEach { example ->
                val exampleView = inflater.inflate(R.layout.item_example, examplesContainer, false)
                exampleView.findViewById<TextView>(R.id.exampleEnglish).text = "- ${example.english}"
                val chineseView = exampleView.findViewById<TextView>(R.id.exampleChinese)
                chineseView.text = example.chinese.orEmpty()
                chineseView.isVisible = !example.chinese.isNullOrBlank()
                examplesContainer.addView(exampleView)
            }
            examplesContainer.isVisible = item.examples.isNotEmpty()
        }
    }
}
