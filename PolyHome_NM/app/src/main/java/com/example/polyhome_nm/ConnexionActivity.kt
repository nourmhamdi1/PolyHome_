package com.example.polyhome_nm
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.polyhome_nm.api.Api

class ConnexionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_connexion)

        val editLogin = findViewById<EditText>(R.id.editEmail)
        val editMdp = findViewById<EditText>(R.id.editMotDePasse)
        val btn = findViewById<Button>(R.id.btnConnexion)
        val txtAllerInscription = findViewById<TextView>(R.id.txtAllerInscription)

        // prefill (venant de l inscription)
        intent.getStringExtra("LOGIN_PREFILL")?.let { editLogin.setText(it) }
        intent.getStringExtra("MDP_PREFILL")?.let { editMdp.setText(it) }

        txtAllerInscription.setOnClickListener {
            startActivity(Intent(this, InscriptionActivity::class.java))
        }

        btn.setOnClickListener {
            val login = editLogin.text.toString().trim()
            val mdp = editMdp.text.toString().trim()

            if (login.isEmpty() || mdp.isEmpty()) {
                Toast.makeText(this, "remplis login et mot de passe", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val prefs = getSharedPreferences("polyhome", MODE_PRIVATE)
            prefs.edit().clear().apply()

            val urlAuth = "https://polyhome.lesmoulinsdudev.com/api/users/auth"
            val corps = CorpsConnexion(login, mdp)

            Api().post<CorpsConnexion, ReponseToken>(
                urlAuth,
                corps,
                { code: Int, rep: ReponseToken? ->
                    runOnUiThread {
                        if (code == 200 && rep != null) {
                            prefs.edit().putString("token", rep.token).apply()
                            prefs.edit().putString("nom", login).apply()
                            chargerIdMaison(rep.token)
                        } else {
                            Toast.makeText(this, "erreur connexion : $code", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            )
        }
    }

    private fun chargerIdMaison(token: String) {
        val url = "https://polyhome.lesmoulinsdudev.com/api/houses"

        Api().get<List<Maison>>(
            url,
            { code: Int, rep: List<Maison>? ->
                runOnUiThread {
                    if (code == 200 && rep != null && rep.isNotEmpty()) {
                        val houseId = rep[0].houseId

                        val prefs = getSharedPreferences("polyhome", MODE_PRIVATE)
                        prefs.edit().putInt("houseId", houseId).apply()

                        Toast.makeText(this, "id est : $houseId", Toast.LENGTH_LONG).show()

                        startActivity(Intent(this, AccueilActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this, "id introuvable : $code", Toast.LENGTH_LONG).show()
                    }
                }
            },
            token
        )
    }
}
