package com.hector.proyecto_desin.lineas;

import java.awt.Color;

import com.hector.proyecto_desin.CategoriaTarea;
import com.hector.proyecto_desin.EstadoTarea;

/*
INDICES DE CAMPOS:
Nombre: 0
Categoria: 1
Descripcion: 2
Estado: 3
*/

public class LectorLinea {
    static char letraSeparadora = '~';

    // METODOS PUBLICOS

    public static String leerNombre(String linea) {
        return getCampoString(linea, 0);
    }

    public static CategoriaTarea leerCategoria(String linea) {
        return getCategoria(linea, getIndexCampo(1, linea));
    }
    
    public static String leerDescripcion(String linea) {
        return getCampoString(linea, getIndexCampo(2, linea));
    }

    public static EstadoTarea leerEstado(String linea) {
        return getEstado(linea, getIndexCampo(3, linea));
    }

    // METODOS PRIVADOS

    private static int getIndexCampo(int campo, String linea) {
        char[] letras = linea.toCharArray();
        
        int contador = campo;
        for (int i = 0; i < letras.length; i++) {
            if (contador == 0) {
                return i;
            }

            if (letras[i] == letraSeparadora) {
                contador--;
            }
        }
        return -1;
    }

    private static String getCampoString(String linea, int indexCampo) {
        
        String campo = aislarCampo(linea, indexCampo);
        return campo;
    }

    private static EstadoTarea getEstado(String linea, int indexCampo) {
        char numeroChar = linea.toCharArray()[indexCampo];
        String numeroString = String.valueOf(numeroChar);
        int numeroInt = Integer.parseInt(numeroString);
        return EstadoTarea.idACampo(numeroInt);
    }

    // sin usar de momento
    /*
    private static boolean getCampoBoolean(String linea, int indexCampo) {
        String campo = "";
        char[] letras = linea.toCharArray();

        for (int i = indexCampo; i < letras.length; i++) {
            campo += letras[i];
        }

        if (campo.equals("true")) {
                return true;
            } else if (campo.equals("false")) {
                return false;
        }
        return false;
    }
     */

    private static Color stringAColor(String campo) {
        int[] rgb = new int[3];
        String[] numerosRGB = campo.split("-");
        
        for (int i = 0; i < numerosRGB.length; i++) {
            rgb[i] = Integer.parseInt(numerosRGB[i]);
        }

        return new Color(rgb[0],rgb[1],rgb[2]);
    }

    private static CategoriaTarea getCategoria(String linea, int indexCampo) {
        String campo = aislarCampo(linea, indexCampo);
        if (campo.isEmpty()) return new CategoriaTarea("Sin categoria", Color.BLUE);
        
        String[] partesCategoria = campo.split(",");

        CategoriaTarea categoria = new CategoriaTarea(partesCategoria[0], stringAColor(partesCategoria[1]));

        return categoria;
    }

    private static String aislarCampo(String linea, int indexCampo) {
        String campo = "";
        char[] letras = linea.toCharArray();

        for (int i = indexCampo; i < letras.length; i++) {
            if (letras[i] == letraSeparadora) {
                return campo;
            }
            campo += letras[i];
        }

        return campo;
    }
}
