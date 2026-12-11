/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.competencia;

// Librerias de AWT para diseno de contenedores (Layouts), colores, fuentes y eventos de botones y ventana
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author camila og
 * Clase de la capa de presentacion (Interfaz Grafica en Swing).
 * Hereda de JFrame (para ser una ventana) e implementa ActionListener (para escuchar clics en botones).
 * Actualizada en Sprint 4: inscripcion de tiempos base reales por evento, premiacion automatica
 * desde Organizador, modulo Atleta estrictamente de solo lectura y gestion avanzada de DQ.
 */
public class VentanaTorneo extends JFrame implements ActionListener {

    // Referencia a la clase administradora Competencia (separa la vista de la logica del negocio)
    private Competencia torneo;

    // ==================== PALETA DE COLORES ====================
    // Los 5 colores extraidos de izquierda a derecha de la paleta de hortensias:
    private final Color COLOR_LILA_SUAVE     = new Color(205, 166, 206); // 1er color (Lila pastel)
    private final Color COLOR_ROSA_MAUVE     = new Color(185, 111, 152); // 2do color (Rosa claro)
    private final Color COLOR_MORADO_LAVANDA = new Color(149, 125, 194); // 3er color (Morado lavanda)
    private final Color COLOR_AZUL_CIELO     = new Color(171, 214, 232); // 4to color (Azul claro)
    private final Color COLOR_AZUL_PROFUNDO  = new Color(25, 100, 158);  // 5to color (Azul fuerte)

    // Tonos blanco y grises para fondos, tablas y bordes:
    private final Color COLOR_BLANCO         = Color.WHITE;
    private final Color COLOR_GRIS_FONDO     = new Color(243, 244, 247); // Gris muy claro para fondos de paneles
    private final Color COLOR_GRIS_BORDE     = new Color(200, 205, 215); // Gris suave para lineas y bordes
    private final Color COLOR_GRIS_OSCURO    = new Color(105, 112, 125); // Gris neutro para botones secundarios
    // ===========================================================

    // CardLayout permite cambiar de pantalla ("ORGANIZADOR" <-> "ATLETA") dentro de la misma ventana
    private CardLayout navegadorModulos;
    private JPanel panelContenedorPrincipal;

    private JMenuItem menuCambiarNombre; // Opcion de menu para renombrar el torneo
    private JLabel lblTituloSistema;     // Etiqueta del titulo superior para poder actualizarla
    
    // Botones superiores y elementos del menu para navegar entre modulos y guardar archivos
    private JButton btnIrModuloOrganizador;
    private JButton btnIrModuloAtleta;
    private JMenuItem menuExportarCSV;
    private JMenuItem menuSalir;
    private JMenuItem menuVistaOrganizador;
    private JMenuItem menuVistaAtleta;

    // =========================================================================
    // CONTROLES DEL MODULO 1: ORGANIZADOR / ENTRENADOR
    // =========================================================================
    // Pestana 1: Registro, Modificacion y Eliminacion de Atletas (datos personales)
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JComboBox<String> cmbSexoAtleta;
    private JButton btnRegistrarAtleta;
    private JButton btnModificarAtleta;
    private JButton btnEliminarAtleta;
    private JButton btnLimpiarCampos;
    private JTable tablaAtletasOrg;
    private DefaultTableModel modeloAtletasOrg;

    // Pestana 2: Configuracion de Eventos, Inscripcion con Tiempos Base Reales y Siembra Central
    private JComboBox<String> cmbDistanciaEvento;
    private JComboBox<String> cmbEstiloEvento;
    private JComboBox<String> cmbSexoEvento;
    private JSpinner spnCarrilesPorHeat; // Control numerico para elegir de 2 a 10 carriles
    private JButton btnCrearEvento;
    private JButton btnEliminarEvento;
    private JTable tablaEventosOrg;
    private DefaultTableModel modeloEventosOrg;
    private JTextArea areaVistaPreviaHeats;

    // Pestana 3: Cronometraje de Heats, Descalificaciones (DQ) y Premiacion Automatica
    private JComboBox<String> cmbEventoCrono;
    private JComboBox<String> cmbHeatCrono;
    private JComboBox<String> cmbCarrilCrono;
    private JTextField txtTiempoSegundos;
    private JCheckBox chkDescalificado;
    private JButton btnCapturarTiempo;
    private JLabel lblRecordMundialInfo;
    private JLabel lblGanadorHeatInfo;
    private JTable tablaCarrilesCrono;
    private DefaultTableModel modeloCarrilesCrono;

    // =========================================================================
    // CONTROLES DEL MODULO 2: ATLETA / ESPECTADOR (ESTRICTO SOLO LECTURA)
    // =========================================================================
    // Pestana 1: Padron general y buscador por ID con comparacion en milisegundos
    private JTextField txtBuscarId;
    private JButton btnBuscarPorId;
    private JTable tablaPadronAtletas;
    private DefaultTableModel modeloPadronAtletas;
    private JTextArea areaFichaAtleta;

    // Pestana 2: Matriz bidimensional de tiempos por heat y carril
    private JComboBox<String> cmbEventoMatriz;
    private JTable tablaMatrizResultados;
    private DefaultTableModel modeloMatrizResultados;

    // Pestana 3: Podio Top 3 del Evento (solo lectura: generado automaticamente por el Organizador)
    private JComboBox<String> cmbEventoPodio;
    private JTextArea areaReportePodio;

    // Pestana 4: Ranking Global de Medallas ponderado por puntos
    private JTable tablaMedalleroGlobal;
    private DefaultTableModel modeloMedalleroGlobal;

    // Constructor: recibe el objeto Competencia e inicializa todos los componentes graficos
    public VentanaTorneo(Competencia torneo) {
        this.torneo = torneo;

        // Configuracion basica del JFrame (titulo, tamano, cierre seguro y centrado en pantalla)
        setTitle("Marcador de Competencias Recreativas - " + torneo.getNombreTorneo());
        setSize(1060, 700);
        // SPRINT 4: Interceptamos el boton X para garantizar que siempre se guarden los archivos CSV al cerrar
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                guardarYSalir();
            }
        });
        setLocationRelativeTo(null); // Centra la ventana en la pantalla de la computadora
        setLayout(new BorderLayout());

        // Construimos la barra de menu, la barra de navegacion y los paneles de cada modulo
        crearBarraDeMenu();
        crearEncabezadoNavegacion();
        crearPanelesDeModulos();

        // Cargamos los datos iniciales en las tablas una sola vez
        actualizarTodasLasTablasYCombos();
        
        // Aplicamos nuestra paleta personalizada a toda la ventana
        aplicarPaletaDeColores();
    }

    // Guarda todos los archivos persistentes y cierra la aplicacion limpiamente
    private void guardarYSalir() {
        torneo.guardarNombreTorneo();
        torneo.guardarAtletasCSV();
        torneo.guardarEventosCSV();
        dispose();
        System.exit(0);
    }

    // 1. Crea la barra de menu superior (Archivo y Navegacion)
    private void crearBarraDeMenu() {
        JMenuBar barraMenu = new JMenuBar();

        JMenu menuArchivo = new JMenu("Archivo");
        
        menuCambiarNombre = new JMenuItem("Cambiar Nombre de la Competencia");
        menuCambiarNombre.addActionListener(this);
        menuArchivo.add(menuCambiarNombre);

        menuExportarCSV = new JMenuItem("Exportar Resultados y Medallero a CSV (Excel)");
        menuExportarCSV.addActionListener(this);
        menuSalir = new JMenuItem("Guardar y Salir");
        menuSalir.addActionListener(this);
        menuArchivo.add(menuExportarCSV);
        menuArchivo.addSeparator();
        menuArchivo.add(menuSalir);

        JMenu menuNavegacion = new JMenu("Cambiar Módulo");
        menuVistaOrganizador = new JMenuItem("Ir a Módulo Organizador / Entrenador");
        menuVistaOrganizador.addActionListener(this);
        menuVistaAtleta = new JMenuItem("Ir a Módulo Atleta / Espectador");
        menuVistaAtleta.addActionListener(this);
        menuNavegacion.add(menuVistaOrganizador);
        menuNavegacion.add(menuVistaAtleta);

        barraMenu.add(menuArchivo);
        barraMenu.add(menuNavegacion);
        setJMenuBar(barraMenu);
    }

    // 2. Crea el banner superior con botones para cambiar rapidamente entre Organizador y Atleta
    private void crearEncabezadoNavegacion() {
        JPanel panelEncabezado = new JPanel(new BorderLayout());
        panelEncabezado.setBackground(COLOR_AZUL_PROFUNDO);
        panelEncabezado.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        lblTituloSistema = new JLabel("SISTEMA DE GESTIÓN Y CRONOMETRAJE - " + torneo.getNombreTorneo().toUpperCase());
        lblTituloSistema.setForeground(Color.WHITE);
        lblTituloSistema.setFont(new Font("SansSerif", Font.BOLD, 15));

        JPanel panelBotonesModulo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelBotonesModulo.setOpaque(false);

        btnIrModuloOrganizador = new JButton("Módulo Organizador / Entrenador");
        btnIrModuloOrganizador.addActionListener(this);

        btnIrModuloAtleta = new JButton("Módulo Atleta / Espectador");
        btnIrModuloAtleta.addActionListener(this);

        panelBotonesModulo.add(btnIrModuloOrganizador);
        panelBotonesModulo.add(btnIrModuloAtleta);

        panelEncabezado.add(lblTituloSistema, BorderLayout.WEST);
        panelEncabezado.add(panelBotonesModulo, BorderLayout.EAST);

        add(panelEncabezado, BorderLayout.NORTH);
    }

    // 3. Crea el contenedor central con CardLayout que aloja ambos modulos
    private void crearPanelesDeModulos() {
        navegadorModulos = new CardLayout();
        panelContenedorPrincipal = new JPanel(navegadorModulos);

        // Agregamos las 2 vistas principales al CardLayout con su nombre clave
        panelContenedorPrincipal.add(construirModuloOrganizador(), "ORGANIZADOR");
        panelContenedorPrincipal.add(construirModuloAtleta(), "ATLETA");

        add(panelContenedorPrincipal, BorderLayout.CENTER);
    }

    // =========================================================================
    // CONSTRUCCION VISUAL DEL MODULO ORGANIZADOR (3 PESTANAS)
    // =========================================================================
    private JPanel construirModuloOrganizador() {
        JPanel panelOrg = new JPanel(new BorderLayout());
        JTabbedPane pestanasOrg = new JTabbedPane();
        pestanasOrg.setBackground(COLOR_LILA_SUAVE);

        pestanasOrg.addTab("1. Padrón de Atletas (CRUD)", construirPestanaAtletasOrg());
        pestanasOrg.addTab("2. Crear Eventos y Heats", construirPestanaEventosOrg());
        pestanasOrg.addTab("3. Capturar Tiempos de Heats", construirPestanaCronometrajeOrg());

        panelOrg.add(pestanasOrg, BorderLayout.CENTER);
        return panelOrg;
    }

    private JPanel construirPestanaAtletasOrg() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(COLOR_GRIS_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // SPRINT 4: El registro inicial solo captura datos personales; los tiempos base reales se piden al inscribir al evento
        JPanel panelFormulario = new JPanel(new GridLayout(2, 1, 5, 5));
        panelFormulario.setBackground(COLOR_BLANCO);
        panelFormulario.setBorder(BorderFactory.createTitledBorder(
                "Captura de Datos del Atleta (Los tiempos base reales se solicitan al inscribirlo en cada evento)"));

        // Fila 1: Datos personales
        JPanel filaDatos = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        filaDatos.setBackground(COLOR_BLANCO);
        txtNombre = new JTextField(14);
        txtApellido = new JTextField(14);
        cmbSexoAtleta = new JComboBox<>(new String[]{"F", "M"});
        filaDatos.add(new JLabel("Nombre:"));
        filaDatos.add(txtNombre);
        filaDatos.add(new JLabel("Apellido:"));
        filaDatos.add(txtApellido);
        filaDatos.add(new JLabel("Sexo (M/F):"));
        filaDatos.add(cmbSexoAtleta);

        // Fila 2: Botones de accion CRUD
        JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        filaBotones.setBackground(COLOR_BLANCO);
        btnRegistrarAtleta = new JButton("Registrar Atleta");
        btnModificarAtleta = new JButton("Guardar Modificación");
        btnEliminarAtleta = new JButton("Eliminar Atleta");
        btnLimpiarCampos = new JButton("Limpiar Formulario");

        btnRegistrarAtleta.addActionListener(this);
        btnModificarAtleta.addActionListener(this);
        btnEliminarAtleta.addActionListener(this);
        btnLimpiarCampos.addActionListener(this);

        filaBotones.add(btnRegistrarAtleta);
        filaBotones.add(btnModificarAtleta);
        filaBotones.add(btnEliminarAtleta);
        filaBotones.add(btnLimpiarCampos);

        panelFormulario.add(filaDatos);
        panelFormulario.add(filaBotones);

        // Tabla central para visualizar y seleccionar atletas (orden estable de registro)
        String[] columnas = {"ID", "Nombre", "Apellido", "Sexo", "Tiempos Base Registrados en Eventos", "Medallas (O/P/B)", "Puntos"};
        modeloAtletasOrg = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tablaAtletasOrg = new JTable(modeloAtletasOrg);
        tablaAtletasOrg.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Al hacer clic en una fila: carga los datos, bloquea sexo (parte del ID) y deshabilita Registrar para evitar duplicados accidentales
        tablaAtletasOrg.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaAtletasOrg.getSelectedRow() != -1) {
                int fila = tablaAtletasOrg.getSelectedRow();
                txtNombre.setText(modeloAtletasOrg.getValueAt(fila, 1).toString());
                txtApellido.setText(modeloAtletasOrg.getValueAt(fila, 2).toString());
                cmbSexoAtleta.setSelectedItem(modeloAtletasOrg.getValueAt(fila, 3).toString());
                cmbSexoAtleta.setEnabled(false);
                btnRegistrarAtleta.setEnabled(false);
            }
        });

        panel.add(panelFormulario, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaAtletasOrg), BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirPestanaEventosOrg() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(COLOR_GRIS_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // SPRINT 5: GridLayout(2, 1) separa selectores y botones para mantener visible btnEliminarEvento en 1060 px
        JPanel panelConfig = new JPanel(new GridLayout(2, 1, 4, 4));
        panelConfig.setBackground(COLOR_BLANCO);
        panelConfig.setBorder(BorderFactory.createTitledBorder(
                "Crear Evento (Solicita inscripción y tiempos base reales, balancea heats y siembra en Carriles Centrales)"));

        cmbDistanciaEvento = new JComboBox<>(new String[]{"50m", "100m", "200m", "400m", "800m", "1500m"});
        cmbEstiloEvento = new JComboBox<>(new String[]{"Crol", "Dorso", "Pecho", "Mariposa"});
        cmbSexoEvento = new JComboBox<>(new String[]{"F", "M"});
        spnCarrilesPorHeat = new JSpinner(new SpinnerNumberModel(6, 2, 10, 1));
        // Evitamos que escriban letras manualmente dentro del JSpinner
        ((JSpinner.DefaultEditor) spnCarrilesPorHeat.getEditor()).getTextField().setEditable(false);

        // SPRINT 4: En pruebas de fondo (400m, 800m, 1500m) restringimos el combo unicamente a Crol
        cmbDistanciaEvento.addActionListener(e -> actualizarEstilosSegunDistancia());

        btnCrearEvento = new JButton("Inscribir Atletas y Crear Evento");
        btnEliminarEvento = new JButton("Eliminar Evento Seleccionado");
        btnCrearEvento.addActionListener(this);
        btnEliminarEvento.addActionListener(this);

        JPanel filaSelectores = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filaSelectores.setBackground(COLOR_BLANCO);
        filaSelectores.add(new JLabel("Distancia:"));
        filaSelectores.add(cmbDistanciaEvento);
        filaSelectores.add(new JLabel("Estilo:"));
        filaSelectores.add(cmbEstiloEvento);
        filaSelectores.add(new JLabel("Sexo:"));
        filaSelectores.add(cmbSexoEvento);
        filaSelectores.add(new JLabel("Carriles (2-10):"));
        filaSelectores.add(spnCarrilesPorHeat);

        JPanel filaBotonesEvento = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        filaBotonesEvento.setBackground(COLOR_BLANCO);
        filaBotonesEvento.add(btnCrearEvento);
        filaBotonesEvento.add(btnEliminarEvento);

        panelConfig.add(filaSelectores);
        panelConfig.add(filaBotonesEvento);

        String[] colsEv = {"No.", "Distancia", "Estilo", "Rama", "Heats", "Carriles/Heat", "Inscritos", "Récord (s)", "Estado"};
        modeloEventosOrg = new DefaultTableModel(colsEv, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaEventosOrg = new JTable(modeloEventosOrg);
        tablaEventosOrg.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaEventosOrg.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaEventosOrg.getSelectedRow() != -1) {
                mostrarAsignacionDeCarrilesEnTexto(tablaEventosOrg.getSelectedRow());
            }
        });

        areaVistaPreviaHeats = new JTextArea(7, 40);
        areaVistaPreviaHeats.setEditable(false);
        areaVistaPreviaHeats.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaVistaPreviaHeats.setBorder(BorderFactory.createTitledBorder(
                "Distribución de Heats y Carriles Centrales del Evento Seleccionado"));

        panel.add(panelConfig, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaEventosOrg), BorderLayout.CENTER);
        panel.add(new JScrollPane(areaVistaPreviaHeats), BorderLayout.SOUTH);
        return panel;
    }

    // Actualiza dinamicamente los estilos permitidos segun la distancia seleccionada
    private void actualizarEstilosSegunDistancia() {
        String dist = (String) cmbDistanciaEvento.getSelectedItem();
        if (dist == null) {
            return;
        }
        String seleccionPrevia = (String) cmbEstiloEvento.getSelectedItem();
        cmbEstiloEvento.removeAllItems();
        if (dist.equals("400m") || dist.equals("800m") || dist.equals("1500m")) {
            cmbEstiloEvento.addItem("Crol");
        } else {
            cmbEstiloEvento.addItem("Crol");
            cmbEstiloEvento.addItem("Dorso");
            cmbEstiloEvento.addItem("Pecho");
            cmbEstiloEvento.addItem("Mariposa");
            if (seleccionPrevia != null) {
                cmbEstiloEvento.setSelectedItem(seleccionPrevia);
            }
        }
    }

    private JPanel construirPestanaCronometrajeOrg() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(COLOR_GRIS_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelSuperior = new JPanel(new GridLayout(2, 1, 5, 5));
        panelSuperior.setBackground(COLOR_BLANCO);
        panelSuperior.setBorder(BorderFactory.createTitledBorder(
                "Registro de Tiempos Oficiales por Heat y Carril (La premiación se ejecuta automáticamente al cerrar el evento)"));

        JPanel filaSeleccion = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filaSeleccion.setBackground(COLOR_BLANCO);
        cmbEventoCrono = new JComboBox<>();
        cmbHeatCrono = new JComboBox<>();
        lblRecordMundialInfo = new JLabel("Récord Mundial: -- | Rango válido: --");
        lblRecordMundialInfo.setForeground(COLOR_ROSA_MAUVE);
        lblRecordMundialInfo.setFont(new Font("SansSerif", Font.BOLD, 12));

        cmbEventoCrono.addActionListener(e -> cargarHeatsEnComboCrono());
        cmbHeatCrono.addActionListener(e -> cargarCarrilesEnTablaCrono());

        filaSeleccion.add(new JLabel("Evento:"));
        filaSeleccion.add(cmbEventoCrono);
        filaSeleccion.add(new JLabel("Heat:"));
        filaSeleccion.add(cmbHeatCrono);
        filaSeleccion.add(lblRecordMundialInfo);

        JPanel filaCaptura = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filaCaptura.setBackground(COLOR_BLANCO);
        cmbCarrilCrono = new JComboBox<>();
        txtTiempoSegundos = new JTextField(8);
        chkDescalificado = new JCheckBox("Descalificar Nadador (DQ)");
        chkDescalificado.setBackground(COLOR_BLANCO);
        // Si marcan DQ, deshabilitamos y limpiamos la caja de segundos para evitar confusiones
        chkDescalificado.addActionListener(e -> {
            txtTiempoSegundos.setEnabled(!chkDescalificado.isSelected());
            if (chkDescalificado.isSelected()) {
                txtTiempoSegundos.setText("");
            }
        });

        btnCapturarTiempo = new JButton("Guardar Tiempo / Estado");
        btnCapturarTiempo.addActionListener(this);

        filaCaptura.add(new JLabel("Carril:"));
        filaCaptura.add(cmbCarrilCrono);
        filaCaptura.add(new JLabel("Tiempo (segundos):"));
        filaCaptura.add(txtTiempoSegundos);
        filaCaptura.add(chkDescalificado);
        filaCaptura.add(btnCapturarTiempo);

        panelSuperior.add(filaSeleccion);
        panelSuperior.add(filaCaptura);

        // SPRINT 4: La tabla se ordena por clasificacion del heat, desplazando automaticamente los DQ al final
        String[] colsCrono = {"Pos. Heat", "Carril", "ID Atleta", "Nadador", "Tiempo Base Evento", "Tiempo Capturado", "Estado"};
        modeloCarrilesCrono = new DefaultTableModel(colsCrono, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaCarrilesCrono = new JTable(modeloCarrilesCrono);
        tablaCarrilesCrono.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Al hacer clic en una fila de la tabla, sincronizamos el carril en el combo y cargamos su estado actual
        tablaCarrilesCrono.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaCarrilesCrono.getSelectedRow() != -1) {
                int fila = tablaCarrilesCrono.getSelectedRow();
                String carrilTexto = modeloCarrilesCrono.getValueAt(fila, 1).toString(); // Ej. "Carril 3"
                for (int k = 0; k < cmbCarrilCrono.getItemCount(); k++) {
                    if (cmbCarrilCrono.getItemAt(k).startsWith(carrilTexto + " - ")) {
                        cmbCarrilCrono.setSelectedIndex(k);
                        break;
                    }
                }
                // Cargamos tiempo o estado DQ en los controles de edicion
                String estadoTexto = modeloCarrilesCrono.getValueAt(fila, 6).toString();
                String tiempoTexto = modeloCarrilesCrono.getValueAt(fila, 5).toString();
                if (estadoTexto.equals("DQ")) {
                    chkDescalificado.setSelected(true);
                    txtTiempoSegundos.setText("");
                    txtTiempoSegundos.setEnabled(false);
                } else {
                    chkDescalificado.setSelected(false);
                    txtTiempoSegundos.setEnabled(true);
                    txtTiempoSegundos.setText(tiempoTexto.endsWith("s") ? tiempoTexto.substring(0, tiempoTexto.length() - 1) : "");
                }
            }
        });

        lblGanadorHeatInfo = new JLabel("Ganador del Heat: Pendiente de capturar tiempos");
        lblGanadorHeatInfo.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblGanadorHeatInfo.setForeground(COLOR_AZUL_PROFUNDO);
        lblGanadorHeatInfo.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        panel.add(panelSuperior, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaCarrilesCrono), BorderLayout.CENTER);
        panel.add(lblGanadorHeatInfo, BorderLayout.SOUTH);
        return panel;
    }

    // =========================================================================
    // CONSTRUCCION VISUAL DEL MODULO ATLETA / ESPECTADOR (4 PESTANAS - SOLO LECTURA)
    // =========================================================================
    private JPanel construirModuloAtleta() {
        JPanel panelAtl = new JPanel(new BorderLayout());
        JTabbedPane pestanasAtl = new JTabbedPane();
        pestanasAtl.setBackground(COLOR_AZUL_CIELO);
        
        pestanasAtl.addTab("1. Padrón y Resumen por ID (Mejora en ms)", construirPestanaResumenAtleta());
        pestanasAtl.addTab("2. Matriz de Resultados por Heat", construirPestanaMatrizEvento());
        pestanasAtl.addTab("3. Podio (Top 3) por Evento", construirPestanaPodioEvento());
        pestanasAtl.addTab("4. Medallero Global por Puntos", construirPestanaMedalleroGlobal());

        panelAtl.add(pestanasAtl, BorderLayout.CENTER);
        return panelAtl;
    }

    private JPanel construirPestanaResumenAtleta() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(COLOR_GRIS_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelBusqueda.setBackground(COLOR_BLANCO);
        panelBusqueda.setBorder(BorderFactory.createTitledBorder(
                "Consultar Resumen Completo e Historial de Mejoras en Milisegundos por ID"));
        txtBuscarId = new JTextField(10);
        btnBuscarPorId = new JButton("Buscar Atleta por ID");
        btnBuscarPorId.addActionListener(this);

        panelBusqueda.add(new JLabel("Ingrese el ID del Atleta (o selecciónelo en la tabla):"));
        panelBusqueda.add(txtBuscarId);
        panelBusqueda.add(btnBuscarPorId);

        String[] colsPadron = {"ID", "Nombre Completo", "Sexo", "Tiempos Base por Evento", "Puntos en Medallero"};
        modeloPadronAtletas = new DefaultTableModel(colsPadron, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaPadronAtletas = new JTable(modeloPadronAtletas);
        tablaPadronAtletas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaPadronAtletas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaPadronAtletas.getSelectedRow() != -1) {
                String idSel = modeloPadronAtletas.getValueAt(tablaPadronAtletas.getSelectedRow(), 0).toString();
                txtBuscarId.setText(idSel);
                areaFichaAtleta.setText(torneo.obtenerResumenCompletoAtleta(idSel));
            }
        });

        areaFichaAtleta = new JTextArea(9, 40);
        areaFichaAtleta.setEditable(false);
        areaFichaAtleta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaFichaAtleta.setBorder(BorderFactory.createTitledBorder(
                "Ficha Técnica y Comparación de Tiempos (Base vs. Competencia)"));

        panel.add(panelBusqueda, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaPadronAtletas), BorderLayout.CENTER);
        panel.add(new JScrollPane(areaFichaAtleta), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel construirPestanaMatrizEvento() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(COLOR_GRIS_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelFiltro.setBackground(COLOR_BLANCO);
        cmbEventoMatriz = new JComboBox<>();
        cmbEventoMatriz.addActionListener(e -> cargarMatrizEnTabla());
        panelFiltro.add(new JLabel("Seleccione el Evento para ver su Matriz de Heats y Carriles:"));
        panelFiltro.add(cmbEventoMatriz);

        modeloMatrizResultados = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaMatrizResultados = new JTable(modeloMatrizResultados);

        panel.add(panelFiltro, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaMatrizResultados), BorderLayout.CENTER);
        return panel;
    }

    // SPRINT 4: Pestana de Podio estrictamente de solo lectura (sin boton que modifique medallas)
    private JPanel construirPestanaPodioEvento() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(COLOR_GRIS_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelFiltro.setBackground(COLOR_BLANCO);
        cmbEventoPodio = new JComboBox<>();
        // Al seleccionar cualquier evento en el combo, se despliega automaticamente el podio oficial guardado
        cmbEventoPodio.addActionListener(e -> cargarPodioEnArea());

        JLabel lblNotaSoloLectura = new JLabel("(Consulta automática: el podio se genera al cerrar el evento en el Módulo Organizador)");
        lblNotaSoloLectura.setForeground(COLOR_GRIS_OSCURO);
        lblNotaSoloLectura.setFont(new Font("SansSerif", Font.ITALIC, 11));

        panelFiltro.add(new JLabel("Seleccione el Evento:"));
        panelFiltro.add(cmbEventoPodio);
        panelFiltro.add(lblNotaSoloLectura);

        areaReportePodio = new JTextArea();
        areaReportePodio.setEditable(false);
        areaReportePodio.setFont(new Font("Monospaced", Font.BOLD, 13));
        areaReportePodio.setBorder(BorderFactory.createTitledBorder(
                "Podio Oficial del Evento (Top 3, Mejoras en ms, Alertas Swim-Off y Exclusiones DQ)"));

        panel.add(panelFiltro, BorderLayout.NORTH);
        panel.add(new JScrollPane(areaReportePodio), BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirPestanaMedalleroGlobal() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(COLOR_GRIS_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel lblExplicacion = new JLabel("Sistema de Puntos del Ranking Global: 1er Lugar (Oro) = 3 pts | 2do Lugar (Plata) = 2 pts | 3er Lugar (Bronce) = 1 pt");
        lblExplicacion.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblExplicacion.setForeground(COLOR_AZUL_PROFUNDO);

        String[] colsMed = {"Lugar", "ID", "Atleta", "Sexo", "Oro (3p)", "Plata (2p)", "Bronce (1p)", "Total Medallas", "Puntos Totales"};
        modeloMedalleroGlobal = new DefaultTableModel(colsMed, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaMedalleroGlobal = new JTable(modeloMedalleroGlobal);

        panel.add(lblExplicacion, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaMedalleroGlobal), BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // PROGRAMACION BASADA EN EVENTOS: METODO actionPerformed
    // =========================================================================
    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();

        // 1. Eventos de navegacion entre modulos
        if (origen == btnIrModuloOrganizador || origen == menuVistaOrganizador) {
            navegadorModulos.show(panelContenedorPrincipal, "ORGANIZADOR");
        } else if (origen == btnIrModuloAtleta || origen == menuVistaAtleta) {
            actualizarTablasDeAtletasYMedallero();
            cargarMatrizEnTabla();
            cargarPodioEnArea();
            navegadorModulos.show(panelContenedorPrincipal, "ATLETA");
        } // 2. Eventos del Menu Archivo
        else if (origen == menuCambiarNombre) {
            String nuevoNombre = JOptionPane.showInputDialog(this, "Escriba el nuevo nombre oficial de la competencia:", torneo.getNombreTorneo());
            if (nuevoNombre != null) {
                nuevoNombre = nuevoNombre.replace(',', ' ').trim().replaceAll("\\s+", " ");
                if (nuevoNombre.length() < 3) {
                    JOptionPane.showMessageDialog(this, "Error: El nombre de la competencia debe tener al menos 3 caracteres.", "Nombre Inválido", JOptionPane.ERROR_MESSAGE);
                } else {
                    torneo.setNombreTorneo(nuevoNombre);
                    setTitle("Marcador de Competencias Recreativas - " + torneo.getNombreTorneo());
                    lblTituloSistema.setText("SISTEMA DE GESTIÓN Y CRONOMETRAJE - " + torneo.getNombreTorneo().toUpperCase());
                    JOptionPane.showMessageDialog(this, "Nombre actualizado a: " + torneo.getNombreTorneo(), "Nombre Actualizado", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } else if (origen == menuExportarCSV) {
            torneo.guardarAtletasCSV();
            torneo.guardarEventosCSV();
            String mensaje = torneo.exportarResultadosCSV();
            JOptionPane.showMessageDialog(this, mensaje, "Exportación Exitosa", JOptionPane.INFORMATION_MESSAGE);
        } else if (origen == menuSalir) {
            guardarYSalir();
        } // 3. Eventos de Gestion de Atletas (CRUD)
        else if (origen == btnRegistrarAtleta) {
            eventoRegistrarAtleta();
        } else if (origen == btnModificarAtleta) {
            eventoModificarAtleta();
        } else if (origen == btnEliminarAtleta) {
            eventoEliminarAtleta();
        } else if (origen == btnLimpiarCampos) {
            limpiarCamposAtleta();
        } // 4. Eventos de Creacion y Eliminacion de Eventos
        else if (origen == btnCrearEvento) {
            eventoCrearNuevoEvento();
        } else if (origen == btnEliminarEvento) {
            eventoEliminarEvento();
        } // 5. Evento de Cronometraje de Carril (con premiacion automatica al cerrar el evento)
        else if (origen == btnCapturarTiempo) {
            eventoCapturarTiempoDeCarril();
        } // 6. Buscador por ID del Modulo Atleta/Espectador
        else if (origen == btnBuscarPorId) {
            String idBuscado = txtBuscarId.getText().trim();
            if (idBuscado.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Por favor escriba un ID para buscar.", "Campo vacío", JOptionPane.WARNING_MESSAGE);
            } else if (!idBuscado.matches("[a-zA-Z0-9]+")) {
                JOptionPane.showMessageDialog(this, "Error: El ID solo debe contener letras y números (sin espacios ni símbolos).", "ID Inválido", JOptionPane.ERROR_MESSAGE);
            } else {
                String resultado = torneo.obtenerResumenCompletoAtleta(idBuscado);
                areaFichaAtleta.setText(resultado);
                if (torneo.getAtletaById(idBuscado) == null) {
                    JOptionPane.showMessageDialog(this, resultado, "Atleta no encontrado", JOptionPane.WARNING_MESSAGE);
                }
            }
        }
    }

    // =========================================================================
    // VALIDACIONES DE ENTRADA Y CONEXION CON LA CLASE COMPETENCIA
    // =========================================================================

    private void eventoRegistrarAtleta() {
        String nom = txtNombre.getText().trim().replaceAll("\\s+", " ");
        String ape = txtApellido.getText().trim().replaceAll("\\s+", " ");
        char sexo = cmbSexoAtleta.getSelectedItem().toString().charAt(0);

        if (nom.isEmpty() || ape.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Error: El nombre y el apellido son obligatorios.", "Campos Vacíos", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (nom.length() < 2 || ape.length() < 2) {
            JOptionPane.showMessageDialog(this, "Error: Nombre y apellido deben tener al menos 2 letras cada uno.", "Longitud Inválida", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!nom.matches("[\\p{L} ]+") || !ape.matches("[\\p{L} ]+")) {
            JOptionPane.showMessageDialog(this, "Error: Nombre y apellido solo deben contener letras y espacios.", "Entrada Inválida", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (torneo.existeAtletaPorNombreYSexo(nom, ape, sexo)) {
            JOptionPane.showMessageDialog(this, "Error: Ya existe un atleta registrado con el nombre '" + nom + " " + ape + "' (" + sexo + ").", "Atleta Duplicado", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String idNuevo = torneo.generarIdAutomatico(nom, ape, sexo);
        Atleta nuevoAtleta = new Atleta(idNuevo, nom, ape, sexo);

        if (torneo.registrarAtleta(nuevoAtleta)) {
            JOptionPane.showMessageDialog(this, "Atleta registrado correctamente.\nID asignado: " + idNuevo, "Registro Exitoso", JOptionPane.INFORMATION_MESSAGE);
            limpiarCamposAtleta();
            actualizarTablasDeAtletasYMedallero();
        }
    }

    private void eventoModificarAtleta() {
        int fila = tablaAtletasOrg.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione primero a un atleta en la tabla para modificar sus datos.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = modeloAtletasOrg.getValueAt(fila, 0).toString();
        char sexo = modeloAtletasOrg.getValueAt(fila, 3).toString().charAt(0);
        String nuevoNom = txtNombre.getText().trim().replaceAll("\\s+", " ");
        String nuevoApe = txtApellido.getText().trim().replaceAll("\\s+", " ");

        if (nuevoNom.length() < 2 || nuevoApe.length() < 2 || !nuevoNom.matches("[\\p{L} ]+") || !nuevoApe.matches("[\\p{L} ]+")) {
            JOptionPane.showMessageDialog(this, "Error: Nombre y apellido deben tener mínimo 2 letras y no incluir números ni símbolos.", "Entrada Inválida", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // SPRINT 4: Validamos tambien al modificar para evitar nombres duplicados
        if (torneo.existeOtroAtletaConNombreYSexo(id, nuevoNom, nuevoApe, sexo)) {
            JOptionPane.showMessageDialog(this, "Error: Ya existe otro atleta registrado con el nombre '" + nuevoNom + " " + nuevoApe + "' (" + sexo + ").", "Atleta Duplicado", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (torneo.modificarAtleta(id, nuevoNom, nuevoApe)) {
            JOptionPane.showMessageDialog(this, "Datos del atleta " + id + " actualizados correctamente.", "Modificación Exitosa", JOptionPane.INFORMATION_MESSAGE);
            limpiarCamposAtleta();
            actualizarTablasDeAtletasYMedallero();
            cargarCarrilesEnTablaCrono();
            cargarMatrizEnTabla();
            cargarPodioEnArea();
        }
    }

    private void eventoEliminarAtleta() {
        int fila = tablaAtletasOrg.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione primero al atleta que desea eliminar en la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = modeloAtletasOrg.getValueAt(fila, 0).toString();

        // Validacion de integridad: No permitir borrar un atleta si esta compitiendo en un evento activo
        if (torneo.estaAtletaEnAlgunEvento(id)) {
            JOptionPane.showMessageDialog(this,
                    "No se puede eliminar al atleta " + id + " porque ya está asignado a un carril en un evento activo.\n"
                    + "Si desea darlo de baja, elimine primero el evento donde participa.",
                    "Atleta en Competencia Activa",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar al atleta con ID " + id + "?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirmar == JOptionPane.YES_OPTION) {
            torneo.eliminarAtleta(id);
            limpiarCamposAtleta();
            actualizarTablasDeAtletasYMedallero();
        }
    }

    // ==================== NUEVO EN SPRINT 4: DIALOGO DE INSCRIPCION CON TIEMPOS BASE REALES ====================
    private void eventoCrearNuevoEvento() {
        String dist = cmbDistanciaEvento.getSelectedItem().toString();
        String est = cmbEstiloEvento.getSelectedItem().toString();
        char sexo = cmbSexoEvento.getSelectedItem().toString().charAt(0);
        int carriles = (int) spnCarrilesPorHeat.getValue();

        if (!Evento.esCombinacionValida(dist, est)) {
            JOptionPane.showMessageDialog(this, "Error: Las pruebas de 400m, 800m y 1500m solo están permitidas en estilo Crol.", "Prueba Inválida", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (torneo.existeEvento(dist, est, sexo)) {
            JOptionPane.showMessageDialog(this, "Error: El evento " + dist + " " + est + " (" + sexo + ") ya existe.", "Evento Duplicado", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (torneo.contarAtletasPorSexo(sexo) < 2) {
            JOptionPane.showMessageDialog(this, "Error: Se necesitan al menos 2 atletas registrados con sexo '" + sexo
                    + "' para crear este evento (actualmente hay " + torneo.contarAtletasPorSexo(sexo) + ").",
                    "Competidores Insuficientes", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Abrimos el dialogo modal para elegir que atletas se inscriben y capturar su tiempo base real en esta prueba
        mostrarDialogoInscripcionEvento(dist, est, sexo, carriles);
    }

    // Dialogo interactivo que solicita el tiempo base real de cada atleta al inscribirlo al evento
    private void mostrarDialogoInscripcionEvento(String dist, String est, char sexo, int carriles) {
        ArrayList<Atleta> elegibles = torneo.obtenerAtletasPorSexo(sexo);
        double recordPrueba = Evento.buscarRecordEnArchivo(dist, est, sexo);
        double tiempoMinBase = Math.max(1.0, recordPrueba - 1.0);
        double tiempoMaxBase = Evento.obtenerTiempoMaximoPorDistancia(dist);
        String claveEvento = dist + " " + est + " (" + sexo + ")";

        JDialog dialogo = new JDialog(this, "Inscripción y Tiempos Base - " + claveEvento, true);
        dialogo.setLayout(new BorderLayout(8, 8));
        dialogo.setSize(680, 440);
        dialogo.setLocationRelativeTo(this);

        // Panel superior con instrucciones y rango valido para esta distancia
        JPanel panelInfo = new JPanel(new GridLayout(2, 1, 2, 2));
        panelInfo.setBackground(COLOR_BLANCO);
        panelInfo.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JLabel lblEncabezado = new JLabel("Seleccione los atletas que participarán en " + claveEvento + " e ingrese su tiempo base real:");
        lblEncabezado.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblEncabezado.setForeground(COLOR_AZUL_PROFUNDO);
        JLabel lblRango = new JLabel("Récord Mundial: " + String.format(Locale.US, "%.2f", recordPrueba)
                + "s  |  Rango permitido: " + String.format(Locale.US, "%.2f", tiempoMinBase)
                + "s a " + String.format(Locale.US, "%.2f", tiempoMaxBase)
                + "s (deje 0.0 si no tiene marca previa)");
        lblRango.setForeground(COLOR_ROSA_MAUVE);
        lblRango.setFont(new Font("SansSerif", Font.BOLD, 12));
        panelInfo.add(lblEncabezado);
        panelInfo.add(lblRango);

        // Tabla editable con casilla de inscripcion (Boolean) y columna de tiempo base en segundos
        String[] cols = {"Inscribir", "ID", "Atleta", "Tiempo Base en " + dist + " " + est + " (s)"};
        DefaultTableModel modeloIns = new DefaultTableModel(cols, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return (columnIndex == 0) ? Boolean.class : String.class;
            }
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 0 || col == 3;
            }
        };

        for (int i = 0; i < elegibles.size(); i++) {
            Atleta a = elegibles.get(i);
            double marcaPrevia = a.getTiempoBaseEvento(claveEvento);
            modeloIns.addRow(new Object[]{
                Boolean.TRUE,
                a.getId(),
                a.getNombre() + " " + a.getApellido(),
                String.format(Locale.US, "%.2f", marcaPrevia)
            });
        }

        JTable tablaIns = new JTable(modeloIns);
        tablaIns.setRowHeight(24);
        tablaIns.setGridColor(COLOR_GRIS_BORDE);
        tablaIns.setSelectionBackground(COLOR_AZUL_CIELO);
        tablaIns.getTableHeader().setBackground(COLOR_AZUL_PROFUNDO);
        tablaIns.getTableHeader().setForeground(COLOR_BLANCO);
        tablaIns.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tablaIns.getColumnModel().getColumn(0).setPreferredWidth(65);
        tablaIns.getColumnModel().getColumn(1).setPreferredWidth(85);
        tablaIns.getColumnModel().getColumn(2).setPreferredWidth(230);
        tablaIns.getColumnModel().getColumn(3).setPreferredWidth(200);

        // Botones de confirmacion y cancelacion
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        panelBotones.setBackground(COLOR_GRIS_FONDO);
        JButton btnConfirmar = new JButton("Confirmar Inscripción y Crear Evento");
        JButton btnCancelar = new JButton("Cancelar");
        estilizarBoton(btnConfirmar, COLOR_AZUL_PROFUNDO, COLOR_BLANCO);
        estilizarBoton(btnCancelar, COLOR_GRIS_OSCURO, COLOR_BLANCO);

        btnCancelar.addActionListener(ev -> dialogo.dispose());

        btnConfirmar.addActionListener(ev -> {
            // Cerramos cualquier edicion activa en la celda para no perder el ultimo valor tecleado
            if (tablaIns.isEditing()) {
                tablaIns.getCellEditor().stopCellEditing();
            }

            ArrayList<Atleta> inscritos = new ArrayList<>();
            ArrayList<Double> marcasBase = new ArrayList<>();

            for (int row = 0; row < modeloIns.getRowCount(); row++) {
                boolean seleccionado = Boolean.TRUE.equals(modeloIns.getValueAt(row, 0));
                if (!seleccionado) {
                    continue;
                }

                Atleta atletaFila = elegibles.get(row);
                Object valorCelda = modeloIns.getValueAt(row, 3);
                String texto = (valorCelda == null) ? "" : valorCelda.toString().trim().replace(',', '.');
                double tiempoBase = 0.0;

                if (!texto.isEmpty()) {
                    try {
                        tiempoBase = Double.parseDouble(texto);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(dialogo,
                                "Error en el tiempo base de " + atletaFila.getNombre() + " " + atletaFila.getApellido()
                                + ": ingrese un número decimal válido.",
                                "Formato Inválido", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    tiempoBase = Math.round(tiempoBase * 100.0) / 100.0;
                    if (!Double.isFinite(tiempoBase)
                            || (tiempoBase != 0.0 && (tiempoBase < tiempoMinBase || tiempoBase > tiempoMaxBase))) {
                        JOptionPane.showMessageDialog(dialogo,
                                "Error en el tiempo base de " + atletaFila.getNombre() + " " + atletaFila.getApellido()
                                + " (" + tiempoBase + "s).\nDebe ser 0.0 (sin marca previa) o estar entre "
                                + String.format(Locale.US, "%.2f", tiempoMinBase) + "s y "
                                + String.format(Locale.US, "%.2f", tiempoMaxBase) + "s.",
                                "Tiempo Base Fuera de Rango", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }

                inscritos.add(atletaFila);
                marcasBase.add(tiempoBase);
            }

            if (inscritos.size() < 2) {
                JOptionPane.showMessageDialog(dialogo,
                        "Error: Debe inscribir al menos 2 competidores para poder crear el evento.",
                        "Competidores Insuficientes", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (carriles == 2 && inscritos.size() % 2 != 0) {
                JOptionPane.showMessageDialog(dialogo,
                        "Aviso: Con 2 carriles por heat y un número impar de inscritos (" + inscritos.size()
                        + "), quedaría un heat con 1 solo nadador.\n"
                        + "Inscriba una cantidad par de atletas o cancele y aumente a mínimo 3 carriles por heat.",
                        "Heat de 1 Solo Competidor", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (torneo.configurarYCrearEvento(dist, est, sexo, carriles, inscritos, marcasBase)) {
                dialogo.dispose();
                actualizarTodasLasTablasYCombos();
                int idxNuevo = torneo.getListaEventos().size() - 1;
                mostrarAsignacionDeCarrilesEnTexto(idxNuevo);
                JOptionPane.showMessageDialog(this,
                        "Evento " + claveEvento + " creado con éxito con " + inscritos.size() + " competidor(es).\n"
                        + "Los atletas fueron ordenados por su tiempo base real, balanceados en heats y ubicados en carriles centrales.",
                        "Evento Creado", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        panelBotones.add(btnCancelar);
        panelBotones.add(btnConfirmar);

        dialogo.add(panelInfo, BorderLayout.NORTH);
        dialogo.add(new JScrollPane(tablaIns), BorderLayout.CENTER);
        dialogo.add(panelBotones, BorderLayout.SOUTH);
        dialogo.setMinimumSize(new Dimension(560, 320));
        dialogo.setVisible(true);
    }
    // =========================================================================================================

    private void eventoEliminarEvento() {
        int fila = tablaEventosOrg.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un evento de la tabla para eliminarlo.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int conf = JOptionPane.showConfirmDialog(this, "¿Seguro que desea eliminar el evento seleccionado?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION && torneo.eliminarEventoPorIndice(fila)) {
            areaVistaPreviaHeats.setText("");
            areaReportePodio.setText("");
            actualizarTodasLasTablasYCombos();
            JOptionPane.showMessageDialog(this, "Evento eliminado correctamente.", "Eliminación", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ==================== ACTUALIZADO EN SPRINT 4: VALIDACION PREVIA, DQ Y PREMIACION AUTOMATICA ====================
    private void eventoCapturarTiempoDeCarril() {
        int idxEv = cmbEventoCrono.getSelectedIndex();
        int idxHeat = cmbHeatCrono.getSelectedIndex();
        int idxCarrilCombo = cmbCarrilCrono.getSelectedIndex();

        if (idxEv < 0 || idxHeat < 0 || idxCarrilCombo < 0 || idxEv >= torneo.getListaEventos().size()) {
            JOptionPane.showMessageDialog(this, "Seleccione un evento, un heat y un carril válido.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Evento ev = torneo.getListaEventos().get(idxEv);
        if (idxHeat >= ev.getListaHeats().length) {
            return;
        }
        Heat heat = ev.getListaHeats()[idxHeat];

        String textoCarril = cmbCarrilCrono.getSelectedItem().toString();
        int numeroCarril = Integer.parseInt(textoCarril.split(" ")[1]);
        int indiceArregloCarril = numeroCarril - 1;
        RegistroTiempo reg = heat.getCarriles()[indiceArregloCarril];
        String claveEvento = ev.getClaveEvento();

        // PASO 1: Validamos completamente la entrada ANTES de modificar o revertir cualquier premiacion existente
        boolean esDQ = chkDescalificado.isSelected();
        double tiempoIngresado = 0.0;

        if (!esDQ) {
            try {
                tiempoIngresado = Double.parseDouble(txtTiempoSegundos.getText().trim().replace(',', '.'));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error: Ingrese un número decimal válido para los segundos (no ingrese letras ni deje el campo vacío).",
                        "Formato Inválido", JOptionPane.ERROR_MESSAGE);
                return;
            }

            tiempoIngresado = Math.round(tiempoIngresado * 100.0) / 100.0;
            if (!reg.validarTiempo(tiempoIngresado)) {
                double limiteMin = Math.max(1.0, ev.getRecordMundial() - 1.0);
                double limiteMax = ev.getTiempoMaximo();
                JOptionPane.showMessageDialog(this,
                        "Error: Tiempo fuera del rango permitido (" + String.format(Locale.US, "%.2f", tiempoIngresado) + "s).\n"
                        + "Para " + claveEvento + " el tiempo debe estar entre "
                        + String.format(Locale.US, "%.2f", limiteMin) + "s (1s debajo del récord mundial) y "
                        + String.format(Locale.US, "%.2f", limiteMax) + "s.",
                        "Tiempo Rechazado", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // PASO 2: Ya validada la entrada, si el evento ya estaba premiado revertimos antes de aplicar el cambio
        if (ev.isPremiado()) {
            ev.revertirPremiacion();
        }

        // PASO 3: Guardamos el estado DQ o el tiempo oficial validado
        if (esDQ) {
            heat.capturarTiempo(indiceArregloCarril, 0.0, true);
            reg.getAtleta().registrarDescalificacionEnHistorial(claveEvento);
        } else {
            heat.capturarTiempo(indiceArregloCarril, tiempoIngresado, false);
            reg.getAtleta().registrarComparacionTiempo(claveEvento, reg.getTiempoBase(), reg.getTiempoS());
        }

        // PASO 4: Si todos los heats del evento quedaron completos, ejecutamos la premiacion automatica desde Organizador
        String mensajeCierreEvento = torneo.procesarCierreAutomaticoEvento(ev);
        if (mensajeCierreEvento == null) {
            // Si aun faltan carriles por capturar, persistimos cambios actuales en disco
            torneo.guardarAtletasCSV();
            torneo.guardarEventosCSV();
        }

        // PASO 5: Limpiamos campos y refrescamos todas las vistas sin perder el evento/heat actual en cronometraje
        chkDescalificado.setSelected(false);
        txtTiempoSegundos.setEnabled(true);
        txtTiempoSegundos.setText("");

        int siguienteIndice = (idxCarrilCombo + 1 < cmbCarrilCrono.getItemCount()) ? (idxCarrilCombo + 1) : idxCarrilCombo;
        cargarCarrilesEnTablaCrono();
        if (cmbCarrilCrono.getItemCount() > siguienteIndice) {
            cmbCarrilCrono.setSelectedIndex(siguienteIndice);
        }
        refrescarTablaEstadoEventos();
        cargarMatrizEnTabla();
        cargarPodioEnArea();
        actualizarTablasDeAtletasYMedallero();

        // Confirmacion del registro capturado
        if (esDQ) {
            JOptionPane.showMessageDialog(this,
                    "Se registró descalificación (DQ) en el Carril " + numeroCarril
                    + ".\nEl nadador fue desplazado a la última posición del heat y excluido de la premiación.",
                    "Descalificación (DQ)", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Tiempo de " + String.format(Locale.US, "%.2f", reg.getTiempoS())
                    + "s guardado con éxito en el Carril " + numeroCarril + ".",
                    "Tiempo Registrado", JOptionPane.INFORMATION_MESSAGE);
        }

        // Si este carril cerro el evento completo, mostramos el resultado de la premiacion automatica o alerta Swim-Off
        if (mensajeCierreEvento != null) {
            int tipoIcono = ev.isEmpatePendiente() ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE;
            String titulo = ev.isEmpatePendiente() ? "Empate Detectado - Swim-Off" : "Premiación Automática Completada";
            JOptionPane.showMessageDialog(this, mensajeCierreEvento, titulo, tipoIcono);
        }
    }
    // ==============================================================================================================

    // =========================================================================
    // METODOS PARA REFRESCAR LAS TABLAS Y COMBOBOXES DE LA INTERFAZ
    // =========================================================================
    private void limpiarCamposAtleta() {
        txtNombre.setText("");
        txtApellido.setText("");
        cmbSexoAtleta.setEnabled(true);
        btnRegistrarAtleta.setEnabled(true);
        tablaAtletasOrg.clearSelection();
    }

    private void mostrarAsignacionDeCarrilesEnTexto(int indiceEvento) {
        if (indiceEvento < 0 || indiceEvento >= torneo.getListaEventos().size()) {
            return;
        }
        Evento ev = torneo.getListaEventos().get(indiceEvento);
        StringBuilder sb = new StringBuilder();
        sb.append("Evento: ").append(ev.getClaveEvento())
          .append(" | Récord Mundial: ").append(String.format(Locale.US, "%.2f", ev.getRecordMundial()))
          .append("s | Límite Máx: ").append(String.format(Locale.US, "%.0f", ev.getTiempoMaximo()))
          .append("s | Estado: ").append(ev.getEstadoTexto()).append("\n");

        Heat[] heats = ev.getListaHeats();
        for (int i = 0; i < heats.length; i++) {
            sb.append("Heat #").append(heats[i].getNHeat()).append(" -> ");
            RegistroTiempo[] carriles = heats[i].getCarriles();
            for (int j = 0; j < carriles.length; j++) {
                if (carriles[j] != null) {
                    Atleta a = carriles[j].getAtleta();
                    double tb = carriles[j].getTiempoBase();
                    String tbTxt = (tb > 0) ? (String.format(Locale.US, "%.2f", tb) + "s") : "Sin base";
                    sb.append("[Carril ").append(carriles[j].getCarril()).append(": ")
                      .append(a.getNombre()).append(" (").append(tbTxt).append(")]  ");
                }
            }
            sb.append("\n");
        }
        areaVistaPreviaHeats.setText(sb.toString());
    }

    private void actualizarTodasLasTablasYCombos() {
        actualizarTablasDeAtletasYMedallero();
        actualizarTablaYCombosDeEventos();
    }

    private void actualizarTablasDeAtletasYMedallero() {
        modeloAtletasOrg.setRowCount(0);
        modeloPadronAtletas.setRowCount(0);

        // El padron de Organizador y el padron de consulta conservan el orden estable de listaAtletas
        ArrayList<Atleta> lista = torneo.getListaAtletas();
        for (int i = 0; i < lista.size(); i++) {
            Atleta a = lista.get(i);
            String resumenMed = a.getMedallasOro() + " / " + a.getMedallasPlata() + " / " + a.getMedallasBronce();

            modeloAtletasOrg.addRow(new Object[]{
                a.getId(), a.getNombre(), a.getApellido(), a.getSexo(),
                a.mostrarTiemposBase(), resumenMed, a.getPuntosMedallas() + " pts"
            });

            modeloPadronAtletas.addRow(new Object[]{
                a.getId(), a.getNombre() + " " + a.getApellido(), a.getSexo(),
                a.mostrarTiemposBase(), a.getPuntosMedallas() + " pts"
            });
        }

        // El medallero global usa una copia ordenada por puntos ponderados sin desordenar listaAtletas
        modeloMedalleroGlobal.setRowCount(0);
        ArrayList<Atleta> ranking = torneo.obtenerRankingOrdenadoPorPuntos();
        for (int i = 0; i < ranking.size(); i++) {
            Atleta a = ranking.get(i);
            modeloMedalleroGlobal.addRow(new Object[]{
                (i + 1) + "° Lugar", a.getId(), a.getNombre() + " " + a.getApellido(), a.getSexo(),
                a.getMedallasOro(), a.getMedallasPlata(), a.getMedallasBronce(),
                a.getMedallasGanadas(), a.getPuntosMedallas() + " pts"
            });
        }
    }

    // Refresca unicamente las filas de la tabla de eventos (ej. columna Estado) sin reiniciar los combos de cronometraje
    private void refrescarTablaEstadoEventos() {
        int filaSel = tablaEventosOrg.getSelectedRow();
        modeloEventosOrg.setRowCount(0);
        ArrayList<Evento> eventos = torneo.getListaEventos();
        for (int i = 0; i < eventos.size(); i++) {
            Evento ev = eventos.get(i);
            modeloEventosOrg.addRow(new Object[]{
                (i + 1), ev.getDistancia(), ev.getEstilo(), ev.getSexoPermitido(),
                ev.getListaHeats().length, ev.getCarrilesPorHeat(), ev.contarCompetidores(),
                String.format(Locale.US, "%.2f", ev.getRecordMundial()), ev.getEstadoTexto()
            });
        }
        if (filaSel >= 0 && filaSel < modeloEventosOrg.getRowCount()) {
            tablaEventosOrg.setRowSelectionInterval(filaSel, filaSel);
        }
    }

    private void actualizarTablaYCombosDeEventos() {
        refrescarTablaEstadoEventos();
        cmbEventoCrono.removeAllItems();
        cmbEventoMatriz.removeAllItems();
        cmbEventoPodio.removeAllItems();

        ArrayList<Evento> eventos = torneo.getListaEventos();
        for (int i = 0; i < eventos.size(); i++) {
            Evento ev = eventos.get(i);
            String nombreEv = (i + 1) + ". " + ev.getClaveEvento();
            cmbEventoCrono.addItem(nombreEv);
            cmbEventoMatriz.addItem(nombreEv);
            cmbEventoPodio.addItem(nombreEv);
        }

        cargarHeatsEnComboCrono();
        cargarMatrizEnTabla();
        cargarPodioEnArea();
    }

    private void cargarHeatsEnComboCrono() {
        cmbHeatCrono.removeAllItems();
        int idxEv = cmbEventoCrono.getSelectedIndex();
        if (idxEv < 0 || idxEv >= torneo.getListaEventos().size()) {
            lblRecordMundialInfo.setText("Récord Mundial: -- | Rango válido: --");
            modeloCarrilesCrono.setRowCount(0);
            cmbCarrilCrono.removeAllItems();
            lblGanadorHeatInfo.setText("Ganador del Heat: Pendiente de capturar tiempos");
            return;
        }

        Evento ev = torneo.getListaEventos().get(idxEv);
        double minValido = Math.max(1.0, ev.getRecordMundial() - 1.0);
        lblRecordMundialInfo.setText("Récord Mundial: " + String.format(Locale.US, "%.2f", ev.getRecordMundial())
                + "s  |  Rango: " + String.format(Locale.US, "%.2f", minValido)
                + "s - " + String.format(Locale.US, "%.0f", ev.getTiempoMaximo()) + "s");

        Heat[] heats = ev.getListaHeats();
        for (int i = 0; i < heats.length; i++) {
            cmbHeatCrono.addItem("Heat #" + heats[i].getNHeat());
        }
        cargarCarrilesEnTablaCrono();
    }

    // SPRINT 4: Muestra la tabla de carriles ordenada por clasificacion del heat, desplazando DQ siempre al final
    private void cargarCarrilesEnTablaCrono() {
        modeloCarrilesCrono.setRowCount(0);
        cmbCarrilCrono.removeAllItems();

        int idxEv = cmbEventoCrono.getSelectedIndex();
        int idxHeat = cmbHeatCrono.getSelectedIndex();
        if (idxEv < 0 || idxHeat < 0 || idxEv >= torneo.getListaEventos().size()) {
            return;
        }

        Evento ev = torneo.getListaEventos().get(idxEv);
        if (idxHeat >= ev.getListaHeats().length) {
            return;
        }

        Heat heat = ev.getListaHeats()[idxHeat];

        // 1. Llenamos el combo de seleccion en orden numerico de carril (Carril 1, 2, 3...)
        RegistroTiempo[] carriles = heat.getCarriles();
        for (int i = 0; i < carriles.length; i++) {
            if (carriles[i] != null) {
                Atleta a = carriles[i].getAtleta();
                cmbCarrilCrono.addItem("Carril " + carriles[i].getCarril() + " - " + a.getNombre());
            }
        }

        // 2. Llenamos la tabla usando obtenerClasificacionHeat(): los DQ quedan siempre al final del heat
        ArrayList<RegistroTiempo> clasificacion = heat.obtenerClasificacionHeat();
        int lugarActual = 1;
        for (int i = 0; i < clasificacion.size(); i++) {
            RegistroTiempo reg = clasificacion.get(i);
            Atleta a = reg.getAtleta();

            String posTexto;
            String tiempoTexto;
            String estadoTexto;

            if (reg.isDescalificado()) {
                posTexto = "Último (DQ)";
                tiempoTexto = "DQ";
                estadoTexto = "DQ";
            } else if (reg.getTiempoS() > 0) {
                posTexto = lugarActual + "°";
                lugarActual++;
                tiempoTexto = String.format(Locale.US, "%.2f", reg.getTiempoS()) + "s";
                estadoTexto = "Oficial Válido";
            } else {
                posTexto = "--";
                tiempoTexto = "--";
                estadoTexto = "Sin capturar";
            }

            String baseTexto = (reg.getTiempoBase() > 0)
                    ? (String.format(Locale.US, "%.2f", reg.getTiempoBase()) + "s")
                    : "Sin base";

            modeloCarrilesCrono.addRow(new Object[]{
                posTexto,
                "Carril " + reg.getCarril(),
                a.getId(),
                a.getNombre() + " " + a.getApellido(),
                baseTexto,
                tiempoTexto,
                estadoTexto
            });
        }

        lblGanadorHeatInfo.setText(">> Ganador Oficial del Heat #" + heat.getNHeat() + ": " + heat.obtenerResumenGanadorHeat());
    }

    private void cargarMatrizEnTabla() {
        int idxEv = cmbEventoMatriz.getSelectedIndex();
        if (idxEv < 0 || idxEv >= torneo.getListaEventos().size()) {
            modeloMatrizResultados.setRowCount(0);
            modeloMatrizResultados.setColumnCount(0);
            return;
        }

        Evento ev = torneo.getListaEventos().get(idxEv);
        String[][] matriz = ev.genMtRests();
        int numCarriles = ev.getCarrilesPorHeat();

        String[] encabezados = new String[numCarriles + 2];
        encabezados[0] = "Heat";
        for (int c = 0; c < numCarriles; c++) {
            encabezados[c + 1] = "Carril " + (c + 1);
        }
        encabezados[numCarriles + 1] = "Ganador del Heat";

        modeloMatrizResultados.setColumnIdentifiers(encabezados);
        modeloMatrizResultados.setRowCount(0);

        for (int i = 0; i < matriz.length; i++) {
            Object[] fila = new Object[numCarriles + 2];
            fila[0] = "Heat #" + (i + 1);
            for (int j = 0; j < numCarriles; j++) {
                fila[j + 1] = matriz[i][j];
            }
            fila[numCarriles + 1] = ev.getListaHeats()[i].obtenerResumenGanadorHeat();
            modeloMatrizResultados.addRow(fila);
        }
    }

    // SPRINT 4: Muestra automaticamente el podio guardado sin ejecutar ninguna mutacion desde Atleta/Espectador
    private void cargarPodioEnArea() {
        int idxEv = cmbEventoPodio.getSelectedIndex();
        if (idxEv < 0 || idxEv >= torneo.getListaEventos().size()) {
            areaReportePodio.setText("Aún no hay eventos registrados en el torneo.");
            return;
        }

        Evento ev = torneo.getListaEventos().get(idxEv);
        if (!ev.todosLosHeatsFinalizados()) {
            areaReportePodio.setText("--- EVENTO EN CURSO: " + ev.getClaveEvento() + " ---\n\n"
                    + "Aún faltan carriles por cronometrar en los heats de este evento.\n"
                    + "El podio oficial se generará y publicará automáticamente en cuanto el organizador\n"
                    + "capture el tiempo del último carril del último heat.");
            return;
        }

        areaReportePodio.setText("--- PODIO OFICIAL: " + ev.getClaveEvento() + " ---\n\n"
                + ev.getUltimoReportePodio());
    }

    // ==================== METODO PARA APLICAR LA PALETA DE COLORES ====================
    private void aplicarPaletaDeColores() {
        estilizarBoton(btnIrModuloOrganizador, COLOR_ROSA_MAUVE, COLOR_BLANCO);
        estilizarBoton(btnIrModuloAtleta, COLOR_MORADO_LAVANDA, COLOR_BLANCO);

        estilizarBoton(btnRegistrarAtleta, COLOR_AZUL_PROFUNDO, COLOR_BLANCO);
        estilizarBoton(btnModificarAtleta, COLOR_MORADO_LAVANDA, COLOR_BLANCO);
        estilizarBoton(btnCrearEvento, COLOR_AZUL_PROFUNDO, COLOR_BLANCO);
        estilizarBoton(btnCapturarTiempo, COLOR_AZUL_PROFUNDO, COLOR_BLANCO);
        estilizarBoton(btnBuscarPorId, COLOR_MORADO_LAVANDA, COLOR_BLANCO);

        estilizarBoton(btnEliminarAtleta, COLOR_ROSA_MAUVE, COLOR_BLANCO);
        estilizarBoton(btnEliminarEvento, COLOR_ROSA_MAUVE, COLOR_BLANCO);
        estilizarBoton(btnLimpiarCampos, COLOR_GRIS_OSCURO, COLOR_BLANCO);

        JTable[] todasLasTablas = {
            tablaAtletasOrg, tablaEventosOrg, tablaCarrilesCrono,
            tablaPadronAtletas, tablaMatrizResultados, tablaMedalleroGlobal
        };
        for (int i = 0; i < todasLasTablas.length; i++) {
            JTable tabla = todasLasTablas[i];
            tabla.setBackground(COLOR_BLANCO);
            tabla.setGridColor(COLOR_GRIS_BORDE);
            tabla.setSelectionBackground(COLOR_AZUL_CIELO);
            tabla.setSelectionForeground(Color.BLACK);
            tabla.setRowHeight(24);

            tabla.getTableHeader().setOpaque(true);
            tabla.getTableHeader().setBackground(COLOR_AZUL_PROFUNDO);
            tabla.getTableHeader().setForeground(COLOR_BLANCO);
            tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        }

        JTextArea[] areasTexto = {areaVistaPreviaHeats, areaFichaAtleta, areaReportePodio};
        for (int i = 0; i < areasTexto.length; i++) {
            areasTexto[i].setBackground(COLOR_GRIS_FONDO);
        }
    }

    private void estilizarBoton(JButton boton, Color colorFondo, Color colorTexto) {
        boton.setBackground(colorFondo);
        boton.setForeground(colorTexto);
        boton.setFocusPainted(false);
        boton.setFont(new Font("SansSerif", Font.BOLD, 12));
    }
}