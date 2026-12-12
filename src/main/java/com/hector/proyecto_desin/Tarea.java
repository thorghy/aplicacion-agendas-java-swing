/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hector.proyecto_desin;

import java.awt.Color;

/**
 *
 * @author hector
 */
public class Tarea {

    private String nombre;
    private CategoriaTarea categoria;
    private String descripcion;
    private EstadoTarea estado;

    public EstadoTarea getEstado() {
        return estado;
    }

    public void setEstado(EstadoTarea estado) {
        this.estado = estado;
    }

    public Tarea(String nombre, String descripcion, EstadoTarea estado) {
        this.nombre = nombre;
        this.descripcion = descripcion;

        categoria = new CategoriaTarea("Sin categoria", Color.BLUE);
        this.estado = estado;
    }

    public Tarea(String nombre, String descripcion, CategoriaTarea categoria, EstadoTarea estado) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        
        this.categoria = categoria;
        this.estado = estado;
    }

    public void setNombre(String nombre) {
        if (nombre.equals(this.nombre)) {
            System.out.println("Introduzca un nombre diferente al actual.");
            return;
        }
        this.nombre = nombre;
    }
    
    public void setDescripcion(String descripcion) {
        if (descripcion.equals(this.descripcion)) {
            System.out.println("Introduzca una descripcion diferente a la actual.");
            return;
        }
        this.descripcion = descripcion;
    }

    public String getNombre() {
        return nombre;
    }

    public CategoriaTarea getCategoria() {
        return categoria;
    }

    

    public String getDescripcion() {
        return descripcion;
    }

    public void setCategoria(CategoriaTarea categoria) {
        this.categoria = categoria;
    }
}
