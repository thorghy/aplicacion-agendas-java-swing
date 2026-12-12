package com.hector.proyecto_desin.frames;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;

import javax.help.HelpBroker;
import javax.help.HelpSet;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.hector.proyecto_desin.SetLookAndFeel;
import com.hector.proyecto_desin.gestores.GestorAgendas;

public class PantallaInicio extends JFrame implements ActionListener {
    JMenuBar menuBar;
    JPanel panelPrincipal, panelCreacion;
    JTextField inputNombreAgenda, inputRuta;
    JButton btnCrearAgenda;
    JMenuItem miVerAyuda;

    public PantallaInicio() {
        super("");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        SetLookAndFeel.setDefault();
        setIconImage(new ImageIcon(getClass().getResource("/imagenes/vaca.png")).getImage());


        // INICIO CREACION COMPONENTES
        crearMenuSuperior();

        JLabel titulo = new JLabel("Aplicacion de agendas");
        titulo.setAlignmentX(JFrame.CENTER_ALIGNMENT);
        titulo.putClientProperty("FlatLaf.styleClass", "h1");

        BoxLayout layoutFrame = new BoxLayout(getContentPane(), BoxLayout.Y_AXIS);
        setLayout(layoutFrame);

        panelPrincipal = new JPanel(new BorderLayout());

        add(titulo);
        add(panelPrincipal);

        crearPanelAcciones();

        crearPanelCreacion();
        configurarJavaHelp();

        // FIN CREACION COMPONENTES

        setSize(500, 300);
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    private void crearPanelAcciones() {
        JPanel panelAcciones = new JPanel();

        BoxLayout layout = new BoxLayout(panelAcciones, BoxLayout.X_AXIS);
        panelAcciones.setLayout(layout);

        panelAcciones.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 20));

        JLabel infoAbrirAgenda = new JLabel("Si desea abrir una agenda ya existente:                                ");

        JButton abrirAgenda = new JButton("Abrir agenda");
        abrirAgenda.setActionCommand("abrirAgenda");
        abrirAgenda.addActionListener(this);

        panelAcciones.add(infoAbrirAgenda);
        panelAcciones.add(abrirAgenda);

        panelPrincipal.add(panelAcciones, BorderLayout.NORTH);
    }

    private void crearPanelCreacion() {
        panelCreacion = new JPanel(new GridLayout(5, 1));
        //panelCreacion.setBackground(Color.RED);
        panelCreacion.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 20));

        JLabel crearAgendaInfo = new JLabel("O crear una agenda nueva");
        inputNombreAgenda = new JTextField("Nombre de la agenda");

        JPanel panelRuta = new JPanel(new BorderLayout());
        inputRuta = new JTextField("Ruta de la agenda", 30);

        JButton btnRuta = new JButton("Examinar");
        btnRuta.setActionCommand("seleccionarRuta");
        btnRuta.addActionListener(this);

        btnCrearAgenda = new JButton("Crear");
        btnCrearAgenda.addActionListener(this);
        btnCrearAgenda.setActionCommand("crearAgenda");
        btnCrearAgenda.setEnabled(false);

        panelRuta.add(inputRuta, BorderLayout.WEST);
        panelRuta.add(btnRuta, BorderLayout.EAST);

        panelCreacion.add(crearAgendaInfo);
        panelCreacion.add(inputNombreAgenda);
        panelCreacion.add(panelRuta);
        panelCreacion.add(btnCrearAgenda);

        panelPrincipal.add(panelCreacion, BorderLayout.CENTER);
    }

    private void crearMenuSuperior() {
        menuBar = new JMenuBar();

        JMenu menuOpciones = new JMenu("Opciones");
        menuOpciones.setMnemonic('O');

        JMenu mTema = new JMenu("Tema");

        ButtonGroup cbTema = new ButtonGroup();
        JRadioButtonMenuItem rbClaro = new JRadioButtonMenuItem("Claro", true);
        rbClaro.addActionListener(this);
        rbClaro.setActionCommand("claro");

        JRadioButtonMenuItem rbOscuro = new JRadioButtonMenuItem("Oscuro");
        rbOscuro.addActionListener(this);
        rbOscuro.setActionCommand("oscuro");

        cbTema.add(rbClaro);
        cbTema.add(rbOscuro);

        mTema.add(rbClaro);
        mTema.add(rbOscuro);

        JMenuItem miSalir = new JMenuItem("Salir");
        miSalir.addActionListener(this);
        miSalir.setActionCommand("salir");

        menuOpciones.add(mTema);
        menuOpciones.addSeparator();
        menuOpciones.add(miSalir);
        
        // menu ayuda
        JMenu menuAyuda = new JMenu("Ayuda");
        menuOpciones.setMnemonic('Y');

        miVerAyuda = new JMenuItem("Ver la ayuda", new ImageIcon(getClass().getResource("/imagenes/ayuda.png")));
        
        menuAyuda.add(miVerAyuda);

        ///////
        menuBar.add(menuOpciones);
        menuBar.add(Box.createHorizontalGlue()); 
        menuBar.add(menuAyuda);

        setJMenuBar(menuBar);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        switch (ae.getActionCommand()) {
            case "salir" -> confirmarSalir();
            case "claro", "oscuro" -> SetLookAndFeel.set(ae.getActionCommand());
            case "seleccionarRuta" -> seleccionarRuta();
            case "crearAgenda" -> GestorAgendas.crearAgenda(this, inputRuta.getText(), inputNombreAgenda.getText());
            case "abrirAgenda" -> GestorAgendas.abrirAgenda(this);
            default -> System.out.println("Comando no reconocido");
        }
    }

    private void confirmarSalir() {
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Desea cerrar el programa?", "Confirmación de cerrar",
                JOptionPane.YES_NO_OPTION);

        if (respuesta == 0)
            System.exit(0);
    }

    private void seleccionarRuta() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Archivo de texto (*.txt)", "txt"));
        int opcion = fileChooser.showOpenDialog(this);

        if (opcion == JFileChooser.APPROVE_OPTION) {
            String nombreArchivo = fileChooser.getSelectedFile().getAbsolutePath();
            inputRuta.setText(nombreArchivo);
            btnCrearAgenda.setEnabled(true);
        }
    }


    private void configurarJavaHelp() {
        try {
            URL hsURL = getClass().getResource("/help/helpset.hs"); // escribo la URL directamente porque estoy usando Maven y no me deja de la manera que pone en el pdf

            HelpSet helpset = new HelpSet(getClass().getClassLoader(), hsURL);
            HelpBroker hb = helpset.createHelpBroker();
            hb.setSize(new Dimension(900, 650));
            hb.setLocation(null);

            hb.enableHelpOnButton(miVerAyuda, "inicio", helpset);

        } catch (Exception ex) {
            System.out.println(ex);
        }       
    }
}
