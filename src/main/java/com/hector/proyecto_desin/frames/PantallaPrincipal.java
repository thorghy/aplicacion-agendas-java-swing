package com.hector.proyecto_desin.frames;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;

import javax.help.HelpBroker;
import javax.help.HelpSet;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButton;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;

import com.hector.proyecto_desin.Agenda;
import com.hector.proyecto_desin.CategoriaTarea;
import com.hector.proyecto_desin.EstadoTarea;
import com.hector.proyecto_desin.SetLookAndFeel;
import com.hector.proyecto_desin.Tarea;
import com.hector.proyecto_desin.gestores.GestorTareas;
import com.hector.proyecto_desin.personalizados.BotonCrear;
import com.hector.proyecto_desin.personalizados.TituloAgenda;

public class PantallaPrincipal extends JFrame implements ActionListener {
    private final Agenda AGENDA;
    JMenuBar menuBar;
    JPanel panelContenido;
    JList<String> listadoTareas;
    
    int tareaSeleccionada = -1;
    boolean editando = false;
    boolean ignorarAvisos = false;

    // panel tarea
    JPanel panelTarea;
    JLabel lblTituloTarea;
    JTextArea taTarea;
    JComboBox<String> cbCategorias;

    JRadioButton rbTareaSinHacer = new JRadioButton("Sin hacer");
    JRadioButton rbTareaHaciendo = new JRadioButton("Haciendo");
    JRadioButton rbTareaHecha = new JRadioButton("Hecha");

    JPopupMenu popupDescripcion;
    JButton btnBorrar;

    // menu ayuda
    JMenuItem miVerAyuda;

    JRadioButton[] arr_rbEstadoTareas = new JRadioButton[] { rbTareaSinHacer, rbTareaHaciendo, rbTareaHecha };

    public PantallaPrincipal(Agenda agenda) {
        super("");
        this.AGENDA = agenda;
        setIconImage(new ImageIcon(getClass().getResource("/imagenes/vaca.png")).getImage());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        SetLookAndFeel.setDefault();

        // INICIO CREACION COMPONENTES
        crearMenuSuperior();

        TituloAgenda tituloAgenda = new TituloAgenda(AGENDA.getNombreAgenda());

        panelContenido = new JPanel(new GridLayout(1, 2));

        BoxLayout layoutFrame = new BoxLayout(getContentPane(), BoxLayout.Y_AXIS);
        setLayout(layoutFrame);

        add(tituloAgenda);
        add(panelContenido);

        crearMenulistadoTareas();
        JPanel separador = new JPanel();
        separador.setSize(MAXIMIZED_VERT, 5);

        crearMenuTarea();
        crearPopup();

        configurarJavaHelp();
        // FIN CREACION COMPONENTES

        setSize(1000, 700);
        setLocationRelativeTo(null);
        setResizable(true);
        setVisible(true);
    }

    private void crearMenulistadoTareas() {
        JPanel panelListadoTareas = new JPanel(new BorderLayout(10, 10));
        panelListadoTareas.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // TITULO
        JLabel titulo = new JLabel("Mis tareas");
        titulo.setFont(titulo.getFont().deriveFont(22f));

        // LISTADO
        listadoTareas = new JList<>();
        listadoTareas.putClientProperty("FlatLaf.style", "cellMargins: 4,8,4,8");
        listadoTareas.setFont(listadoTareas.getFont().deriveFont(18f));
        
        listadoTareas.addMouseListener(new MouseAdapter() {
            
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    int tareaIndex = listadoTareas.locationToIndex(e.getPoint());
                    if (tareaIndex != -1) {
                        seleccionarTarea(tareaIndex);
                    }
                }
                
            }
        });
        
        JScrollPane scrollListaTareas = new JScrollPane(listadoTareas);
        // BOTON NUEVA TAREA
        JPanel panelBotones = new JPanel(new FlowLayout());
        BotonCrear btnNuevaTarea = new BotonCrear("Nueva tarea (+)");
        btnNuevaTarea.addActionListener(e -> seleccionarTarea(-2)); // al seleccior la tarea -2, el programa se refiere
                                                                    // en realidad a seleccionar una nueva tarea desde 0
                                                                    // (se puede ver en el metodo cargarTarea())

        panelBotones.add(btnNuevaTarea);

        ///////

        panelListadoTareas.add(titulo, BorderLayout.NORTH);
        panelListadoTareas.add(scrollListaTareas, BorderLayout.CENTER);
        panelListadoTareas.add(panelBotones, BorderLayout.SOUTH);

        actualizarlistadoTareas();

        panelContenido.add(panelListadoTareas, BorderLayout.WEST);
    }

    private void borrarTarea() {
        if (tareaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "No hay ninguna tarea seleccionada", "Error al borrar tarea",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int respuesta = 0;
        if (!ignorarAvisos) {
            respuesta = JOptionPane.showConfirmDialog(this, "Está a punto de borrar una tarea",
                "Confirmar borrar tarea", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        }

        if (respuesta == 0) { // usuario responde si: borrar tarea
            AGENDA.borrarTareaPorIndex(tareaSeleccionada);

            GestorTareas.escribirTareasArchivo(AGENDA.getTareas(), AGENDA.getRuta());
            actualizarlistadoTareas();
            panelTarea.setVisible(false);

            editando = false;
            tareaSeleccionada = -1;
            listadoTareas.clearSelection();
        }
    }

    private void actualizarTareas() {
        AGENDA.setTareas(GestorTareas.leerTareasArchivo(AGENDA.getRuta()));
        AGENDA.setNombreTareas(GestorTareas.sacarTituloTareas(AGENDA.getTareas()));

        listadoTareas.setListData(AGENDA.getNombreTareas());
    }

    private void seleccionarTarea(int indexTarea) {

        if (tareaSeleccionada == indexTarea)
            return; // no hacer nada si la tarea que se selecciona es la actual

        if (tareaSeleccionada != -1 && !editando) { // determinar si la tarea se está editando o no
            editando = estaEditando();
        }

        if (editando) {
            int respuesta = 1;
            if (!ignorarAvisos) {
                respuesta = JOptionPane.showConfirmDialog(this,
                        "¿Quiere guardar los cambios? Sino perderá todos los cambios sin guardar.",
                        "Confirmar descarte de cambios", JOptionPane.YES_NO_CANCEL_OPTION);
            }

            switch (respuesta) { // pregunta si el usuario quiere guardar los cambios (0), descartarlos (1) o
                                 // cancelar (2)
                case 0 -> guardarTarea(tareaSeleccionada); // SI
                case 1 -> { // descartar cambios
                    tareaSeleccionada = indexTarea;
                    editando = false;
                }
                case 2 -> { // CANCELAR
                    return;
                }
            }
        }
        cargarTarea(indexTarea);
    }

    private void crearTareaVacia() {
        String nuevoNombreTarea = JOptionPane.showInputDialog(this, "Introduzca el nombre de la nueva tarea.",
                "Creación de tarea nueva", JOptionPane.QUESTION_MESSAGE);

        while (nuevoNombreTarea.trim().isEmpty()) {
            nuevoNombreTarea = JOptionPane.showInputDialog(this,
                    "El nombre de la tarea no puede estár vacío. Introduzca el nombre de la nueva tarea.",
                    "Creación de tarea nueva", JOptionPane.WARNING_MESSAGE);
        }

        lblTituloTarea.setText(nuevoNombreTarea.trim());
        taTarea.setText("");

        btnBorrar.setVisible(false);
        panelTarea.setVisible(true);
        rbTareaSinHacer.setSelected(true);

        editando = true;
        tareaSeleccionada = -2;
        listadoTareas.clearSelection();
    }

    private void guardarTarea(int indexTarea) {

        if (indexTarea != -2) { // sobreescribir la tarea si existe
            AGENDA.borrarTareaPorIndex(indexTarea);
        }

        AGENDA.anadirTareaAlPrincipio(montarTarea());

        GestorTareas.escribirTareasArchivo(AGENDA.getTareas(), AGENDA.getRuta());
        actualizarlistadoTareas();

        editando = false;
        tareaSeleccionada = 0;
        listadoTareas.setSelectedIndex(0);
    }

    // devuelve true si la tarea abierta ha sido editada sin guardar
    private boolean estaEditando() {

        Tarea tareaOriginal = AGENDA.getTareas().get(tareaSeleccionada);

        if (!tareaOriginal.getNombre().equals(lblTituloTarea.getText())) {
            return true;
        }

        if (!tareaOriginal.getDescripcion().equals(taTarea.getText())) {
            return true;
        }

        if (tareaOriginal.getEstado() != getSeleccionEstado()) {
            return true;
        }

        String tituloCategoria = tareaOriginal.getCategoria().titulo();
        if (!tituloCategoria.equals(cbCategorias.getSelectedItem().toString())) {
            return true;
        }

        return false;
    }

    private Tarea montarTarea() {
        String titulo = lblTituloTarea.getText();
        String desc = taTarea.getText();
        EstadoTarea estado = getSeleccionEstado();

        String nombreCategoria = cbCategorias.getSelectedIndex() != -1 ? cbCategorias.getSelectedItem().toString() : "Sin categoria";
        CategoriaTarea categoria = AGENDA.buscarCategoriaPorTitulo(nombreCategoria);

        return new Tarea(titulo, desc, categoria, estado);
    }

    private EstadoTarea getSeleccionEstado() {
        if (rbTareaHecha.isSelected()) { // determina el estado de la tarea a según la seleccion de los radiobuttons
            return EstadoTarea.HECHA;
        } else if (rbTareaHaciendo.isSelected()) {
            return EstadoTarea.HACIENDO;
        } else {
            return EstadoTarea.SIN_HACER;
        }
    }

    // muestra la tarea seleccionada
    private void cargarTarea(int indexTarea) {
        if (indexTarea == -2) {
            crearTareaVacia();
        } else {
            Tarea tarea = AGENDA.getTareas().get(indexTarea);

            lblTituloTarea.setText(tarea.getNombre());
            taTarea.setText(tarea.getDescripcion());

            // rellenar combobox con las categorías y selecciona la actual
            rellenarComboBoxCategoria();
            cbCategorias.setSelectedItem(tarea.getCategoria().titulo());

            // mostrar estado de la tarea
            arr_rbEstadoTareas[tarea.getEstado().getId()].setSelected(true);

            tareaSeleccionada = indexTarea;
            panelTarea.setVisible(true);
            btnBorrar.setVisible(true);
        }
    }

    private void rellenarComboBoxCategoria() {
        cbCategorias.removeAllItems();
        for (String categoria : AGENDA.getCategoriasDisponibles()) {
            cbCategorias.addItem(categoria);
        }
    }

    private void actualizarlistadoTareas() {
        actualizarTareas();
        listadoTareas.setListData(AGENDA.getNombreTareas());

        System.out.println("Tareas actualizadas.");
    }

    private void crearMenuTarea() {
        panelTarea = new JPanel(new BorderLayout(0, 20));
        panelTarea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel pElementos = new JPanel(new BorderLayout());

        // Título (izquierda) y botón cerrar (derecha)
        JPanel pTituloYCerrar = new JPanel(new BorderLayout());
        lblTituloTarea = new JLabel("Nombre tarea");
        lblTituloTarea.setFont(lblTituloTarea.getFont().deriveFont(22f));

        JButton cerrarTarea = new JButton("X");
        cerrarTarea.setFont(cerrarTarea.getFont().deriveFont(22f));
        cerrarTarea.addActionListener(e -> cerrarTarea());

        pTituloYCerrar.add(lblTituloTarea, BorderLayout.WEST);
        pTituloYCerrar.add(cerrarTarea, BorderLayout.EAST);

        // PANEL ESTADO Y CATEGORIA
        JPanel pEstadoYCategoria = new JPanel(new BorderLayout());

        // Radio buttons estado tarea
        JPanel pEstadosTarea = new JPanel(new FlowLayout());
        pEstadosTarea.setBorder(BorderFactory.createTitledBorder("Estado"));

        // Categoria

        ButtonGroup bgEstadoTarea = new ButtonGroup();

        bgEstadoTarea.add(rbTareaSinHacer);
        bgEstadoTarea.add(rbTareaHaciendo);
        bgEstadoTarea.add(rbTareaHecha);

        pEstadosTarea.add(rbTareaSinHacer);
        pEstadosTarea.add(rbTareaHaciendo);
        pEstadosTarea.add(rbTareaHecha);

        // Combo box categorias
        JPanel pCategoria = new JPanel(new FlowLayout());
        pCategoria.setBorder(BorderFactory.createTitledBorder("Categoría"));

        cbCategorias = new JComboBox<>();
        JButton btnCrearCategoria = new JButton("+");
        btnCrearCategoria.setFont(lblTituloTarea.getFont().deriveFont(16f));
        btnCrearCategoria.addActionListener(e -> {
            String nuevaCategoria = crearCategoria();

            cbCategorias.addItem(nuevaCategoria);
            cbCategorias.setSelectedItem(nuevaCategoria);
        });

        pCategoria.add(btnCrearCategoria);
        pCategoria.add(cbCategorias);

        pEstadoYCategoria.add(pEstadosTarea, BorderLayout.WEST);
        pEstadoYCategoria.add(pCategoria, BorderLayout.EAST);

        // DESCRIPCION
        JPanel pDescripcion = new JPanel(new BorderLayout());
        pDescripcion.setBorder(BorderFactory.createTitledBorder("Descripción"));

        taTarea = new JTextArea(5, 30); // 5 filas y 30 columnas
        taTarea.setFont(taTarea.getFont().deriveFont(18f));
        taTarea.setLineWrap(true);
        taTarea.setWrapStyleWord(true);
        taTarea.setLayout(new BorderLayout());

        taTarea.addMouseListener(new abrirPopupDescripcion());

        JScrollPane scrollTextArea = new JScrollPane(taTarea);
        scrollTextArea.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        pDescripcion.add(scrollTextArea, BorderLayout.CENTER);

        // ToolBar descripcion
        JToolBar toolBarDesc = new JToolBar(JToolBar.HORIZONTAL);
        pDescripcion.add(toolBarDesc, BorderLayout.NORTH);

        JButton btnCut = new JButton(new ImageIcon(getClass().getResource("/imagenes/cortar.png")));
        JButton btnPaste = new JButton(new ImageIcon(getClass().getResource("/imagenes/pegar.png")));
        JButton btnCopy = new JButton(new ImageIcon(getClass().getResource("/imagenes/copy.png")));

        btnCut.addActionListener(e -> {
            taTarea.cut();
        });

        btnPaste.addActionListener(e -> {
            taTarea.paste();
        });

        btnCopy.addActionListener(e -> {
            taTarea.copy();
        });

        toolBarDesc.add(btnCut);
        toolBarDesc.add(btnCopy);
        toolBarDesc.addSeparator();
        toolBarDesc.add(btnPaste);

        /// PANEL BOTONES
        JPanel panelBotones = new JPanel(new BorderLayout());
        /// boton guardar
        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.setFont(lblTituloTarea.getFont().deriveFont(18f));
        btnGuardar.addActionListener(e -> guardarTarea(tareaSeleccionada)); // si se envía u -2, el programa entiende
                                                                            // que
                                                                            // se está guardando una tarea nueva (el -2
                                                                            // se asigna a tareaSeleccionada al crear
                                                                            // una tarea nueva)

        panelBotones.add(btnGuardar, BorderLayout.EAST);

        /// boton borrar
        btnBorrar = new JButton("Borrar tarea");
        btnBorrar.setFont(lblTituloTarea.getFont().deriveFont(18f));
        btnBorrar.addActionListener(e -> borrarTarea());

        panelBotones.add(btnBorrar, BorderLayout.WEST);

        /////
        pElementos.add(pEstadoYCategoria, BorderLayout.NORTH);
        pElementos.add(pDescripcion, BorderLayout.CENTER);

        panelTarea.add(pTituloYCerrar, BorderLayout.NORTH);
        panelTarea.add(pElementos, BorderLayout.CENTER);
        panelTarea.add(panelBotones, BorderLayout.SOUTH);

        panelContenido.add(panelTarea, BorderLayout.CENTER);
        panelTarea.setVisible(false);
    }

    private void cerrarTarea() {
        panelTarea.setVisible(false);
        listadoTareas.clearSelection();
        tareaSeleccionada = -1;
    }

    private String crearCategoria() {
        String nuevaCategoria = JOptionPane.showInputDialog(this, "Introduzca el nombre de la nueva categoría.",
                "Creación de categoría nueva", JOptionPane.QUESTION_MESSAGE);

        while (nuevaCategoria.trim().isEmpty()) {
            nuevaCategoria = JOptionPane.showInputDialog(this,
                    "El nombre de la tarea no puede estár vacío. Introduzca el nombre de la nueva tarea.",
                    "Creación de tarea nueva", JOptionPane.WARNING_MESSAGE);
        }
        return nuevaCategoria;
    }

    private void crearMenuSuperior() {
        menuBar = new JMenuBar();

        /// MENU OPCIONES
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

        JCheckBoxMenuItem miIgnorarAvisos = new JCheckBoxMenuItem("Ignorar avisos");
        miIgnorarAvisos.addActionListener(e -> {
            ignorarAvisos = miIgnorarAvisos.isSelected();
        });


        JMenuItem miVolverInicio = new JMenuItem("Cerrar agenda");
        miVolverInicio.addActionListener(e -> volverMenuInicio());

        JMenuItem miSalir = new JMenuItem("Salir");
        miSalir.addActionListener(this);
        miSalir.setActionCommand("salir");

        menuOpciones.add(mTema);
        menuOpciones.add(miIgnorarAvisos);
        menuOpciones.addSeparator();
        menuOpciones.add(miVolverInicio);
        menuOpciones.addSeparator();
        menuOpciones.add(miSalir);

        /// MENU EDITAR
        JMenu menuTarea = new JMenu("Tarea");
        menuTarea.setMnemonic('T');

        JMenuItem miNuevaTarea = new JMenuItem("Crear nueva");
        miNuevaTarea.addActionListener(e -> seleccionarTarea(-2));

        JMenuItem miGuardarTarea = new JMenuItem("Guardar");
        miGuardarTarea.addActionListener(e -> guardarTarea(tareaSeleccionada));

        JMenuItem miBorrarTarea = new JMenuItem("Borrar");
        miBorrarTarea.addActionListener(e -> borrarTarea());

        menuTarea.add(miNuevaTarea);
        menuTarea.addSeparator();
        menuTarea.add(miGuardarTarea);
        menuTarea.addSeparator();
        menuTarea.add(miBorrarTarea);


        // MENU AYUDA 
        JMenu menuAyuda = new JMenu("Ayuda");
        menuOpciones.setMnemonic('Y');

        miVerAyuda = new JMenuItem("Ver la ayuda", new ImageIcon(getClass().getResource("/imagenes/ayuda.png")));
        
        menuAyuda.add(miVerAyuda);
        ////////
        menuBar.add(menuOpciones);
        menuBar.add(menuTarea);
        menuBar.add(Box.createHorizontalGlue()); 
        menuBar.add(menuAyuda);

        setJMenuBar(menuBar);
    }

    public void confirmarSalir() {
        int respuesta = 0;
        
        if (!ignorarAvisos) {
            respuesta = JOptionPane.showConfirmDialog(this, "¿Desea cerrar el programa?", "Confirmación de cerrar",
                JOptionPane.YES_NO_OPTION);
        }

        if (respuesta == 0)
            System.exit(0);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        switch (ae.getActionCommand()) {
            case "salir" -> confirmarSalir();
            case "claro", "oscuro" -> SetLookAndFeel.set(ae.getActionCommand());
            default -> System.out.println("Comando no reconocido");
        }
    }

    private void crearPopup() {
        popupDescripcion = new JPopupMenu();

        JMenuItem miCortar = new JMenuItem("Cortar");
        miCortar.addActionListener(e -> taTarea.cut());
        miCortar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK));

        JMenuItem miCopiar = new JMenuItem("Copiar");
        miCopiar.addActionListener(e -> taTarea.copy());
        miCopiar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK));

        JMenuItem miPegar = new JMenuItem("Pegar");
        miPegar.addActionListener(e -> taTarea.paste());
        miPegar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK));

        popupDescripcion.add(miCortar);
        popupDescripcion.add(miCopiar);
        popupDescripcion.addSeparator();
        popupDescripcion.add(miPegar);
    }

    private class abrirPopupDescripcion extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            mostrar(e);
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            mostrar(e);
        }

        private void mostrar(MouseEvent e) {
            if (e.isPopupTrigger()) { // clic derecho (según el sistema)
                popupDescripcion.show(e.getComponent(), e.getX(), e.getY());

            }
        }
    }

    private void configurarJavaHelp() {
        try {
            URL hsURL = getClass().getResource("/help/helpset.hs"); // escribo la URL directamente porque estoy usando Maven y no me deja de la manera que pone en el pdf

            HelpSet helpset = new HelpSet(getClass().getClassLoader(), hsURL);
            HelpBroker hb = helpset.createHelpBroker();

            hb.enableHelpOnButton(miVerAyuda, "inicio", helpset);

        } catch (Exception ex) {
            System.out.println(ex);
        }       
    }

    private void volverMenuInicio() {
        new PantallaInicio();
        this.dispose();
    }
}