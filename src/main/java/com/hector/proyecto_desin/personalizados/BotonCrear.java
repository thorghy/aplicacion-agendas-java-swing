package com.hector.proyecto_desin.personalizados;

import java.awt.Color;

import javax.swing.JButton;

public class BotonCrear extends JButton {
    public BotonCrear(String text) {
        super(text);
        setForeground(new Color(0,230,0));
        setBorderPainted(false);
        setFont(getFont().deriveFont(18f));
    }
}
