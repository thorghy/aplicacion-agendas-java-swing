package com.hector.proyecto_desin;

import javax.swing.UIManager;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

public class SetLookAndFeel {
    static String temaActual = "claro";

    public static void setDefault() {
        try {
            
            switch (temaActual) {
                case "claro" -> UIManager.setLookAndFeel(new FlatLightLaf());
                case "oscuro" -> UIManager.setLookAndFeel(new FlatDarkLaf());
            }
            FlatLaf.updateUI();
        } catch (Exception ex) {
            System.out.println("No se pudo aplicar el SetLookAndFeel");
        }
    }

    public static void set(String tema) {
        try {
            switch (tema) {
                case "claro" -> {
                    UIManager.setLookAndFeel(new FlatLightLaf());
                    temaActual = tema;
                }
                case "oscuro" -> {
                    UIManager.setLookAndFeel(new FlatDarkLaf());
                    temaActual = tema;
                }
            }
            FlatLaf.updateUI();
        } catch (Exception ex) {
            System.out.println("No se pudo aplicar el SetLookAndFeel");
        }
    }
}
