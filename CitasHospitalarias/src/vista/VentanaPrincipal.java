package vista;

import modelo.Cita;
import modelo.Medico;
import modelo.Paciente;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class VentanaPrincipal extends JFrame {
    // ---------- Paleta ----------
    static final Color AZUL = new Color(0x1E2A78);
    static final Color AZUL_CLARO = new Color(0x2F6FDE);
    static final Color NARANJA = new Color(0xF28C28);
    static final Color VERDE = new Color(0x2E9E5B);
    static final Color ROJO = new Color(0xD64545);
    static final Color MORADO = new Color(0x6C4FD6);
    static final Color FONDO = new Color(0xEEF2FB);
    static final Color FILA_ALT = new Color(0xE6EDFF);
    static final Color GRIS = new Color(0xA7B1C6);
    static final Font FUENTE = new Font("SansSerif", Font.PLAIN, 14);
    static final Font FUENTE_NEGRITA = new Font("SansSerif", Font.BOLD, 14);
    static final Font FUENTE_ERROR = new Font("SansSerif", Font.BOLD, 12);

    static {
        UIManager.put("TabbedPane.selected", NARANJA);
        UIManager.put("TabbedPane.contentAreaColor", FONDO);
        UIManager.put("TabbedPane.selectHighlight", NARANJA);
        UIManager.put("TabbedPane.focus", AZUL);
    }

    // ---------- Pestanas ----------
    private final JTabbedPane tabs = new JTabbedPane();

    // ---------- Campos validados (uno por Campo) ----------
    private final Map<Campo, JTextField> campos = new EnumMap<>(Campo.class);
    private final Map<Campo, JLabel> errores = new EnumMap<>(Campo.class);
    private final JTextField txtSeguro = new JTextField(20);

    // ---------- Pacientes ----------
    private final JButton btnRegistrar = boton("Registrar paciente", VERDE);
    private final JButton btnLimpiar = boton("Limpiar", MORADO);
    private final JButton btnEliminar = boton("Eliminar paciente seleccionado", ROJO);
    private final JLabel avisoPacientes = new JLabel(" ");
    private final DefaultTableModel modeloPacientes = crearModelo("Nombre", "DNI", "Correo", "Celular", "Seguro", "Citas");
    private final JTable tablaPacientes = new JTable(modeloPacientes);

    // ---------- Citas ----------
    private final JComboBox<String> cmbPacientes = new JComboBox<>();
    private final JComboBox<String> cmbMedicos = new JComboBox<>();
    private final JButton btnAgendar = boton("Agendar cita", AZUL_CLARO);
    private final JButton btnConfirmar = boton("Confirmar cita", VERDE);
    private final JButton btnCancelar = boton("Cancelar cita", ROJO);
    private final JButton btnAsistio = boton("Marc\u00f3 asistencia", VERDE);
    private final JButton btnReprogramar = boton("Reprogramar", NARANJA);
    private final JLabel avisoCitas = new JLabel(" ");
    private final DefaultTableModel modeloCitas = crearModelo("N", "Paciente", "Medico", "Fecha", "Hora", "Estado");
    private final JTable tablaCitas = new JTable(modeloCitas);

    // ---------- Notificaciones (Observer) ----------
    private final JTextArea txtLog = new JTextArea(5, 40);

    public VentanaPrincipal() {
        super("Sistema Automatizado de Citas Medicas - Universidad Cesar Vallejo");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(FONDO);
        setLayout(new BorderLayout(0, 8));

        add(crearEncabezado(), BorderLayout.NORTH);

        tabs.setFont(new Font("SansSerif", Font.BOLD, 15));
        tabs.addTab("  Pacientes  ", crearPanelPacientes());
        tabs.addTab("  Citas  ", crearPanelCitas());
        tabs.setBackgroundAt(0, new Color(0xD6E0FF));
        tabs.setBackgroundAt(1, new Color(0xD6E0FF));
        tabs.setBorder(new EmptyBorder(0, 10, 0, 10));
        add(tabs, BorderLayout.CENTER);

        add(crearLog(), BorderLayout.SOUTH);

        setSize(1020, 860);
        setMinimumSize(new Dimension(900, 760));
        setLocationRelativeTo(null);
    }

    // =====================================================================
    //  Encabezado con logo
    // =====================================================================
    private JPanel crearEncabezado() {
        JPanel h = new JPanel(new BorderLayout(18, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, AZUL, getWidth(), 0, AZUL_CLARO));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(NARANJA);
                g2.fillRect(0, getHeight() - 5, getWidth(), 5);
                g2.dispose();
            }
        };
        h.setOpaque(false);
        h.setBorder(new EmptyBorder(12, 18, 17, 18));

        ImageIcon logo = cargarLogo();
        if (logo != null) {
            JPanel caja = new JPanel(new GridBagLayout());
            caja.setBackground(Color.WHITE);
            caja.setBorder(new EmptyBorder(6, 12, 6, 12));
            caja.add(new JLabel(logo));
            h.add(caja, BorderLayout.WEST);
        }

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        JLabel titulo = new JLabel("Sistema Automatizado de Citas M\u00e9dicas");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        titulo.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Universidad C\u00e9sar Vallejo  |  Programaci\u00f3n Orientada a Objetos");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 15));
        sub.setForeground(new Color(0xCFE0FF));
        textos.add(titulo);
        textos.add(sub);
        h.add(textos, BorderLayout.CENTER);
        return h;
    }

    /** Busca recursos/logo-ucv.png (tambien logo-ucv.png o dentro del classpath). Devuelve null si no existe. */
    private static ImageIcon cargarLogo() {
        ImageIcon icono = null;
        String[] rutas = {"recursos/logo-ucv.png", "logo-ucv.png", "src/recursos/logo-ucv.png"};
        for (String r : rutas) {
            File f = new File(r);
            if (f.exists()) {
                icono = new ImageIcon(f.getPath());
                break;
            }
        }
        if (icono == null) {
            URL url = VentanaPrincipal.class.getResource("/logo-ucv.png");
            if (url != null) icono = new ImageIcon(url);
        }
        if (icono == null || icono.getIconHeight() <= 0) {
            System.out.println("Aviso: no se encontro el logo. Colocalo en recursos/logo-ucv.png");
            return null;
        }
        int alto = 56;
        int ancho = Math.max(1, icono.getIconWidth() * alto / icono.getIconHeight());
        return new ImageIcon(icono.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH));
    }

    // =====================================================================
    //  Paneles
    // =====================================================================
    private JPanel crearPanelPacientes() {
        JPanel form = tarjeta("Registro de nuevo paciente", VERDE);
        form.setLayout(new GridBagLayout());
        agregarFila(form, 0, "Nombre completo", crearCelda(Campo.NOMBRE, 30, ""));
        agregarFila(form, 1, "DNI (8 d\u00edgitos)", crearCelda(Campo.DNI, 30, ""));
        agregarFila(form, 2, "Correo", crearCelda(Campo.CORREO, 30, ""));
        agregarFila(form, 3, "Celular (9 d\u00edgitos)", crearCelda(Campo.TELEFONO, 30, ""));
        txtSeguro.setFont(FUENTE);
        aplicarBorde(txtSeguro, GRIS);
        JPanel celdaSeguro = new JPanel(new BorderLayout());
        celdaSeguro.setOpaque(false);
        celdaSeguro.add(txtSeguro, BorderLayout.NORTH);
        agregarFila(form, 4, "Seguro (vac\u00edo = Ninguno)", celdaSeguro);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        botones.setOpaque(false);
        botones.add(btnRegistrar);
        botones.add(btnLimpiar);
        GridBagConstraints gb = new GridBagConstraints();
        gb.gridx = 1; gb.gridy = 5; gb.anchor = GridBagConstraints.WEST;
        form.add(botones, gb);
        GridBagConstraints ga = new GridBagConstraints();
        ga.gridx = 0; ga.gridy = 6; ga.gridwidth = 2; ga.fill = GridBagConstraints.HORIZONTAL; ga.weightx = 1;
        form.add(avisoPacientes, ga);
        estilizarAviso(avisoPacientes);

        estilizarTabla(tablaPacientes);
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        sur.setOpaque(false);
        sur.add(btnEliminar);

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(10, 6, 6, 6));
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaPacientes), BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelCitas() {
        JPanel form = tarjeta("Agendar nueva cita", AZUL_CLARO);
        form.setLayout(new GridBagLayout());
        cmbPacientes.setFont(FUENTE);
        cmbMedicos.setFont(FUENTE);
        JPanel c1 = envolver(cmbPacientes);
        JPanel c2 = envolver(cmbMedicos);
        JPanel cFecha = crearCelda(Campo.FECHA, 12, LocalDate.now().plusDays(1).toString());
        JPanel cHora = crearCelda(Campo.HORA, 8, "09:00");

        agregarFilaDoble(form, 0, "Paciente", c1, "M\u00e9dico", c2);
        agregarFilaDoble(form, 1, "Fecha (AAAA-MM-DD)", cFecha, "Hora (HH:mm)", cHora);

        GridBagConstraints gb = new GridBagConstraints();
        gb.gridx = 1; gb.gridy = 2; gb.anchor = GridBagConstraints.WEST; gb.insets = new Insets(4, 0, 4, 0);
        form.add(btnAgendar, gb);
        GridBagConstraints ga = new GridBagConstraints();
        ga.gridx = 0; ga.gridy = 3; ga.gridwidth = 4; ga.fill = GridBagConstraints.HORIZONTAL; ga.weightx = 1;
        form.add(avisoCitas, ga);
        estilizarAviso(avisoCitas);

        estilizarTabla(tablaCitas);
        tablaCitas.getColumnModel().getColumn(5).setCellRenderer(new RenderizadorEstado());
        tablaCitas.getColumnModel().getColumn(0).setMaxWidth(60);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        sur.setOpaque(false);
        sur.add(btnConfirmar);
        sur.add(btnCancelar);
        sur.add(btnAsistio);
        sur.add(btnReprogramar);

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(10, 6, 6, 6));
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaCitas), BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }

    private JScrollPane crearLog() {
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtLog.setBackground(new Color(0x101B45));
        txtLog.setForeground(new Color(0xA8F0C6));
        txtLog.setMargin(new Insets(6, 10, 6, 10));
        JScrollPane sp = new JScrollPane(txtLog);
        sp.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(0, 10, 10, 10),
                BorderFactory.createTitledBorder(new LineBorder(NARANJA, 2, true),
                        " Notificaciones del sistema (Observer) ", TitledBorder.LEFT, TitledBorder.TOP,
                        FUENTE_NEGRITA, NARANJA)));
        return sp;
    }

    // =====================================================================
    //  Ayudas de construccion
    // =====================================================================
    private static JButton boton(String texto, Color color) {
        JButton b = new JButton(texto);
        b.setFont(FUENTE_NEGRITA);
        b.setForeground(Color.WHITE);
        b.setBackground(color);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(9, 18, 9, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(color.darker()); }
            @Override public void mouseExited(MouseEvent e) { b.setBackground(color); }
        });
        return b;
    }

    private static DefaultTableModel crearModelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private static JPanel tarjeta(String titulo, Color color) {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(new LineBorder(color, 2, true), " " + titulo + " ",
                        TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 15), color),
                new EmptyBorder(6, 14, 10, 14)));
        return p;
    }

    private static JPanel envolver(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(c, BorderLayout.NORTH);
        return p;
    }

    private static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FUENTE_NEGRITA);
        l.setForeground(AZUL);
        return l;
    }

    private static void agregarFila(JPanel p, int fila, String texto, JComponent comp) {
        GridBagConstraints l = new GridBagConstraints();
        l.gridx = 0; l.gridy = fila; l.anchor = GridBagConstraints.NORTHWEST; l.insets = new Insets(8, 0, 0, 14);
        p.add(etiqueta(texto), l);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1; c.gridy = fila; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(2, 0, 0, 0);
        p.add(comp, c);
    }

    private static void agregarFilaDoble(JPanel p, int fila, String t1, JComponent c1, String t2, JComponent c2) {
        GridBagConstraints l1 = new GridBagConstraints();
        l1.gridx = 0; l1.gridy = fila; l1.anchor = GridBagConstraints.NORTHWEST; l1.insets = new Insets(8, 0, 0, 12);
        p.add(etiqueta(t1), l1);
        GridBagConstraints f1 = new GridBagConstraints();
        f1.gridx = 1; f1.gridy = fila; f1.weightx = 1; f1.fill = GridBagConstraints.HORIZONTAL; f1.insets = new Insets(2, 0, 0, 20);
        p.add(c1, f1);
        GridBagConstraints l2 = new GridBagConstraints();
        l2.gridx = 2; l2.gridy = fila; l2.anchor = GridBagConstraints.NORTHWEST; l2.insets = new Insets(8, 0, 0, 12);
        p.add(etiqueta(t2), l2);
        GridBagConstraints f2 = new GridBagConstraints();
        f2.gridx = 3; f2.gridy = fila; f2.weightx = 1; f2.fill = GridBagConstraints.HORIZONTAL; f2.insets = new Insets(2, 0, 0, 0);
        p.add(c2, f2);
    }

    /** Campo de texto + etiqueta de error justo debajo (cada campo tiene su propio mensaje). */
    private JPanel crearCelda(Campo campo, int columnas, String inicial) {
        JTextField tf = new JTextField(inicial, columnas);
        tf.setFont(FUENTE);
        aplicarBorde(tf, GRIS);
        JLabel err = new JLabel(" ");
        err.setFont(FUENTE_ERROR);
        campos.put(campo, tf);
        errores.put(campo, err);
        JPanel celda = new JPanel();
        celda.setLayout(new BoxLayout(celda, BoxLayout.Y_AXIS));
        celda.setOpaque(false);
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        err.setAlignmentX(Component.LEFT_ALIGNMENT);
        celda.add(tf);
        celda.add(err);
        return celda;
    }

    private static void aplicarBorde(JTextField tf, Color color) {
        tf.setBorder(BorderFactory.createCompoundBorder(new LineBorder(color, 2, true), new EmptyBorder(5, 8, 5, 8)));
    }

    private static void estilizarAviso(JLabel l) {
        l.setFont(FUENTE_NEGRITA);
        l.setBorder(new EmptyBorder(7, 12, 7, 12));
    }

    private void estilizarTabla(JTable t) {
        t.setRowHeight(30);
        t.setFont(FUENTE);
        t.setGridColor(new Color(0xD3DBF2));
        t.setShowVerticalLines(false);
        t.setSelectionBackground(new Color(0xFFD9A8));
        t.setSelectionForeground(Color.BLACK);
        JTableHeader h = t.getTableHeader();
        h.setBackground(AZUL);
        h.setForeground(Color.WHITE);
        h.setFont(FUENTE_NEGRITA);
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(100, 32));
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tb, v, sel, foc, row, col);
                if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : FILA_ALT);
                setForeground(new Color(0x1B2347));
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        });
    }

    /** Colorea la columna Estado: verde confirmada, naranja pendiente, rojo cancelada. */
    private static class RenderizadorEstado extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(tb, v, sel, foc, row, col);
            String estado = String.valueOf(v);
            setHorizontalAlignment(CENTER);
            setFont(FUENTE_NEGRITA);
            if ("CONFIRMADA".equals(estado)) {
                setBackground(new Color(0xCFF3DD)); setForeground(new Color(0x16703D));
            } else if ("CANCELADA".equals(estado)) {
                setBackground(new Color(0xFFD7D7)); setForeground(new Color(0xA12525));
            } else {
                setBackground(new Color(0xFFEBC2)); setForeground(new Color(0x8A5200));
            }
            return this;
        }
    }

    // =====================================================================
    //  Lo que el controlador le pide a la vista
    // =====================================================================
    public String getTexto(Campo c) { return campos.get(c).getText().trim(); }
    public String getSeguro() { return txtSeguro.getText().trim(); }
    public int getIndicePacienteCombo() { return cmbPacientes.getSelectedIndex(); }
    public int getIndiceMedicoCombo() { return cmbMedicos.getSelectedIndex(); }
    public int getFilaPacienteSeleccionada() { return tablaPacientes.getSelectedRow(); }
    public int getFilaCitaSeleccionada() { return tablaCitas.getSelectedRow(); }

    public void enfocar(Campo c) { campos.get(c).requestFocusInWindow(); }

    /** Avisa al controlador cada vez que el usuario escribe en un campo. */
    public void onTextoCambiado(Campo c, Consumer<String> accion) {
        campos.get(c).getDocument().addDocumentListener(new DocumentListener() {
            private void cambio() { accion.accept(campos.get(c).getText().trim()); }
            @Override public void insertUpdate(DocumentEvent e) { cambio(); }
            @Override public void removeUpdate(DocumentEvent e) { cambio(); }
            @Override public void changedUpdate(DocumentEvent e) { cambio(); }
        });
    }

    /** Estado de UN campo: rojo con su mensaje, verde si esta correcto, neutro si esta vacio. */
    public void mostrarEstado(Campo c, String error) {
        JTextField tf = campos.get(c);
        JLabel lbl = errores.get(c);
        if (error != null && !error.isEmpty()) {
            aplicarBorde(tf, ROJO);
            tf.setBackground(new Color(0xFFF1F1));
            lbl.setForeground(ROJO);
            lbl.setText(error);
        } else if (tf.getText().trim().isEmpty()) {
            aplicarBorde(tf, GRIS);
            tf.setBackground(Color.WHITE);
            lbl.setText(" ");
        } else {
            aplicarBorde(tf, VERDE);
            tf.setBackground(new Color(0xF0FFF5));
            lbl.setForeground(VERDE);
            lbl.setText("Correcto");
        }
    }

    public void limpiarFormulario() {
        for (Campo c : new Campo[]{Campo.NOMBRE, Campo.DNI, Campo.CORREO, Campo.TELEFONO}) {
            campos.get(c).setText("");
            mostrarEstado(c, null);
        }
        txtSeguro.setText("");
        campos.get(Campo.NOMBRE).requestFocusInWindow();
    }

    public void mostrarPacientes(List<Paciente> pacientes) {
        int seleccionado = cmbPacientes.getSelectedIndex();
        modeloPacientes.setRowCount(0);
        cmbPacientes.removeAllItems();
        for (Paciente p : pacientes) {
            modeloPacientes.addRow(new Object[]{p.getNombre(), p.getDni(), p.getCorreo(),
                    p.getTelefono(), p.getSeguroMedico(), p.getHistorialCitas().size()});
            cmbPacientes.addItem(p.getDni() + " - " + p.getNombre());
        }
        if (seleccionado >= 0 && seleccionado < cmbPacientes.getItemCount()) {
            cmbPacientes.setSelectedIndex(seleccionado);
        }
    }

    public void mostrarMedicos(List<Medico> medicos) {
        cmbMedicos.removeAllItems();
        for (Medico m : medicos) {
            cmbMedicos.addItem(m.getNombre() + " - " + m.getEspecialidad());
        }
    }

    public void mostrarCitas(List<Cita> citas) {
        int seleccionada = tablaCitas.getSelectedRow();
        modeloCitas.setRowCount(0);
        for (Cita c : citas) {
            modeloCitas.addRow(new Object[]{c.getIdCita(), c.getPaciente().getNombre(),
                    c.getMedico().getNombre(), c.getFecha(), c.getHora(), c.getEstado()});
        }
        if (seleccionada >= 0 && seleccionada < modeloCitas.getRowCount()) {
            tablaCitas.setRowSelectionInterval(seleccionada, seleccionada);
        }
    }

    public void agregarLog(String mensaje) {
        txtLog.append("> " + mensaje + "\n");
        txtLog.setCaretPosition(txtLog.getDocument().getLength());
    }

    /** Banner de color: verde si todo bien, rojo si hay un problema. */
    public void mostrarAvisoPacientes(String mensaje, boolean esError) { aviso(avisoPacientes, mensaje, esError); }

    public void mostrarAvisoCitas(String mensaje, boolean esError) { aviso(avisoCitas, mensaje, esError); }

    private static void aviso(JLabel l, String mensaje, boolean esError) {
        if (mensaje == null || mensaje.isEmpty()) {
            l.setText(" ");
            l.setOpaque(false);
        } else {
            l.setText(mensaje);
            l.setOpaque(true);
            l.setBackground(esError ? ROJO : VERDE);
            l.setForeground(Color.WHITE);
        }
        l.repaint();
    }

    public boolean confirmar(String mensaje) {
        return JOptionPane.showConfirmDialog(this, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Lleva al usuario a la pestana Citas con paciente y medico ya elegidos. */
    public void prepararReprogramacion(int indicePaciente, int indiceMedico) {
        tabs.setSelectedIndex(1);
        cmbPacientes.setSelectedIndex(indicePaciente);
        cmbMedicos.setSelectedIndex(indiceMedico);
        campos.get(Campo.FECHA).requestFocusInWindow();
        campos.get(Campo.FECHA).selectAll();
    }

    // ---------- Para que el controlador conecte los botones ----------
    public void onRegistrar(ActionListener l) { btnRegistrar.addActionListener(l); }
    public void onLimpiar(ActionListener l) { btnLimpiar.addActionListener(l); }
    public void onEliminar(ActionListener l) { btnEliminar.addActionListener(l); }
    public void onAgendar(ActionListener l) { btnAgendar.addActionListener(l); }
    public void onConfirmar(ActionListener l) { btnConfirmar.addActionListener(l); }
    public void onCancelar(ActionListener l) { btnCancelar.addActionListener(l); }
    public void onAsistio(ActionListener l) { btnAsistio.addActionListener(l); }
    public void onReprogramar(ActionListener l) { btnReprogramar.addActionListener(l); }
}