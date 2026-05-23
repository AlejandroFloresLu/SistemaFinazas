package vista;


import modelo.Servicio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Ventana de gestión de servicios del sistema financiero personal.
 * Capa: Vista.
 * Accesible únicamente por usuarios con rol Admin. Permite registrar,
 * modificar, eliminar y consultar los servicios o categorías de pago.
 * La eliminación está bloqueada si el servicio tiene pagos activos asociados.
 *
 * @author Alejandro Flores
 */
public class VentanaServicios extends JFrame {

    // Componentes de la pestaña Agregar
    private JTextField txtNombreAgregar;
    private JButton    btnGuardarAgregar;
    private JButton    btnLimpiarAgregar;

    // Componentes de la pestaña Modificar
    private JTable            tablaModificar;
    private DefaultTableModel modeloModificar;
    private JTextField        txtIdModificar;
    private JTextField        txtNombreModificar;
    private JButton           btnCargarModificar;
    private JButton           btnGuardarModificar;

    // Componentes de la pestaña Eliminar
    private JTable            tablaEliminar;
    private DefaultTableModel modeloEliminar;
    private JButton           btnCargarEliminar;
    private JButton           btnEliminar;

    // Componentes de la pestaña Consultar
    private JTable            tablaConsultar;
    private DefaultTableModel modeloConsultar;
    private JTextField        txtNombreFiltro;
    private JButton           btnBuscarGeneral;
    private JButton           btnBuscarParametrizado;
    private JLabel            lblMensajeConsulta;



    /**
     * Constructor que inicializa todos los componentes visuales y sus eventos.
     */
    public VentanaServicios() {
        initComponentes();
        initEventos();
    }

    /**
     * Configura la ventana y construye el panel de pestañas con los cuatro modos.
     */
    private void initComponentes() {
        setTitle("Gestión de Servicios — Solo Admin");
        setSize(760, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTabbedPane panelPestanas = new JTabbedPane();
        panelPestanas.setFont(new Font("SansSerif", Font.BOLD, 13));
        panelPestanas.addTab("➕ Agregar",   buildTabAgregar());
        panelPestanas.addTab("✏️ Modificar", buildTabModificar());
        panelPestanas.addTab("🗑️ Eliminar",  buildTabEliminar());
        panelPestanas.addTab("🔍 Consultar", buildTabConsultar());
        add(panelPestanas);
    }

    /**
     * Construye la pestaña Agregar con el campo de nombre y los botones de acción.
     *
     * @return JPanel de la pestaña Agregar
     */
    private JPanel buildTabAgregar() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 8, 10, 8);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(new JLabel("Nombre del Servicio:"), gbc);
        txtNombreAgregar = new JTextField();
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(txtNombreAgregar, gbc);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        btnGuardarAgregar = new JButton("💾 Guardar");
        btnGuardarAgregar.setBackground(new Color(155, 89, 182));
        btnGuardarAgregar.setForeground(Color.WHITE);
        btnGuardarAgregar.setFocusPainted(false);
        btnLimpiarAgregar = new JButton("🔄 Limpiar");
        btnLimpiarAgregar.setFocusPainted(false);
        panelBotones.add(btnGuardarAgregar);
        panelBotones.add(btnLimpiarAgregar);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        panel.add(panelBotones, gbc);
        return panel;
    }

    /**
     * Construye la pestaña Modificar con la tabla de selección y el formulario de edición.
     *
     * @return JPanel de la pestaña Modificar
     */
    private JPanel buildTabModificar() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloModificar = crearModeloTabla();
        tablaModificar  = new JTable(modeloModificar);
        tablaModificar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(tablaModificar);
        scroll.setPreferredSize(new Dimension(0, 200));

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        txtIdModificar = new JTextField();
        txtIdModificar.setEditable(false);
        txtIdModificar.setBackground(new Color(230, 230, 230));
        txtNombreModificar = new JTextField();

        String[] etiquetas = {"ID:", "Nombre:"};
        JComponent[] campos = {txtIdModificar, txtNombreModificar};
        for (int i = 0; i < etiquetas.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            panelFormulario.add(new JLabel(etiquetas[i]), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            panelFormulario.add(campos[i], gbc);
        }

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 4));
        btnCargarModificar = new JButton("📋 Cargar servicios");
        btnCargarModificar.setFocusPainted(false);
        btnGuardarModificar = new JButton("💾 Guardar cambios");
        btnGuardarModificar.setBackground(new Color(52, 152, 219));
        btnGuardarModificar.setForeground(Color.WHITE);
        btnGuardarModificar.setFocusPainted(false);
        panelBotones.add(btnCargarModificar);
        panelBotones.add(btnGuardarModificar);

        panel.add(scroll,          BorderLayout.NORTH);
        panel.add(panelFormulario, BorderLayout.CENTER);
        panel.add(panelBotones,    BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Construye la pestaña Eliminar con la tabla de selección y el botón de eliminación.
     *
     * @return JPanel de la pestaña Eliminar
     */
    private JPanel buildTabEliminar() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloEliminar = crearModeloTabla();
        tablaEliminar  = new JTable(modeloEliminar);
        tablaEliminar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 4));
        btnCargarEliminar = new JButton("📋 Cargar servicios");
        btnCargarEliminar.setFocusPainted(false);
        btnEliminar = new JButton("🗑️ Eliminar seleccionado");
        btnEliminar.setBackground(new Color(231, 76, 60));
        btnEliminar.setForeground(Color.WHITE);
        btnEliminar.setFocusPainted(false);
        panelBotones.add(btnCargarEliminar);
        panelBotones.add(btnEliminar);

        panel.add(new JScrollPane(tablaEliminar), BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Construye la pestaña Consultar con el campo de búsqueda por nombre
     * y la tabla de resultados.
     *
     * @return JPanel de la pestaña Consultar
     */
    private JPanel buildTabConsultar() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelFiltros = new JPanel(new GridBagLayout());
        panelFiltros.setBorder(BorderFactory.createTitledBorder("Filtros de búsqueda"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panelFiltros.add(new JLabel("Nombre:"), gbc);
        txtNombreFiltro = new JTextField();
        gbc.gridx = 1; gbc.weightx = 1;
        panelFiltros.add(txtNombreFiltro, gbc);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 4));
        btnBuscarGeneral = new JButton("🔍 Mostrar todos");
        btnBuscarGeneral.setFocusPainted(false);
        btnBuscarParametrizado = new JButton("🔎 Buscar con filtros");
        btnBuscarParametrizado.setBackground(new Color(52, 152, 219));
        btnBuscarParametrizado.setForeground(Color.WHITE);
        btnBuscarParametrizado.setFocusPainted(false);
        panelBotones.add(btnBuscarGeneral);
        panelBotones.add(btnBuscarParametrizado);

        JPanel panelSuperior = new JPanel(new BorderLayout(5, 5));
        panelSuperior.add(panelFiltros, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        modeloConsultar    = crearModeloTabla();
        tablaConsultar     = new JTable(modeloConsultar);
        lblMensajeConsulta = new JLabel("", SwingConstants.CENTER);
        lblMensajeConsulta.setForeground(new Color(180, 50, 50));

        panel.add(panelSuperior, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaConsultar), BorderLayout.CENTER);
        panel.add(lblMensajeConsulta, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Crea el modelo de tabla estándar para servicios con columnas predefinidas
     * y con la edición de celdas desactivada.
     *
     * @return DefaultTableModel configurado para servicios
     */
    private DefaultTableModel crearModeloTabla() {
        return new DefaultTableModel(
            new Object[]{"ID", "Nombre", "Estado"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
    }

    /**
     * Registra los listeners de todos los botones de la ventana.
     */
    private void initEventos() {

        // ── Pestaña Agregar ───────────────────────────────────────────────────
        btnGuardarAgregar.addActionListener(e -> {
            Servicio servicio = new Servicio();
            servicio.setNombre(txtNombreAgregar.getText());

            if (!servicio.verificarDP()) {
                mostrarMensaje("El nombre del servicio no puede estar vacío.");
                return;
            }
            boolean guardado = servicio.grabarDP();
            if (guardado) {
                mostrarMensaje("✅ Servicio registrado exitosamente.");
                txtNombreAgregar.setText("");
            } else {
                mostrarMensaje("❌ No se pudo registrar. Es posible que el nombre ya exista.");
            }
        });

        btnLimpiarAgregar.addActionListener(e -> txtNombreAgregar.setText(""));

        // ── Pestaña Modificar ─────────────────────────────────────────────────
        btnCargarModificar.addActionListener(e ->
            mostrarListado(Servicio.cargarServiciosTodos(), modeloModificar));

        // Al seleccionar una fila, se pre-puebla el formulario con sus datos
        tablaModificar.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaModificar.getSelectedRow() >= 0) {
                int fila = tablaModificar.getSelectedRow();
                txtIdModificar.setText(modeloModificar.getValueAt(fila, 0).toString());
                txtNombreModificar.setText(modeloModificar.getValueAt(fila, 1).toString());
            }
        });

        btnGuardarModificar.addActionListener(e -> {
            if (txtIdModificar.getText().isEmpty()) {
                mostrarMensaje("Seleccione un servicio de la tabla primero.");
                return;
            }
            Servicio servicio = new Servicio();
            servicio.setIdServicio(Integer.parseInt(txtIdModificar.getText()));
            servicio.setNombre(txtNombreModificar.getText());
            servicio.setEstado(true);

            if (!servicio.verificarDP()) {
                mostrarMensaje("El nombre del servicio no puede estar vacío.");
                return;
            }
            boolean modificado = servicio.modificarDP();
            if (modificado) {
                mostrarMensaje("✅ Servicio modificado exitosamente.");
                mostrarListado(Servicio.cargarServiciosTodos(), modeloModificar);
            } else {
                mostrarMensaje("❌ No se pudo modificar. Es posible que el nombre ya exista.");
            }
        });

        // ── Pestaña Eliminar ──────────────────────────────────────────────────
        btnCargarEliminar.addActionListener(e ->
            mostrarListado(Servicio.cargarServiciosTodos(), modeloEliminar));

        btnEliminar.addActionListener(e -> {
            int filaSeleccionada = tablaEliminar.getSelectedRow();
            if (filaSeleccionada < 0) {
                mostrarMensaje("Seleccione un servicio de la tabla primero.");
                return;
            }
            Servicio servicio = new Servicio();
            servicio.setIdServicio(
                Integer.parseInt(modeloEliminar.getValueAt(filaSeleccionada, 0).toString())
            );
            servicio.setNombre(modeloEliminar.getValueAt(filaSeleccionada, 1).toString());

            // No se puede eliminar si el servicio tiene pagos registrados
            if (servicio.verificarMovimientos()) {
                mostrarMensaje("⚠️ No se puede eliminar: el servicio tiene pagos asociados.");
                return;
            }
            int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea eliminar el servicio \"" + servicio.getNombre() + "\"?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
            );
            if (confirmacion == JOptionPane.YES_OPTION) {
                boolean eliminado = servicio.borrarDP();
                if (eliminado) {
                    mostrarMensaje("✅ Servicio eliminado exitosamente.");
                    mostrarListado(Servicio.cargarServiciosTodos(), modeloEliminar);
                } else {
                    mostrarMensaje("❌ No se pudo eliminar el servicio.");
                }
            }
        });

        // ── Pestaña Consultar — búsqueda general ──────────────────────────────
        btnBuscarGeneral.addActionListener(e -> {
            ResultSet rs = Servicio.consultarTodos();
            mostrarListado(rs, modeloConsultar);
            lblMensajeConsulta.setText(
                modeloConsultar.getRowCount() == 0 ? "No hay servicios registrados." : ""
            );
        });

        // ── Pestaña Consultar — búsqueda con filtro por nombre ────────────────
        btnBuscarParametrizado.addActionListener(e -> {
            Servicio filtro = new Servicio();
            filtro.setNombre(txtNombreFiltro.getText());

            ResultSet rs = filtro.consultarFiltro();
            mostrarListado(rs, modeloConsultar);
            lblMensajeConsulta.setText(
                modeloConsultar.getRowCount() == 0
                    ? "No se encontraron resultados para su búsqueda."
                    : ""
            );
        });
    }

    /**
     * Puebla un JTable con los datos de un ResultSet de servicios.
     * Limpia las filas anteriores antes de cargar los nuevos datos.
     *
     * @param rs     ResultSet con columnas: id_servicio, nombre, estado
     * @param modelo DefaultTableModel de la tabla destino
     */
    public void mostrarListado(ResultSet rs, DefaultTableModel modelo) {
        modelo.setRowCount(0);
        if (rs == null) return;
        try {
            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("id_servicio"),
                    rs.getString("nombre"),
                    rs.getBoolean("estado") ? "Activo" : "Inactivo"
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Muestra un cuadro de diálogo informativo al usuario.
     *
     * @param texto mensaje que se mostrará en el diálogo
     */
    public void mostrarMensaje(String texto) {
        JOptionPane.showMessageDialog(this, texto, "Información", JOptionPane.INFORMATION_MESSAGE);
    }
}
