package com.example.pokemon   // ← same as your MainActivity package

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class PokemonAdapter(
    private val items: List<Pokemon>   // the data we’ll show
) : RecyclerView.Adapter<PokemonAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val iv: ImageView = view.findViewById(R.id.ivPokemon)
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvId: TextView = view.findViewById(R.id.tvType)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]                  // current Pokémon
        holder.tvName.text = p.name              // name text
        holder.tvId.text = "#${p.id}"            // ID text
        Glide.with(holder.itemView)              // load image
            .load(p.imageUrl)
            .into(holder.iv)
    }

    override fun getItemCount(): Int = items.size
}