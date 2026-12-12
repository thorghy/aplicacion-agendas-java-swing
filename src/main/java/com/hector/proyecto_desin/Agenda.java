package com.hector.proyecto_desin;

import java.awt.Color;
import java.util.ArrayList;

public class Agenda {
    private String nombreAgenda;
    private final String ruta;
    private ArrayList<Tarea> tareas;
    private String[] nombreTareas;

    public Agenda(String nombreAgenda, String ruta) {
        this.nombreAgenda = nombreAgenda;
        this.ruta = ruta;
        this.tareas = new ArrayList<>();
    }

    public String getNombreAgenda() {
        return nombreAgenda;
    }

    public void setNombreAgenda(String nombreAgenda) {
        this.nombreAgenda = nombreAgenda;
    }

    public ArrayList<Tarea> getTareas() {
        return tareas;
    }

    public void setTareas(ArrayList<Tarea> tareas) {
        this.tareas = tareas;
    }

    public void anadirTareaAlPrincipio(Tarea tarea) {
        this.tareas.add(0, tarea);
    }

    public void borrarTareaPorIndex(int index) {
        this.tareas.remove(index);
    }

    public String[] getNombreTareas() {
        return nombreTareas;
    }

    public void setNombreTareas(String[] nombreTareas) {
        this.nombreTareas = nombreTareas;
    }

    public String getRuta() {
        return ruta;
    }

    public ArrayList<String> getCategoriasDisponibles() {
        ArrayList<String> tempCategorias = new ArrayList<>();

        for (Tarea tarea : tareas) {
            if (!tempCategorias.contains(tarea.getCategoria().titulo())) {
                tempCategorias.add(tarea.getCategoria().titulo());

            }
        } 

        return tempCategorias;
    }

    public CategoriaTarea buscarCategoriaPorTitulo(String titulo) {
        CategoriaTarea categoria;
        for (Tarea tarea : tareas) {
            categoria = tarea.getCategoria();

            if (categoria.titulo().equals(titulo)) {
                return categoria;
            }
        }
        return new CategoriaTarea(titulo, Color.blue);
    }
}
