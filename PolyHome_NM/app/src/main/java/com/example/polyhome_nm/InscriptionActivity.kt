package com.example.polyhome_nm
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.polyhome_nm.api.Api

class InscriptionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inscription)

        val editLogin = findViewById<EditText>(R.id.editEmail)
        val editMdp = findViewById<EditText>(R.id.editMotDePasse)
        val editConf = findViewById<EditText>(R.id.editConfirmerMotDePasse)
        val btn = findViewById<Button>(R.id.btnInscription)
        val txtAllerConnexion = findViewById<TextView>(R.id.txtAllerConnexion)

        txtAllerConnexion.setOnClickListener { finish() }

        btn.setOnClickListener {
            val login = editLogin.text.toString().trim()
            val mdp = editMdp.text.toString().trim()
            val conf = editConf.text.toString().trim()

            if (login.isEmpty() || mdp.isEmpty() || conf.isEmpty()) {
                Toast.makeText(this, "remplis tous les champs", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (mdp != conf) {
                Toast.makeText(this, "mots de passe différents", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val url = "https://polyhome.lesmoulinsdudev.com/api/users/register"
            val corps = CorpsInscription(login, mdp)

            Api().post(url, corps, { code: Int ->
                runOnUiThread {
                    if (code == 200) {
                        Toast.makeText(this, "compte créé ", Toast.LENGTH_SHORT).show()

                        // le login et mdp à la connexion
                        val i = Intent(this, ConnexionActivity::class.java)
                        i.putExtra("LOGIN_PREFILL", login)
                        i.putExtra("MDP_PREFILL", mdp)
                        startActivity(i)
                        finish()
                    } else if (code == 409) {
                        Toast.makeText(this, "login déjà utilisé (409)", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this, "erreur inscription : $code", Toast.LENGTH_LONG).show()
                    }
                }
            })
        }
    }
}
