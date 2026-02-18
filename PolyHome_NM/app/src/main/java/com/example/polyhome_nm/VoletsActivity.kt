package com.example.polyhome_nm
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.polyhome_nm.api.Api

class VoletsActivity : AppCompatActivity() {
    private val liste = mutableListOf<AppareilAffiche>()
    private lateinit var adaptateur: Adaptateur
    private var token: String? = null
    private var houseId: Int = -1
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_volets)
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
        val rv = findViewById<RecyclerView>(R.id.listeVolets)
        rv.layoutManager = LinearLayoutManager(this)
        adaptateur = Adaptateur(liste) { pos -> clicVolet(pos) }
        rv.adapter = adaptateur

        btnDeco.setOnClickListener { deconnexion() }
        btnToutOuvrir.setOnClickListener { for (i in liste.indices) if (!liste[i].etatActif) clicVolet(i) }
        btnToutFermer.setOnClickListener { for (i in liste.indices) if (liste[i].etatActif) clicVolet(i) }

        chargerVolets()
    }

    private fun chargerVolets() {
        val url = "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices"

        Api().get<ReponsePeripheriques>(
            url,
            { code: Int, rep: ReponsePeripheriques? ->
                runOnUiThread {
                    if (code != 200 || rep == null) {
                        Toast.makeText(this, "erreur chargement volets : $code", Toast.LENGTH_LONG).show()
                        return@runOnUiThread
                    }
                    val volets = rep.devices.filter { it.opening != null }
                    liste.clear()
                    for (i in 0 until 6) {
                        val d = volets.getOrNull(i)
                        if (d != null) {
                            val ouvert = (d.opening ?: 0) > 0
                            liste.add(AppareilAffiche("Chambre ${i + 1}", d.id, ouvert, d.availableCommands))
                        } else {
                            liste.add(AppareilAffiche("Chambre ${i + 1}", "", false, emptyList()))
                        }
                    }
                    adaptateur.notifyDataSetChanged()
                }
            },
            token
        )
    }

    private fun clicVolet(pos: Int) {
        val a = liste[pos]
        if (a.idDevice.isEmpty()) {
            Toast.makeText(this, "volet indisponible", Toast.LENGTH_SHORT).show()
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
