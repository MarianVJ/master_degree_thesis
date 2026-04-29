package com.appfactory.cityapp.models

enum class ReportCategory(val id: String, val displayName: String) {
    SPATII_VERZI("1", "Spații verzi"),
    INCALCARI_LOCUINTE("2", "Încălcări ale locuințelor"),
    INTRETINERE_STRAZI("3", "Întreținerea străzilor"),
    SERVICII_GUNOI("4", "Servicii de gunoi"),
    INSECTE_SI_ANIMALE("5", "Insecte și animale"),
    ALTELE("6", "Altele")
}


// Mapping ID to name
fun getCategoryNameById(id: String) = ReportCategory.values().firstOrNull { it.id == id }?.displayName ?: "Unknown"