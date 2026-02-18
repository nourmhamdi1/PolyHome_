package com.example.polyhome_nm
object OutilsCommande {
    private fun trouver(cmds: List<String>, mots: List<String>): String? {
        for (c in cmds) {
            val cc = c.lowercase()
            if (mots.any { cc.contains(it) }) return c
        }
        return null
    }

    fun commandeOuvrir(cmds: List<String>): String? {
        return trouver(cmds, listOf("open", "up", "raise", "ouvrir")) ?: cmds.firstOrNull()
    }
    fun commandeFermer(cmds: List<String>): String? {
        return trouver(cmds, listOf("close", "down", "lower", "fermer")) ?: cmds.lastOrNull()
    }
    fun commandeAllumer(cmds: List<String>): String? {
        return trouver(cmds, listOf("on", "start", "enable", "allumer")) ?: cmds.firstOrNull()
    }
    fun commandeEteindre(cmds: List<String>): String? {
        return trouver(cmds, listOf("off", "stop", "disable", "eteindre")) ?: cmds.lastOrNull()
    }
}
