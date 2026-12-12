package com.hector.proyecto_desin.gestores;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.hector.proyecto_desin.Agenda;
import com.hector.proyecto_desin.frames.PantallaPrincipal;

public class GestorAgendas {
    public static void abrirAgenda(JFrame frameActual) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Archivo de texto (*.txt)", "txt"));
        int opcion = fileChooser.showOpenDialog(frameActual);

        if (opcion == JFileChooser.APPROVE_OPTION) {
            File archivo = new File(fileChooser.getSelectedFile().getAbsolutePath());

            Agenda agenda = new Agenda(sacarNombreAgenda(archivo), archivo.getAbsolutePath());
            System.out.println(sacarNombreAgenda(archivo));
            new PantallaPrincipal(agenda);
            frameActual.dispose();
        }
    }

    public static String sacarNombreAgenda(File archivo) {
        String nombre = "";
        try (FileReader fr = new FileReader(archivo)) {
            int valor = fr.read();

            while (valor != -1 && (char) valor != ':') {
                nombre += (char) valor;

                valor = fr.read();
            }

        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        } finally {
            return nombre;
        }
    }

    public static void escribirDatosAgenda(File archivo, String nombre) {
        ArrayList<String> datosAgenda = new ArrayList<>();

        LocalDate hoy = LocalDate.now();
        String fechaHoy = String.format("%d/%d/%d", hoy.getDayOfMonth(), hoy.getMonthValue(), hoy.getYear());

        datosAgenda.add(nombre);
        datosAgenda.add(fechaHoy);

        try (FileWriter fw = new FileWriter(archivo)) {
            fw.write(nombre);
            fw.write(":");
            fw.write(fechaHoy);
            fw.write("\n");

        } catch (IOException ex) {
            System.out.println();
        }
    }

    public static void crearAgenda(JFrame frameActual, String ruta, String nombreAgenda) {
        File archivo = new File(ruta);

        try {
            if (!archivo.createNewFile()) {
                int respuesta = JOptionPane.showConfirmDialog(frameActual,
                        "El archivo que ha seleccionado ya existe. ¿Desea sobreescribirlo?",
                        "Confirmación de sobreescritura",
                        JOptionPane.YES_NO_OPTION);

                if (respuesta == 0) {
                    Files.writeString(archivo.toPath(), ""); // esto igual esta mal
                } else if (respuesta == 1) {
                    return;
                }
            }

            GestorAgendas.escribirDatosAgenda(archivo, nombreAgenda);

            Agenda agenda = new Agenda(nombreAgenda, archivo.getAbsolutePath());
            new PantallaPrincipal(agenda);
            frameActual.dispose();
            // TERMINAR: ABRIR MENU PRINCIPAL DE AGENDA
        } catch (Exception e) {
            System.out.println("Error al abrir o crear agenda: " + e);
        }
    }
}