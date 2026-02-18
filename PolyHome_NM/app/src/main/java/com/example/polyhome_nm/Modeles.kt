package com.example.polyhome_nm
data class CorpsInscription(val login: String, val password: String)
data class CorpsConnexion(val login: String, val password: String)
data class ReponseToken(val token: String)

data class Maison(val houseId: Int, val owner: Boolean)
data class ReponsePeripheriques(val devices: List<Peripherique>)
data class Peripherique(
    val id: String,
    val type: String,
    val availableCommands: List<String>,
    val opening: Int? = null,
    val power: Int? = null
)

data class CorpsCommande(val command: String)

data class AppareilAffiche(
    val nom: String,
    val idDevice: String,
    var etatActif: Boolean,
    val commandes: List<String>
)

