package vista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Ventana principal del sistema de Gestión de Cuentas Personales.
 * Capa: Vista.
 * Actúa como punto de entrada a los tres módulos funcionales del sistema:
 * Cuentas, Pagos y Servicios. Cada botón abre la ventana correspondiente.
 *
 * @author Alejandro Flores
 */
public class MenuPrincipal extends JFrame {

    private JButton btnCuentas;
    private JButton btnPagos;
    private JButton btnServicios;

    /**
     * Constructor que inicializa y configura todos los componentes de la ventana.
     */
    public MenuPrincipal() {
        initComponentes();
        initEventos();
    }

    /**
     * Configura la estructura visual de la ventana principal con su título,
     * panel de fondo degradado, etiquetas y los tres botones de navegación.
     */
    private void initComponentes() {
        setTitle("Sistema de Gestión de Cuentas Personales");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 360);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel principal con fondo degradado de azul oscuro a azul medio
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );
                GradientPaint degradado = new GradientPaint(
                    0, 0, new Color(30, 60, 114),
                    0, getHeight(), new Color(42, 82, 152)
                );
                g2d.setPaint(degradado);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // Título y subtítulo del sistema
        JLabel lblTitulo = new JLabel("Gestión de Cuentas", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSubtitulo = new JLabel("Sistema de Finanzas Personales", SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(180, 200, 255));

        JPanel panelTitulo = new JPanel(new GridLayout(2, 1, 0, 6));
        panelTitulo.setOpaque(false);
        panelTitulo.add(lblTitulo);
        panelTitulo.add(lblSubtitulo);

        // Panel con los tres botones de acceso a los módulos
        JPanel panelBotones = new JPanel(new GridLayout(3, 1, 0, 16));
        panelBotones.setOpaque(false);

        btnCuentas   = crearBoton("📒  Gestión de Cuentas",   new Color(52, 152, 219));
        btnPagos     = crearBoton("💳  Gestión de Pagos",     new Color(46, 204, 113));
        btnServicios = crearBoton("⚙️  Gestión de Servicios", new Color(155, 89, 182));

        panelBotones.add(btnCuentas);
        panelBotones.add(btnPagos);
        panelBotones.add(btnServicios);

        JLabel lblPie = new JLabel("© 2025 — Sistema Financiero Personal", SwingConstants.CENTER);
        lblPie.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblPie.setForeground(new Color(150, 170, 220));

        panelPrincipal.add(panelTitulo,  BorderLayout.NORTH);
        panelPrincipal.add(panelBotones, BorderLayout.CENTER);
        panelPrincipal.add(lblPie,       BorderLayout.SOUTH);

        setContentPane(panelPrincipal);
    }

    /**
     * Crea un botón estilizado con el texto y color de fondo indicados.
     * Incluye efecto hover que oscurece el color al pasar el cursor.
     *
     * @param texto  etiqueta visible del botón
     * @param color  color de fondo base del botón
     * @return JButton configurado y listo para agregar al panel
     */
    private JButton crearBoton(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("SansSerif", Font.BOLD, 15));
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(0, 50));

        // El botón se oscurece al pasar el mouse y recupera su color al salir
        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                boton.setBackground(color.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                boton.setBackground(color);
            }
        });
        return boton;
    }

    /**
     * Asocia los eventos de clic de cada botón con la ventana correspondiente.
     */
    private void initEventos() {
        btnCuentas.addActionListener(e -> ventanaCuentas());
        btnPagos.addActionListener(e -> ventanaPagos());
        btnServicios.addActionListener(e -> ventanaServicios());
    }

    /**
     * Instancia y abre la ventana de gestión de cuentas.
     */
    public void ventanaCuentas() {
        new VentanaCuentas().setVisible(true);
    }

    /**
     * Instancia y abre la ventana de gestión de pagos.
     */
    public void ventanaPagos() {
        new VentanaPagos().setVisible(true);
    }

    /**
     * Instancia y abre la ventana de gestión de servicios (solo Admin).
     */
    public void ventanaServicios() {
        new VentanaServicios().setVisible(true);
    }

    /**
     * Punto de entrada principal de la aplicación.
     * Aplica el look and feel del sistema operativo antes de mostrar la ventana.
     *
     * @param args argumentos de línea de comandos (no se utilizan)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Si no se puede aplicar el look and feel del SO, se usa el predeterminado
                e.printStackTrace();
            }
            new MenuPrincipal().setVisible(true);
        });
    }
}
