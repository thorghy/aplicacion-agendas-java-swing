package com.hector.proyecto_desin;

public enum EstadoTarea {
    SIN_HACER(0),
    HACIENDO(1),
    HECHA(2);

    private final int id;

    private EstadoTarea(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public static EstadoTarea idACampo(int id) {
        for (EstadoTarea estado : EstadoTarea.values()) {
            if (estado.getId() == id) {
                return estado;
            }
        }
        throw new IllegalArgumentException("ID de estado no válido: " + id);
    }
}