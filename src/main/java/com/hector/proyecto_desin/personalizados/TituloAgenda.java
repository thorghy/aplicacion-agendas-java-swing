package com.hector.proyecto_desin.personalizados;

import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;

public class TituloAgenda extends JLabel {

    public TituloAgenda(String nombreAgenda) {
        super(nombreAgenda);
        setAlignmentX(JFrame.CENTER_ALIGNMENT);
        putClientProperty("FlatLaf.styleClass", "h1");
        setBorder(BorderFactory.createLineBorder(Color.gray, 3, true));
    }
}
