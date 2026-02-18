package com.example.polyhome_nm
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.polyhome_nm.api.Api

class PortesActivity : AppCompatActivity() {

    private val liste = mutableListOf<AppareilAffiche>()
    private lateinit var adaptateur: Adaptateur

    private var token: String? = null
    private var houseId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_portes)

        val prefs = getSharedPreferences("polyhome", MODE_PRIVATE)
        token = prefs.getString("token", null)
        houseId = prefs.getInt("houseId", -1)

        if (token == null || houseId == -1) {
            Toast.makeText(this, "token/id manquant", Toast.LENGTH_SHORT).show()
            deconnexion()
            return
        }

        val btnDeco = findViewById<Button>(R.id.btnDeconnexion)
        val btnToutOuvrir = findViewById<Button>(R.id.btnToutOuvrir)
        val btnToutFermer = findViewById<Button>(R.id.btnToutFermer)

        val rv = findViewById<RecyclerView>(R.id.listePortes)
        rv.layoutManager = LinearLayoutManager(this)
        adaptateur = Adaptateur(liste) { pos -> clicPorte(pos) }
        rv.adapter = adaptateur
        btnDeco.setOnClickListener { deconnexion() }
        btnToutOuvrir.setOnClickListener { for (i in liste.indices) if (!liste[i].etatActif) clicPorte(i) }
        btnToutFermer.setOnClickListener { for (i in liste.indices) if (liste[i].etatActif) clicPorte(i) }
        chargerPortes()
    }

    private fun chargerPortes() {
        val url = "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices"

        Api().get<ReponsePeripheriques>(
            url,
            { code: Int, rep: ReponsePeripheriques? ->
                runOnUiThread {
                    if (code != 200 || rep == null) {
                        Toast.makeText(this, "erreur chargement portes : $code", Toast.LENGTH_LONG).show()
                        return@runOnUiThread
                    }
                    val portes = rep.devices.filter { it.opening != null }.take(2)
                    liste.clear()
                    for (i in 0 until 2) {
                        val d = portes.getOrNull(i)
                        if (d != null) {
                            val ouverte = (d.opening ?: 0) > 0
                            liste.add(AppareilAffiche("Garage ${i + 1}", d.id, ouverte, d.availableCommands))
                        } else {
                            liste.add(AppareilAffiche("Garage ${i + 1}", "", false, emptyList()))
                        }
                    }

                    adaptateur.notifyDataSetChanged()
                }
            },
            token
        )
    }

    private fun clicPorte(pos: Int) {
        val a = liste[pos]
        if (a.idDevice.isEmpty()) {
            Toast.makeText(this, "porte indisponible", Toast.LENGTH_SHORT).show()
            return
        }

        val urlCmd = "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices/${a.idDevice}/command"
        val cmd = if (a.etatActif) {
            OutilsCommande.commandeFermer(a.commandes)
        } else {
            OutilsCommande.commandeOuvrir(a.commandes)
        }

        if (cmd == null) {
            Toast.makeText(this, "commande introuvable", Toast.LENGTH_SHORT).show()
            return
        }
        Api().post(urlCmd, CorpsCommande(cmd), { code: Int ->
            runOnUiThread {
                if (code == 200) {
                    a.etatActif = !a.etatActif
                    adaptateur.notifyDataSetChanged()
                } else {
                    Toast.makeText(this, "erreur commande : $code", Toast.LENGTH_LONG).show()
                }
            }
        }, token)
    }

    private fun deconnexion() {
        getSharedPreferences("polyhome", MODE_PRIVATE).edit().clear().apply()
        startActivity(Intent(this, ConnexionActivity::class.java))
        finish()
    }
}
