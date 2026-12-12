package com.hector.proyecto_desin.gestores;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

import com.hector.proyecto_desin.Tarea;
import com.hector.proyecto_desin.lineas.EscritorLinea;
import com.hector.proyecto_desin.lineas.LectorLinea;

public class GestorTareas {
    public static ArrayList<Tarea> leerTareasArchivo(String ruta) {
        ArrayList<String> lineas = leerLineasArchivo(ruta);
        ArrayList<Tarea> tareas = new ArrayList<>();

        for (int i = 1; i < lineas.size(); i++) {

            Tarea tempTarea = new Tarea(
                    LectorLinea.leerNombre(lineas.get(i)),
                    LectorLinea.leerDescripcion(lineas.get(i)),
                    LectorLinea.leerCategoria(lineas.get(i)),
                    LectorLinea.leerEstado(lineas.get(i))
            );
            tareas.add(tempTarea);
        }
        return tareas;
    }

    public static void escribirTareasArchivo(ArrayList<Tarea> tareas, String ruta) {
        String primeraLinea = leerPrimeraLineaArchivo(ruta);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ruta))) {
            bw.write(primeraLinea);
            bw.newLine();

            for (Tarea tarea : tareas) {
                bw.write(EscritorLinea.crearLinea(tarea));
                bw.newLine();
            }
        } catch (IOException ex) {
            System.out.println(ex);
        }
    }

    public static String[] sacarTituloTareas(ArrayList<Tarea> tareas) {
        String[] nombres = new String[tareas.size()];

        for (int i = 0; i < tareas.size(); i++) {
            nombres[i] = tareas.get(i).getNombre();
        }
        return nombres;
    }

    public static ArrayList<String> leerLineasArchivo(String ruta) {
        ArrayList<String> lineas = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {

            String linea;
            while ((linea = br.readLine()) != null) {
                if (!linea.isEmpty()) {
                    lineas.add(linea);
                }
            }
        } catch (IOException ex) {
            System.out.println(ex);
        } finally {
            return lineas;
        }
    }

    public static String leerPrimeraLineaArchivo(String ruta) {
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            return br.readLine();
        } catch (IOException ex) {
            System.out.println(ex);
            return "";
        }
        
    }
}
