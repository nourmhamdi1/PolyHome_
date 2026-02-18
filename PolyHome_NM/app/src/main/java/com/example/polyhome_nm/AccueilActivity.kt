package com.example.polyhome_nm
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.polyhome_nm.api.Api

class AccueilActivity : AppCompatActivity() {

    private var token: String? = null
    private var houseId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_accueil)

        val prefs = getSharedPreferences("polyhome", MODE_PRIVATE)
        token = prefs.getString("token", null)
        houseId = prefs.getInt("houseId", -1)

        val txtSalut = findViewById<TextView>(R.id.txtSalut)
        val btnDeconnexion = findViewById<Button>(R.id.btnDeconnexion)

        val cardVolets = findViewById<CardView>(R.id.cardVolets)
        val cardLumieres = findViewById<CardView>(R.id.cardLumieres)
        val cardPortes = findViewById<CardView>(R.id.cardPortes)

        val btnModeNuit = findViewById<Button>(R.id.btnModeNuit)
        val btnModeJour = findViewById<Button>(R.id.btnModeJour)

        val nom = prefs.getString("nom", "Utilisateur") ?: "Utilisateur"
        txtSalut.text = "Salut $nom"

        // navigation
        cardVolets.setOnClickListener { startActivity(Intent(this, VoletsActivity::class.java)) }
        cardLumieres.setOnClickListener { startActivity(Intent(this, LumieresActivity::class.java)) }
        cardPortes.setOnClickListener { startActivity(Intent(this, PortesActivity::class.java)) }

        // mode nuit / jour
        btnModeJour.setOnClickListener { modeJour() }
        btnModeNuit.setOnClickListener { modeNuit() }

        // déconnexion
        btnDeconnexion.setOnClickListener {
            prefs.edit().clear().apply()
            Toast.makeText(this, "déconnecté", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, ConnexionActivity::class.java))
            finish()
        }
    }

    private fun modeJour() {
        if (token == null || houseId == -1) {
            Toast.makeText(this, "token/id manquant", Toast.LENGTH_SHORT).show()
            return
        }
        Toast.makeText(this, "mode jour...", Toast.LENGTH_SHORT).show()

        // ouvrir volets et eteindre lumières
        envoyerCommandePourType("volet", ouvrir = true)
        envoyerCommandePourType("lumiere", ouvrir = false)
    }

    private fun modeNuit() {
        if (token == null || houseId == -1) {
            Toast.makeText(this, "token/id manquant", Toast.LENGTH_SHORT).show()
            return
        }
        Toast.makeText(this, "mode nuit...", Toast.LENGTH_SHORT).show()

        // fermer volets et allumer lumieres
        envoyerCommandePourType("volet", ouvrir = false)
        envoyerCommandePourType("lumiere", ouvrir = true)
    }
    private fun envoyerCommandePourType(type: String, ouvrir: Boolean) {
        val urlDevices = "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices"

        Api().get<ReponsePeripheriques>(
            urlDevices,
            { code: Int, rep: ReponsePeripheriques? ->
                runOnUiThread {
                    if (code != 200 || rep == null) {
                        Toast.makeText(this, "erreur devices : $code", Toast.LENGTH_LONG).show()
                        return@runOnUiThread
                    }

                    val liste = if (type == "volet") {
                        rep.devices.filter { it.opening != null }.take(6)
                    } else {
                        rep.devices.filter { it.power != null }.take(6)
                    }

                    for (d in liste) {
                        val cmd = if (type == "volet") {
                            if (ouvrir) OutilsCommande.commandeOuvrir(d.availableCommands)
                            else OutilsCommande.commandeFermer(d.availableCommands)
                        } else {
                            if (ouvrir) OutilsCommande.commandeAllumer(d.availableCommands)
                            else OutilsCommande.commandeEteindre(d.availableCommands)
                        }

                        if (cmd != null) {
                            envoyerCommande(d.id, cmd)
                        }
                    }
                }
            },
            token
        )
    }

    private fun envoyerCommande(idDevice: String, cmd: String) {

        val urlCmd = "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices/$idDevice/command"

        Api().post(urlCmd, CorpsCommande(cmd), { _: Int -> }, token)
    }
}
