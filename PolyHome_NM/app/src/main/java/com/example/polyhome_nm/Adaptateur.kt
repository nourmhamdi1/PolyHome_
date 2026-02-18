package com.example.polyhome_nm
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class Adaptateur(
    private val liste: List<AppareilAffiche>,
    private val onClick: (Int) -> Unit
) : RecyclerView.Adapter<Adaptateur.Vue>() {

    class Vue(v: View) : RecyclerView.ViewHolder(v) {
        val txt: TextView = v.findViewById(R.id.txtNomVolet)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vue {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_appareil, parent, false)
        return Vue(v)
    }

    override fun getItemCount(): Int = liste.size

    override fun onBindViewHolder(holder: Vue, position: Int) {
        val a = liste[position]
        val etat = if (a.etatActif) " (actif)" else " (inactif)"
        holder.txt.text = a.nom + etat
        holder.itemView.setOnClickListener { onClick(position) }
    }
}
