package com.watchjobs.model

data class CountryOption(val code: String, val name: String)

val COUNTRY_OPTIONS = listOf(
    CountryOption("BR", "Brasil"),
    CountryOption("PT", "Portugal"),
    CountryOption("US", "Estados Unidos"),
    CountryOption("CA", "Canadá"),
    CountryOption("GB", "Reino Unido"),
    CountryOption("IE", "Irlanda"),
    CountryOption("DE", "Alemanha"),
    CountryOption("NL", "Países Baixos"),
    CountryOption("ES", "Espanha"),
    CountryOption("FR", "França"),
    CountryOption("IT", "Itália"),
    CountryOption("CH", "Suíça"),
    CountryOption("AR", "Argentina"),
    CountryOption("CL", "Chile"),
    CountryOption("CO", "Colômbia"),
    CountryOption("MX", "México"),
    CountryOption("UY", "Uruguai"),
    CountryOption("AU", "Austrália"),
    CountryOption("NZ", "Nova Zelândia"),
    CountryOption("JP", "Japão")
)

fun countryName(code: String): String = COUNTRY_OPTIONS.firstOrNull { it.code.equals(code, ignoreCase = true) }?.name ?: code
