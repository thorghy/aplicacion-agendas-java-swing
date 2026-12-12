package com.hector.proyecto_desin.lineas;

import java.awt.Color;

import com.hector.proyecto_desin.CategoriaTarea;
import com.hector.proyecto_desin.Tarea;

public class EscritorLinea {

    static char letraSeparadora = '~';
    // METODOS PUBLICOS

    public static String crearLinea(Tarea tarea) {
        String linea = "";

        // escribir nombre
        if (!tarea.getNombre().isEmpty()) {
            linea += tarea.getNombre();
        }

        linea += letraSeparadora;

        // escribir categoria
        if (tarea.getCategoria() != null) {
            linea += categoriaAString(tarea.getCategoria());
        }

        linea += letraSeparadora;
        

        // escribir descripcion
        if (!tarea.getDescripcion().isEmpty()) {
            linea += tarea.getDescripcion();
        }

        linea += letraSeparadora;

        // escribir estado
        linea += tarea.getEstado().getId();

        return linea;
    }

    // METODOS PRIVADOS
    private static String colorAString(Color color) {
        String s = "";

        s += color.getRed();
        s += "-";
        s += color.getBlue();
        s += "-";
        s += color.getGreen();

        return s;
    }

    private static String categoriaAString(CategoriaTarea categoria) {
        String s = "";

        s += categoria.titulo();
        s += ",";
        s += colorAString(categoria.color());

        return s;
    }

}
