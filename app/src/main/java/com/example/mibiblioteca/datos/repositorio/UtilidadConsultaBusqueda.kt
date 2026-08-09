package com.example.mibiblioteca.datos.repositorio


//Variantes de busqueda para mejorar los resultados en google books.
//Se puede buscar de varias formas ejemplo: El principito o solo principito
object UtilidadConsultaBusqueda {

    fun generarConsultas(consulta: String): List<String> {
        val base = consulta.trim()
        if (base.isEmpty()) return emptyList()

        val sinArticulo = base
            .removePrefix("el ")
            .removePrefix("la ")
            .removePrefix("los ")
            .removePrefix("las ")
            .trim()

        return buildList {
            add(base)
            if (sinArticulo != base && sinArticulo.isNotBlank()) {
                add("intitle:$sinArticulo")
            }
            if (!base.contains(":")) {
                add("intitle:$base")
            }
        }.distinct()
    }
}
