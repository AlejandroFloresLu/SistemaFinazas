package vista;

import modelo.Cuenta;
import modelo.Pago;
import modelo.Servicio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Ventana de gestión de pagos del sistema financiero personal.
 * Capa: Vista.
 * Permite registrar, modificar, eliminar y consultar pagos asociados
 * a las cuentas y servicios del sistema. Al abrirse, carga automáticamente
 * las listas de cuentas y servicios disponibles para poblar los combos.
 *
 * @author Alejandro Flores
 */
public class VentanaPagos extends JFrame {

    // Listas de datos maestros cargadas al abrir la ventana
    private final List<Cuenta>   listaCuentas   = new ArrayList<>();
    private final List<Servicio> listaServicios = new ArrayList<>();


    // Componentes de la pestaña Agregar
    private JComboBox<String> cboCuentaAgregar;
    private JComboBox<String> cboServicioAgregar;
    private JComboBox<String> cboTipoAgregar;
    private JTextField        txtMontoAgregar;
    private JTextField        txtDescripcionAgregar;
    private JButton           btnGuardarAgregar;
    private JButton           btnLimpiarAgregar;

    // Componentes de la pestaña Modificar
    private JTable            tablaModificar;
    private DefaultTableModel modeloModificar;
    private JTextField        txtIdModificar;
    private JComboBox<String> cboCuentaModificar;
    private JComboBox<String> cboServicioModificar;
    private JComboBox<String> cboTipoModificar;
    private JTextField        txtMontoModificar;
    private JTextField        txtDescripcionModificar;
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
    private JComboBox<String> cboCuentaFiltro;
    private JComboBox<String> cboServicioFiltro;
    private JComboBox<String> cboTipoFiltro;
    private JButton           btnBuscarGeneral;
    private JButton           btnBuscarParametrizado;
    private JLabel            lblMensajeConsulta;

    /**
     * Constructor que carga los datos maestros y construye la interfaz visual.
     */
    public VentanaPagos() {
        cargarListas();
        initComponentes();
        initEventos();
    }

    /**
     * Carga desde la base de datos las listas de cuentas y servicios activos
     * para poblar los JComboBox de la ventana. Se llama una sola vez al abrir.
     */
    public void cargarListas() {
        listaCuentas.clear();
        listaServicios.clear();
        listaCuentas.addAll(Pago.cargarCuentas());
        listaServicios.addAll(Pago.cargarServicios());
    }

    /**
     * Construye y retorna el array de nombres de cuentas para los JComboBox.
     *
     * @return arreglo de nombres de cuentas activas
     */
    private String[] nombresCuentas() {
        return listaCuentas.stream().map(Cuenta::getNombre).toArray(String[]::new);
    }

    /**
     * Construye y retorna el array de nombres de servicios para los JComboBox.
     *
     * @return arreglo de nombres de servicios activos
     */
    private String[] nombresServicios() {
        return listaServicios.stream().map(Servicio::getNombre).toArray(String[]::new);
    }

    /**
     * Configura la ventana y construye el panel de pestañas con los cuatro modos.
     */
    private void initComponentes() {
        setTitle("Gestión de Pagos");
        setSize(860, 580);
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
     * Construye la pestaña Agregar con el formulario completo de registro de pagos.
     *
     * @return JPanel de la pestaña Agregar
     */
    private JPanel buildTabAgregar() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        cboCuentaAgregar      = new JComboBox<>(nombresCuentas());
        cboServicioAgregar    = new JComboBox<>(nombresServicios());
        cboTipoAgregar        = new JComboBox<>(new String[]{Pago.TIPO_GASTO, Pago.TIPO_INGRESO});
        txtMontoAgregar       = new JTextField();
        txtDescripcionAgregar = new JTextField();

        String[] etiquetas = {"Cuenta:", "Servicio:", "Tipo:", "Monto:", "Descripción (opcional):"};
        JComponent[] campos = {
            cboCuentaAgregar, cboServicioAgregar, cboTipoAgregar,
            txtMontoAgregar, txtDescripcionAgregar
        };
        for (int i = 0; i < campos.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            panel.add(new JLabel(etiquetas[i]), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            panel.add(campos[i], gbc);
        }

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        btnGuardarAgregar = new JButton("💾 Guardar");
        btnGuardarAgregar.setBackground(new Color(46, 204, 113));
        btnGuardarAgregar.setForeground(Color.WHITE);
        btnGuardarAgregar.setFocusPainted(false);
        btnLimpiarAgregar = new JButton("🔄 Limpiar");
        btnLimpiarAgregar.setFocusPainted(false);
        panelBotones.add(btnGuardarAgregar);
        panelBotones.add(btnLimpiarAgregar);

        gbc.gridx = 0; gbc.gridy = campos.length; gbc.gridwidth = 2;
        panel.add(panelBotones, gbc);
        return panel;
    }

    /**
     * Construye la pestaña Modificar con la tabla de pagos y el formulario de edición.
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
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        txtIdModificar          = new JTextField();
        txtIdModificar.setEditable(false);
        txtIdModificar.setBackground(new Color(230, 230, 230));
        cboCuentaModificar      = new JComboBox<>(nombresCuentas());
        cboServicioModificar    = new JComboBox<>(nombresServicios());
        cboTipoModificar        = new JComboBox<>(new String[]{Pago.TIPO_GASTO, Pago.TIPO_INGRESO});
        txtMontoModificar       = new JTextField();
        txtDescripcionModificar = new JTextField();

        String[] etiquetas = {"ID:", "Cuenta:", "Servicio:", "Tipo:", "Monto:", "Descripción:"};
        JComponent[] campos = {
            txtIdModificar, cboCuentaModificar, cboServicioModificar,
            cboTipoModificar, txtMontoModificar, txtDescripcionModificar
        };
        for (int i = 0; i < etiquetas.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            panelFormulario.add(new JLabel(etiquetas[i]), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            panelFormulario.add(campos[i], gbc);
        }

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 4));
        btnCargarModificar = new JButton("📋 Cargar pagos");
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
        btnCargarEliminar = new JButton("📋 Cargar pagos");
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
     * Construye la pestaña Consultar con los combos de filtro y la tabla de resultados.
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

        // Se agrega "(Todos)" al inicio de cada combo para permitir búsqueda sin filtro
        cboCuentaFiltro   = new JComboBox<>(prependTodos(nombresCuentas()));
        cboServicioFiltro = new JComboBox<>(prependTodos(nombresServicios()));
        cboTipoFiltro     = new JComboBox<>(new String[]{"(Todos)", Pago.TIPO_GASTO, Pago.TIPO_INGRESO});

        String[] etiquetas = {"Cuenta:", "Servicio:", "Tipo:"};
        JComboBox<?>[] combos = {cboCuentaFiltro, cboServicioFiltro, cboTipoFiltro};
        for (int i = 0; i < etiquetas.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            panelFiltros.add(new JLabel(etiquetas[i]), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            panelFiltros.add(combos[i], gbc);
        }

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
     * Crea el modelo de tabla estándar para pagos con columnas predefinidas
     * y con la edición de celdas desactivada.
     *
     * @return DefaultTableModel configurado para pagos
     */
    private DefaultTableModel crearModeloTabla() {
        return new DefaultTableModel(
            new Object[]{"ID", "Cuenta", "Servicio", "Tipo", "Monto", "Descripción", "Estado"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
    }

    /**
     * Agrega la opción "(Todos)" al inicio de un arreglo de Strings,
     * para usarla en los combos de filtro de la pestaña Consultar.
     *
     * @param arreglo arreglo original de nombres
     * @return nuevo arreglo con "(Todos)" como primer elemento
     */
    private String[] prependTodos(String[] arreglo) {
        String[] resultado = new String[arreglo.length + 1];
        resultado[0] = "(Todos)";
        System.arraycopy(arreglo, 0, resultado, 1, arreglo.length);
        return resultado;
    }

    /**
     * Registra los listeners de todos los botones de la ventana.
     */
    private void initEventos() {

        // ── Pestaña Agregar ───────────────────────────────────────────────────
        btnGuardarAgregar.addActionListener(e -> {
            if (listaCuentas.isEmpty() || listaServicios.isEmpty()) {
                mostrarMensaje("No hay cuentas o servicios disponibles. Registre primero.");
                return;
            }
            Cuenta   cuentaSeleccionada   = listaCuentas.get(cboCuentaAgregar.getSelectedIndex());
            Servicio servicioSeleccionado = listaServicios.get(cboServicioAgregar.getSelectedIndex());

            Pago pago = new Pago();
            pago.setCuenta(cuentaSeleccionada);
            pago.setServicio(servicioSeleccionado);
            pago.setTipo((String) cboTipoAgregar.getSelectedItem());
            pago.setDescripcion(txtDescripcionAgregar.getText().trim());

            try {
                pago.setMonto(Double.parseDouble(txtMontoAgregar.getText().trim()));
            } catch (NumberFormatException ex) {
                mostrarMensaje("El monto debe ser un número válido mayor que 0.");
                return;
            }

            // La validación del monto se realiza en el modelo antes de delegar al MD
            if (!pago.validarMonto()) {
                mostrarMensaje("El monto debe ser mayor que 0.");
                return;
            }
            boolean guardado = pago.grabarPago();
            if (guardado) {
                mostrarMensaje("✅ Pago registrado exitosamente.");
                txtMontoAgregar.setText("");
                txtDescripcionAgregar.setText("");
            } else {
                mostrarMensaje("❌ No se pudo registrar el pago.");
            }
        });

        btnLimpiarAgregar.addActionListener(e -> {
            cboCuentaAgregar.setSelectedIndex(0);
            cboServicioAgregar.setSelectedIndex(0);
            cboTipoAgregar.setSelectedIndex(0);
            txtMontoAgregar.setText("");
            txtDescripcionAgregar.setText("");
        });

        // ── Pestaña Modificar ─────────────────────────────────────────────────
        btnCargarModificar.addActionListener(e ->
            mostrarListado(Pago.cargarPagosListTodos(), modeloModificar));

        // Al seleccionar una fila, se pre-puebla el formulario con sus datos
        tablaModificar.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaModificar.getSelectedRow() >= 0) {
                int fila = tablaModificar.getSelectedRow();
                txtIdModificar.setText(modeloModificar.getValueAt(fila, 0).toString());
                txtMontoModificar.setText(modeloModificar.getValueAt(fila, 4).toString());
                txtDescripcionModificar.setText(modeloModificar.getValueAt(fila, 5).toString());
                cboTipoModificar.setSelectedItem(modeloModificar.getValueAt(fila, 3).toString());
            }
        });

        btnGuardarModificar.addActionListener(e -> {
            if (txtIdModificar.getText().isEmpty()) {
                mostrarMensaje("Seleccione un pago de la tabla primero.");
                return;
            }
            Cuenta   cuentaSeleccionada   = listaCuentas.get(cboCuentaModificar.getSelectedIndex());
            Servicio servicioSeleccionado = listaServicios.get(cboServicioModificar.getSelectedIndex());

            Pago pago = new Pago();
            pago.setIdPago(Integer.parseInt(txtIdModificar.getText()));
            pago.setCuenta(cuentaSeleccionada);
            pago.setServicio(servicioSeleccionado);
            pago.setTipo((String) cboTipoModificar.getSelectedItem());
            pago.setDescripcion(txtDescripcionModificar.getText().trim());
            pago.setEstado(true);

            try {
                pago.setMonto(Double.parseDouble(txtMontoModificar.getText().trim()));
            } catch (NumberFormatException ex) {
                mostrarMensaje("El monto debe ser un número válido mayor que 0.");
                return;
            }
            if (!pago.validarMonto()) {
                mostrarMensaje("El monto debe ser mayor que 0.");
                return;
            }
            boolean modificado = pago.modificarPago();
            if (modificado) {
                mostrarMensaje("✅ Pago modificado exitosamente.");
                mostrarListado(Pago.cargarPagosListTodos(), modeloModificar);
            } else {
                mostrarMensaje("❌ No se pudo modificar el pago.");
            }
        });

        // ── Pestaña Eliminar ──────────────────────────────────────────────────
        btnCargarEliminar.addActionListener(e ->
            mostrarListado(Pago.cargarPagosListTodos(), modeloEliminar));

        btnEliminar.addActionListener(e -> {
            int filaSeleccionada = tablaEliminar.getSelectedRow();
            if (filaSeleccionada < 0) {
                mostrarMensaje("Seleccione un pago de la tabla primero.");
                return;
            }
            Pago pago = new Pago();
            pago.setIdPago(
                Integer.parseInt(modeloEliminar.getValueAt(filaSeleccionada, 0).toString())
            );
            // La eliminación de pagos es física (DELETE), no lógica
            int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea eliminar definitivamente el pago seleccionado?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            if (confirmacion == JOptionPane.YES_OPTION) {
                boolean eliminado = pago.eliminarPago();
                if (eliminado) {
                    mostrarMensaje("✅ Pago eliminado exitosamente.");
                    mostrarListado(Pago.cargarPagosListTodos(), modeloEliminar);
                } else {
                    mostrarMensaje("❌ No se pudo eliminar el pago.");
                }
            }
        });

        // ── Pestaña Consultar — búsqueda general ──────────────────────────────
        btnBuscarGeneral.addActionListener(e -> {
            java.util.List<Pago> lista = Pago.consultarListTodos();
            mostrarListado(lista, modeloConsultar);
            lblMensajeConsulta.setText(
                modeloConsultar.getRowCount() == 0 ? "No hay pagos registrados." : ""
            );
        });

        // ── Pestaña Consultar — búsqueda con filtros ──────────────────────────
        btnBuscarParametrizado.addActionListener(e -> {
            Pago filtro = new Pago();

            // Solo se filtra por cuenta si el usuario eligió una específica
            int indiceCuenta = cboCuentaFiltro.getSelectedIndex();
            if (indiceCuenta > 0 && indiceCuenta - 1 < listaCuentas.size()) {
                filtro.setCuenta(listaCuentas.get(indiceCuenta - 1));
            }

            // Solo se filtra por servicio si el usuario eligió uno específico
            int indiceServicio = cboServicioFiltro.getSelectedIndex();
            if (indiceServicio > 0 && indiceServicio - 1 < listaServicios.size()) {
                filtro.setServicio(listaServicios.get(indiceServicio - 1));
            }

            String tipoSeleccionado = (String) cboTipoFiltro.getSelectedItem();
            if (!"(Todos)".equals(tipoSeleccionado)) {
                filtro.setTipo(tipoSeleccionado);
            }

            java.util.List<Pago> lista = filtro.consultarListFiltro();
            mostrarListado(lista, modeloConsultar);
            lblMensajeConsulta.setText(
                modeloConsultar.getRowCount() == 0
                    ? "No se encontraron resultados para su búsqueda."
                    : ""
            );
        });
    }

    /**
     * Puebla un JTable con los datos de un ResultSet de pagos.
     * Limpia las filas anteriores antes de cargar los nuevos datos.
     *
     * @param rs     ResultSet con columnas: id_pago, cuenta, servicio, tipo, monto, descripcion, estado
     * @param modelo DefaultTableModel de la tabla destino
     */
    public void mostrarListado(java.util.List<Pago> lista, DefaultTableModel modelo) {
        modelo.setRowCount(0);
        if (lista == null) return;
        for (Pago p : lista) {
            modelo.addRow(new Object[]{
                p.getIdPago(),
                p.getCuentaNombre(),
                p.getServicioNombre(),
                p.getTipo(),
                p.getMonto(),
                p.getDescripcion(),
                p.getEstado() ? "Activo" : "Inactivo"
            });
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
