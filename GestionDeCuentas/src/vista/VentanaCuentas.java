package vista;


import modelo.Cuenta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Ventana de gestión de cuentas financieras del sistema.
 * Capa: Vista.
 * Ofrece cuatro pestañas operativas: Agregar, Modificar, Eliminar y Consultar.
 * Toda la lógica de negocio y acceso a datos se delega en las capas
 * correspondientes; esta clase solo gestiona la interacción con el usuario.
 *
 * @author Alejandro Flores
 */
public class VentanaCuentas extends JFrame {

    // Componentes de la pestaña Agregar
    private JComboBox<String> cboTipoCuentaAgregar;
    private JTextField        txtNombreAgregar;
    private JButton           btnGuardarAgregar;
    private JButton           btnLimpiarAgregar;

    // Componentes de la pestaña Modificar
    private JTable            tablaModificar;
    private DefaultTableModel modeloModificar;
    private JTextField        txtIdModificar;
    private JComboBox<String> cboTipoCuentaModificar;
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
    private JComboBox<String> cboTipoFiltro;
    private JTextField        txtNombreFiltro;
    private JButton           btnBuscarGeneral;
    private JButton           btnBuscarParametrizado;
    private JLabel            lblMensajeConsulta;



    /**
     * Constructor que inicializa todos los componentes visuales y sus eventos.
     */
    public VentanaCuentas() {
        initComponentes();
        initEventos();
    }

    /**
     * Configura la ventana principal y construye el panel de pestañas
     * con cada uno de los cuatro modos de operación disponibles.
     */
    private void initComponentes() {
        setTitle("Gestión de Cuentas");
        setSize(800, 560);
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
     * Construye el panel de la pestaña Agregar con el formulario
     * de ingreso de datos y los botones de acción.
     *
     * @return JPanel listo para agregar al TabbedPane
     */
    private JPanel buildTabAgregar() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(new JLabel("Tipo de Cuenta:"), gbc);
        cboTipoCuentaAgregar = new JComboBox<>(Cuenta.TIPOS_VALIDOS);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(cboTipoCuentaAgregar, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(new JLabel("Nombre:"), gbc);
        txtNombreAgregar = new JTextField();
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(txtNombreAgregar, gbc);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        btnGuardarAgregar = new JButton("💾 Guardar");
        btnGuardarAgregar.setBackground(new Color(46, 204, 113));
        btnGuardarAgregar.setForeground(Color.WHITE);
        btnGuardarAgregar.setFocusPainted(false);
        btnLimpiarAgregar = new JButton("🔄 Limpiar");
        btnLimpiarAgregar.setFocusPainted(false);
        panelBotones.add(btnGuardarAgregar);
        panelBotones.add(btnLimpiarAgregar);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        panel.add(panelBotones, gbc);
        return panel;
    }

    /**
     * Construye el panel de la pestaña Modificar con la tabla de selección
     * y el formulario de edición de datos existentes.
     *
     * @return JPanel listo para agregar al TabbedPane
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
        cboTipoCuentaModificar = new JComboBox<>(Cuenta.TIPOS_VALIDOS);
        txtNombreModificar = new JTextField();

        String[] etiquetas = {"ID:", "Tipo de Cuenta:", "Nombre:"};
        JComponent[] campos = {txtIdModificar, cboTipoCuentaModificar, txtNombreModificar};
        for (int i = 0; i < etiquetas.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            panelFormulario.add(new JLabel(etiquetas[i]), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            panelFormulario.add(campos[i], gbc);
        }

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 4));
        btnCargarModificar = new JButton("📋 Cargar cuentas");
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
     * Construye el panel de la pestaña Eliminar con la tabla de selección
     * y el botón de eliminación con confirmación previa.
     *
     * @return JPanel listo para agregar al TabbedPane
     */
    private JPanel buildTabEliminar() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloEliminar = crearModeloTabla();
        tablaEliminar  = new JTable(modeloEliminar);
        tablaEliminar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 4));
        btnCargarEliminar = new JButton("📋 Cargar cuentas");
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
     * Construye el panel de la pestaña Consultar con los filtros de búsqueda,
     * la tabla de resultados y el mensaje de estado de la consulta.
     *
     * @return JPanel listo para agregar al TabbedPane
     */
    private JPanel buildTabConsultar() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelFiltros = new JPanel(new GridBagLayout());
        panelFiltros.setBorder(BorderFactory.createTitledBorder("Filtros de búsqueda"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        // La opción "(Todos)" permite consultar sin filtrar por tipo
        String[] tiposConOpcionTodos = {
            "(Todos)",
            Cuenta.TIPO_DINERO_DISPONIBLE,
            Cuenta.TIPO_TARJETAS_CREDITO,
            Cuenta.TIPO_DEUDAS_PRESTAMOS,
            Cuenta.TIPO_INVERSIONES_AHORROS
        };

        gbc.gridx = 0; gbc.gridy = 0;
        panelFiltros.add(new JLabel("Tipo:"), gbc);
        cboTipoFiltro = new JComboBox<>(tiposConOpcionTodos);
        gbc.gridx = 1; gbc.weightx = 1;
        panelFiltros.add(cboTipoFiltro, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panelFiltros.add(new JLabel("Nombre:"), gbc);
        txtNombreFiltro = new JTextField();
        gbc.gridx = 1; gbc.weightx = 1;
        panelFiltros.add(txtNombreFiltro, gbc);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 4));
        btnBuscarGeneral = new JButton("🔍 Mostrar todas");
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
     * Crea un modelo de tabla estándar para cuentas, con las columnas predefinidas
     * y con la edición de celdas desactivada para evitar modificaciones accidentales.
     *
     * @return DefaultTableModel configurado para cuentas
     */
    private DefaultTableModel crearModeloTabla() {
        return new DefaultTableModel(
            new Object[]{"ID", "Tipo de Cuenta", "Nombre", "Estado"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
    }

    /**
     * Registra los listeners de todos los botones de la ventana,
     * conectando cada acción visual con la lógica de negocio correspondiente.
     */
    private void initEventos() {

        // ── Pestaña Agregar ───────────────────────────────────────────────────
        btnGuardarAgregar.addActionListener(e -> {
            Cuenta cuenta = new Cuenta();
            cuenta.setTipoCuenta((String) cboTipoCuentaAgregar.getSelectedItem());
            cuenta.setNombre(txtNombreAgregar.getText());

            if (!cuenta.verificarDP()) {
                mostrarMensaje("El nombre no puede estar vacío y el tipo debe ser válido.");
                return;
            }
            boolean guardado = cuenta.grabarDP();
            if (guardado) {
                mostrarMensaje("✅ Cuenta registrada exitosamente.");
                txtNombreAgregar.setText("");
            } else {
                mostrarMensaje("❌ No se pudo registrar. Es posible que el nombre ya exista.");
            }
        });

        btnLimpiarAgregar.addActionListener(e -> {
            txtNombreAgregar.setText("");
            cboTipoCuentaAgregar.setSelectedIndex(0);
        });

        // ── Pestaña Modificar ─────────────────────────────────────────────────
        btnCargarModificar.addActionListener(e ->
            mostrarListado(Cuenta.cargarCuentasTodos(), modeloModificar));

        // Al seleccionar una fila, se pre-puebla el formulario con sus datos
        tablaModificar.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaModificar.getSelectedRow() >= 0) {
                int fila = tablaModificar.getSelectedRow();
                txtIdModificar.setText(modeloModificar.getValueAt(fila, 0).toString());
                cboTipoCuentaModificar.setSelectedItem(
                    modeloModificar.getValueAt(fila, 1).toString()
                );
                txtNombreModificar.setText(modeloModificar.getValueAt(fila, 2).toString());
            }
        });

        btnGuardarModificar.addActionListener(e -> {
            if (txtIdModificar.getText().isEmpty()) {
                mostrarMensaje("Seleccione una cuenta de la tabla primero.");
                return;
            }
            Cuenta cuenta = new Cuenta();
            cuenta.setIdCuenta(Integer.parseInt(txtIdModificar.getText()));
            cuenta.setTipoCuenta((String) cboTipoCuentaModificar.getSelectedItem());
            cuenta.setNombre(txtNombreModificar.getText());
            cuenta.setEstado(true);

            if (!cuenta.verificarDP()) {
                mostrarMensaje("El nombre no puede estar vacío y el tipo debe ser válido.");
                return;
            }
            boolean modificado = cuenta.modificarDP();
            if (modificado) {
                mostrarMensaje("✅ Cuenta modificada exitosamente.");
                mostrarListado(Cuenta.cargarCuentasTodos(), modeloModificar);
            } else {
                mostrarMensaje("❌ No se pudo modificar. Es posible que el nombre ya exista.");
            }
        });

        // ── Pestaña Eliminar ──────────────────────────────────────────────────
        btnCargarEliminar.addActionListener(e ->
            mostrarListado(Cuenta.cargarCuentasTodos(), modeloEliminar));

        btnEliminar.addActionListener(e -> {
            int filaSeleccionada = tablaEliminar.getSelectedRow();
            if (filaSeleccionada < 0) {
                mostrarMensaje("Seleccione una cuenta de la tabla primero.");
                return;
            }
            Cuenta cuenta = new Cuenta();
            cuenta.setIdCuenta(
                Integer.parseInt(modeloEliminar.getValueAt(filaSeleccionada, 0).toString())
            );
            cuenta.setNombre(modeloEliminar.getValueAt(filaSeleccionada, 2).toString());

            // No se puede eliminar si la cuenta tiene pagos registrados
            if (cuenta.verificarMovimientos()) {
                mostrarMensaje("⚠️ No se puede eliminar: la cuenta tiene pagos asociados.");
                return;
            }
            int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea eliminar la cuenta \"" + cuenta.getNombre() + "\"?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
            );
            if (confirmacion == JOptionPane.YES_OPTION) {
                boolean eliminado = cuenta.borrarDP();
                if (eliminado) {
                    mostrarMensaje("✅ Cuenta eliminada exitosamente.");
                    mostrarListado(Cuenta.cargarCuentasTodos(), modeloEliminar);
                } else {
                    mostrarMensaje("❌ No se pudo eliminar la cuenta.");
                }
            }
        });

        // ── Pestaña Consultar — búsqueda general ──────────────────────────────
        btnBuscarGeneral.addActionListener(e -> {
            ResultSet rs = Cuenta.consultarTodos();
            mostrarListado(rs, modeloConsultar);
            lblMensajeConsulta.setText(
                modeloConsultar.getRowCount() == 0 ? "No hay cuentas registradas." : ""
            );
        });

        // ── Pestaña Consultar — búsqueda con filtros ──────────────────────────
        btnBuscarParametrizado.addActionListener(e -> {
            Cuenta filtro = new Cuenta();
            String tipoSeleccionado = (String) cboTipoFiltro.getSelectedItem();

            // Solo se aplica el filtro de tipo si el usuario eligió uno específico
            if (!"(Todos)".equals(tipoSeleccionado)) {
                filtro.setTipoCuenta(tipoSeleccionado);
            }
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
     * Puebla un JTable con los datos de un ResultSet de cuentas.
     * Limpia las filas anteriores antes de cargar los nuevos datos.
     *
     * @param rs     ResultSet con columnas: id_cuenta, tipo_cuenta, nombre, estado
     * @param modelo DefaultTableModel de la tabla destino
     */
    public void mostrarListado(ResultSet rs, DefaultTableModel modelo) {
        modelo.setRowCount(0);
        if (rs == null) return;
        try {
            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("id_cuenta"),
                    rs.getString("tipo_cuenta"),
                    rs.getString("nombre"),
                    rs.getBoolean("estado") ? "Activa" : "Inactiva"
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
