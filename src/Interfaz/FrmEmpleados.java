package Interfaz;

import Clases.Empleado;
import Clases.EmpleadoFactory;
import Clases.FiltroDocumento;
import Clases.RepositorioEmpleados;
import Clases.Validador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.File;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.text.AbstractDocument;

public class FrmEmpleados extends JFrame {

	private final RepositorioEmpleados repositorio = new RepositorioEmpleados();
	private String cedulaOriginalModificar = null;

	private JTextField txtCedula;
	private JTextField txtNombres;
	private JTextField txtApellidos;
	private JTextField txtCelular;
	private JTextField txtDireccion;
	private JTextField txtTelefono;
	private JTextField txtSalario;
	private JTextField txtFiltro;
	private JComboBox<String> cboDepartamento;
	private JComboBox<String> cboCedulasModificar;
	private JComboBox<String> cboTipoReporte;
	private JComboBox<String> cboDepartamentoFiltro; // para reporte por departamento
	private JTable tabla;
	private DefaultTableModel modelo;
	private JButton btnAgregar;
	private JButton btnModificar;

	// ── Paleta de colores ──────────────────────────────────────────────────────
	private static final Color ROSA_FUERTE = new Color(232, 62, 139);
	private static final Color ROSA_OSCURO = new Color(190, 24, 93);
	private static final Color ROSA_SUAVE = new Color(255, 235, 244);
	private static final Color ROSA_BTN_HOVER = new Color(255, 210, 232);
	private static final Color BORDE_ROSA = new Color(244, 167, 203);
	private static final Color TEAL = new Color(0, 150, 158);
	private static final Color TEAL_OSCURO = new Color(0, 117, 125);
	private static final Color TEAL_SUAVE = new Color(224, 248, 250);
	private static final Color BORDE_TEAL = new Color(161, 223, 227);
	private static final Color TEXTO = new Color(45, 55, 72);
	private static final Color FONDO = new Color(247, 250, 252);
	private static final Color BORDE_CLARO = new Color(226, 232, 240);
	private static final Color COLOR_ERROR = new Color(255, 200, 200);

	private static final int ICO_BTN = 24;
	private static final int ICO_TITULO = 28;

	// ── Constructor ────────────────────────────────────────────────────────────
	public FrmEmpleados() {
		setTitle("Evaluación Final POO - Empleados");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(1180, 720);
		setMinimumSize(new Dimension(1050, 660));
		setLocationRelativeTo(null);
		getContentPane().setBackground(FONDO);
		setLayout(new BorderLayout(12, 12));
		((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		configurarLookAndFeelBasico();
		construirFormulario();
		construirTablaYReportes();
		aplicarFiltrosDeCaptura();
		configurarValidacionEnTiempoReal();
	}

	// ── Look & Feel ────────────────────────────────────────────────────────────
	private void configurarLookAndFeelBasico() {
		Font base = new Font("Segoe UI", Font.PLAIN, 13);
		UIManager.put("Label.font", base);
		UIManager.put("Button.font", base.deriveFont(Font.BOLD));
		UIManager.put("ComboBox.font", base);
		UIManager.put("TextField.font", base);
		UIManager.put("Table.font", base);
		UIManager.put("TableHeader.font", base.deriveFont(Font.BOLD));
	}

	private ImageIcon cargarIcono(String nombreArchivo, int size) {
		try {
			File archivo = new File("src/Fondos_Imagenes/" + nombreArchivo);
			if (archivo.exists()) {
				Image img = new ImageIcon(archivo.getAbsolutePath()).getImage().getScaledInstance(size, size,
						Image.SCALE_SMOOTH);
				return new ImageIcon(img);
			}
		} catch (Exception e) {
			System.err.println("Error cargando imagen " + nombreArchivo + ": " + e.getMessage());
		}
		return null;
	}

	// ── Panel superior (formulario) ────────────────────────────────────────────
	private void construirFormulario() {
		ImageIcon icoGrupo = cargarIcono("grupo.png", ICO_TITULO);
		JPanel panel = crearPanelTarjeta(ROSA_FUERTE, icoGrupo, "Datos del empleado", ROSA_SUAVE, BORDE_ROSA);

		JPanel campos = new JPanel(new GridBagLayout());
		campos.setOpaque(false);
		campos.setBorder(BorderFactory.createEmptyBorder(4, 16, 8, 16));

		txtCedula = crearCampo("Ingrese la cédula (6-10 dígitos)");
		txtNombres = crearCampo("Nombres (ej: Ana María)");
		txtApellidos = crearCampo("Apellidos (ej: Pérez Gómez)");
		txtCelular = crearCampo("Celular (10 dígitos, inicia en 3)");
		txtDireccion = crearCampo("Dirección (ej: Calle 12 # 5-30)");
		txtTelefono = crearCampo("Teléfono fijo (opcional, 7-10 dígitos)");
		txtSalario = crearCampo("Salario base (ej: 2500000)");
		cboDepartamento = crearCombo(
				new String[] { "Seleccione un departamento", "Gerencia", "Administrativo", "Planta" });

		// Tooltips descriptivos
		txtCedula.setToolTipText("Cédula colombiana: entre 6 y 10 dígitos, no puede empezar por 0");
		txtNombres.setToolTipText("Solo letras y espacios. Mínimo 2 caracteres. Ej: Ana María");
		txtApellidos.setToolTipText("Solo letras y espacios. Mínimo 2 caracteres. Ej: Pérez Gómez");
		txtCelular.setToolTipText("Exactamente 10 dígitos, debe empezar por 3. Ej: 3001234567");
		txtDireccion.setToolTipText("Dirección real. Ej: Calle 12 # 5-30. Mínimo 5 caracteres");
		txtTelefono.setToolTipText("Campo opcional. Si ingresa, debe tener entre 7 y 10 dígitos");
		txtSalario.setToolTipText("Solo números. Gerencia ≥ 15M | Administrativo 2.1M-15M | Planta = 2M");
		cboDepartamento.setToolTipText("Seleccione el departamento al que pertenece el empleado");

		agregarCampo(campos, 0, 0, "Cédula", "💌​", txtCedula);
		agregarCampo(campos, 1, 0, "Nombres", "💖​", txtNombres);
		agregarCampo(campos, 2, 0, "Apellidos", "💗​", txtApellidos);
		agregarCampo(campos, 0, 1, "Celular", "💓", txtCelular);
		agregarCampo(campos, 1, 1, "Dirección", "💞​", txtDireccion);
		agregarCampo(campos, 2, 1, "Teléfono fijo", "💝​", txtTelefono);
		agregarCampo(campos, 0, 2, "Salario base", "💋", txtSalario);
		agregarCampo(campos, 1, 2, "Departamento", "🌸​", cboDepartamento);

		// Barra de botones
		JPanel botones = new JPanel(new GridBagLayout());
		botones.setOpaque(false);
		botones.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDE_ROSA),
				BorderFactory.createEmptyBorder(12, 16, 12, 16)));

		btnAgregar = crearBotonImagen(cargarIcono("agregar-usuario.png", ICO_BTN), " Agregar");
		btnModificar = crearBotonImagen(cargarIcono("escribir.png", ICO_BTN), " Modificar");
		JButton btnEliminar = crearBotonImagen(cargarIcono("eliminar-usuario.png", ICO_BTN), " Eliminar");
		JButton btnLimpiar = crearBotonImagen(cargarIcono("limpiar.png", ICO_BTN), " Limpiar");

		// Modificar deshabilitado hasta seleccionar cédula
		btnModificar.setEnabled(false);
		btnModificar.setToolTipText("Seleccione una cédula en el combo para habilitar esta opción");

		cboCedulasModificar = crearCombo(new String[] { "Seleccione cédula para modificar" });
		cboCedulasModificar.setPreferredSize(new Dimension(285, 34));

		GridBagConstraints b = new GridBagConstraints();
		b.insets = new Insets(0, 6, 0, 6);
		b.gridy = 0;
		b.gridx = 0;
		botones.add(btnAgregar, b);
		b.gridx = 1;
		botones.add(btnModificar, b);
		b.gridx = 2;
		botones.add(btnEliminar, b);
		b.gridx = 3;
		botones.add(btnLimpiar, b);
		b.gridx = 4;
		b.weightx = 1.0;
		b.fill = GridBagConstraints.HORIZONTAL;
		botones.add(new SeparadorVertical(), b);
		b.weightx = 0;
		b.fill = GridBagConstraints.NONE;
		b.gridx = 5;
		botones.add(etiqueta("Modificar por cédula:", Font.BOLD, TEXTO), b);
		b.gridx = 6;
		botones.add(cboCedulasModificar, b);

		btnAgregar.addActionListener((ActionEvent e) -> agregarEmpleado());
		btnModificar.addActionListener((ActionEvent e) -> modificarEmpleado());
		btnEliminar.addActionListener((ActionEvent e) -> eliminarEmpleadoSeleccionado());
		btnLimpiar.addActionListener((ActionEvent e) -> confirmarLimpiar());
		cboCedulasModificar.addActionListener((ActionEvent e) -> cargarEmpleadoSeleccionado());

		// Cuando cambia el departamento, revalidar salario si hay valor
		cboDepartamento.addActionListener((ActionEvent e) -> revalidarSalarioEnCambio());

		panel.add(campos, BorderLayout.CENTER);
		panel.add(botones, BorderLayout.SOUTH);
		add(panel, BorderLayout.NORTH);
	}

	/** Revalida el salario en tiempo real al cambiar el departamento. */
	private void revalidarSalarioEnCambio() {
		String salTxt = txtSalario.getText().trim();
		if (salTxt.isEmpty())
			return;
		String dep = cboDepartamento.getSelectedItem().toString();
		if (dep.equals("Seleccione un departamento"))
			return;
		double sal = Validador.convertirSalario(salTxt);
		if (sal > 0 && !Validador.validarReglasSalarioDepartamento(sal, dep)) {
			marcarCampoError(txtSalario);
		} else {
			limpiarCampoError(txtSalario);
		}
	}

	// ── Panel central (tabla + reportes) ──────────────────────────────────────
	private void construirTablaYReportes() {
		ImageIcon icoReporte = cargarIcono("grupo.png", ICO_TITULO);
		JPanel panelCentral = crearPanelTarjeta(TEAL, icoReporte, "Reportes", TEAL_SUAVE, BORDE_TEAL);

		JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 8));
		filtros.setOpaque(false);
		filtros.setBorder(BorderFactory.createEmptyBorder(0, 16, 2, 16));

		cboTipoReporte = crearCombo(new String[] { "Todos", "Por cédula", "Por nombres o apellidos", "Por departamento",
				"Con subsidio de transporte" });
		cboTipoReporte.setPreferredSize(new Dimension(255, 34));

		txtFiltro = crearCampo("Ingrese texto para filtrar");
		txtFiltro.setPreferredSize(new Dimension(220, 34));

		// Combo especial para filtro de departamento
		cboDepartamentoFiltro = crearCombo(new String[] { "Gerencia", "Administrativo", "Planta" });
		cboDepartamentoFiltro.setPreferredSize(new Dimension(180, 34));
		cboDepartamentoFiltro.setVisible(false);

		JButton btnBuscar = crearBotonImagen(cargarIcono("buscar.png", ICO_BTN), " Listar reporte");

		filtros.add(etiqueta("Reporte:", Font.BOLD, TEXTO));
		filtros.add(cboTipoReporte);
		filtros.add(etiqueta("Filtro:", Font.BOLD, TEXTO));
		filtros.add(txtFiltro);
		filtros.add(cboDepartamentoFiltro);
		filtros.add(btnBuscar);

		// Al cambiar tipo de reporte, mostrar/ocultar campos de filtro
		cboTipoReporte.addActionListener((ActionEvent e) -> ajustarFiltroReporte());

		btnBuscar.addActionListener((ActionEvent e) -> listarReporte());

		modelo = new DefaultTableModel(new String[] { "Cédula", "Nombres", "Apellidos", "Celular", "Dirección",
				"Teléfono", "Salario", "Departamento", "Subsidio" }, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tabla = new JTable(modelo);
		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		configurarTabla();

		// Clic en fila de tabla → cargar en formulario
		tabla.getSelectionModel().addListSelectionListener(ev -> {
			if (!ev.getValueIsAdjusting())
				cargarDesdeTabla();
		});

		JScrollPane scroll = new JScrollPane(tabla);
		scroll.setBorder(new RoundedBorder(BORDE_ROSA, 12));
		scroll.getViewport().setBackground(Color.WHITE);
		scroll.setOpaque(false);

		panelCentral.add(filtros, BorderLayout.NORTH);
		panelCentral.add(scroll, BorderLayout.CENTER);
		add(panelCentral, BorderLayout.CENTER);
	}

	/** Muestra el campo correcto según el tipo de reporte seleccionado. */
	private void ajustarFiltroReporte() {
		String tipo = cboTipoReporte.getSelectedItem().toString();
		boolean esDept = tipo.equals("Por departamento");
		boolean esTodos = tipo.equals("Todos") || tipo.equals("Con subsidio de transporte");
		txtFiltro.setVisible(!esDept && !esTodos);
		cboDepartamentoFiltro.setVisible(esDept);
	}

	// ── Validación en tiempo real ─────────────────────────────────────────────
	private void configurarValidacionEnTiempoReal() {
		// Nombres: convertir a título mientras escribe
		txtNombres.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			public void insertUpdate(javax.swing.event.DocumentEvent e) {
				formatearNombreRT(txtNombres);
			}

			public void removeUpdate(javax.swing.event.DocumentEvent e) {
				limpiarCampoError(txtNombres);
			}

			public void changedUpdate(javax.swing.event.DocumentEvent e) {
			}
		});
		// Apellidos
		txtApellidos.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			public void insertUpdate(javax.swing.event.DocumentEvent e) {
				formatearNombreRT(txtApellidos);
			}

			public void removeUpdate(javax.swing.event.DocumentEvent e) {
				limpiarCampoError(txtApellidos);
			}

			public void changedUpdate(javax.swing.event.DocumentEvent e) {
			}
		});
		// Salario: formatear con puntos al perder el foco
		txtSalario.addFocusListener(new FocusAdapter() {
			@Override
			public void focusLost(FocusEvent e) {
				String txt = txtSalario.getText().trim();
				if (!txt.isEmpty() && txt.matches("[0-9]+")) {
					double val = Double.parseDouble(txt);
					// Mostrar formateado como referencia pero guardar sin puntos
					// Solo mostramos el tooltip con el valor formateado
					txtSalario.setToolTipText("Valor: $" + Validador.formatearSalario(val)
							+ " | Gerencia ≥ 15M | Administrativo 2.1M-15M | Planta = 2M");
				}
			}
		});
		// Cédula: limpiar error al escribir
		txtCedula.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			public void insertUpdate(javax.swing.event.DocumentEvent e) {
				limpiarCampoError(txtCedula);
			}

			public void removeUpdate(javax.swing.event.DocumentEvent e) {
				limpiarCampoError(txtCedula);
			}

			public void changedUpdate(javax.swing.event.DocumentEvent e) {
			}
		});
	}

	/** Capitaliza la primera letra de cada palabra mientras el usuario escribe. */
	private void formatearNombreRT(JTextField campo) {
		// Solo ajustar si el texto no está ya en proceso de edición (evitar bucle)
		String actual = campo.getText();
		if (actual.isEmpty())
			return;
		// Capitalizar último carácter si fue una letra después de espacio o inicio
		// (Hacemos capitalización completa al perder foco para no interferir)
		limpiarCampoError(campo);
	}

	// ── Helpers de UI ─────────────────────────────────────────────────────────

	private void marcarCampoError(JTextField campo) {
		campo.setBackground(COLOR_ERROR);
	}

	private void limpiarCampoError(JTextField campo) {
		campo.setBackground(Color.WHITE);
	}

	private JPanel crearPanelTarjeta(Color colorTitulo, ImageIcon icono, String titulo, Color fondoCabecera,
			Color borde) {
		JPanel tarjeta = new JPanel(new BorderLayout(0, 8));
		tarjeta.setBackground(Color.WHITE);
		tarjeta.setBorder(BorderFactory.createCompoundBorder(new ShadowBorder(new Color(210, 210, 210), borde, 12),
				BorderFactory.createEmptyBorder(0, 0, 8, 0)));

		JPanel cabecera = new JPanel(new BorderLayout());
		cabecera.setOpaque(false);
		cabecera.setBorder(BorderFactory.createCompoundBorder(new RoundedHeaderBorder(fondoCabecera, borde, 12),
				BorderFactory.createEmptyBorder(10, 26, 10, 26)));

		JPanel centroPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
		centroPanel.setOpaque(false);
		if (icono != null)
			centroPanel.add(new JLabel(icono));
		JLabel tituloLabel = etiqueta(titulo, Font.BOLD, colorTitulo);
		tituloLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
		centroPanel.add(tituloLabel);
		cabecera.add(centroPanel, BorderLayout.CENTER);
		tarjeta.add(cabecera, BorderLayout.NORTH);
		return tarjeta;
	}

	private JTextField crearCampo(String placeholder) {
		PromptTextField campo = new PromptTextField(placeholder);
		campo.setPreferredSize(new Dimension(285, 34));
		campo.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(BORDE_ROSA, 8),
				BorderFactory.createEmptyBorder(5, 12, 5, 12)));
		campo.setForeground(TEXTO);
		campo.setSelectionColor(ROSA_SUAVE);
		campo.setBackground(Color.WHITE);
		campo.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				campo.repaint();
			}

			@Override
			public void focusLost(FocusEvent e) {
				campo.repaint();
			}
		});
		return campo;
	}

	private JComboBox<String> crearCombo(String[] opciones) {
		JComboBox<String> combo = new JComboBox<>(opciones);
		combo.setPreferredSize(new Dimension(285, 34));
		combo.setBackground(Color.WHITE);
		combo.setForeground(TEXTO);
		combo.setBorder(new RoundedBorder(BORDE_ROSA, 8));
		combo.setFocusable(false);
		combo.setUI(new BasicComboBoxUI() {
			@Override
			protected JButton createArrowButton() {
				JButton btn = new JButton("⌄");
				btn.setBorder(BorderFactory.createEmptyBorder());
				btn.setContentAreaFilled(false);
				btn.setForeground(ROSA_FUERTE);
				btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
				return btn;
			}
		});
		return combo;
	}

	private JButton crearBotonImagen(ImageIcon icono, String texto) {
		JButton boton = new JButton(texto, icono) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				Color fondo;
				if (!isEnabled())
					fondo = new Color(230, 230, 230);
				else if (getModel().isPressed())
					fondo = BORDE_ROSA;
				else if (getModel().isRollover())
					fondo = ROSA_BTN_HOVER;
				else
					fondo = ROSA_SUAVE;
				g2.setColor(fondo);
				g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
				g2.setColor(isEnabled() ? BORDE_ROSA : new Color(200, 200, 200));
				g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
				g2.dispose();
				super.paintComponent(g);
			}
		};
		boton.setOpaque(false);
		boton.setContentAreaFilled(false);
		boton.setBorderPainted(false);
		boton.setFocusPainted(false);
		boton.setForeground(ROSA_OSCURO);
		boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
		boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
		boton.setPreferredSize(new Dimension(160, 40));
		boton.setHorizontalTextPosition(SwingConstants.RIGHT);
		boton.setVerticalTextPosition(SwingConstants.CENTER);
		boton.setIconTextGap(6);
		return boton;
	}

	private void agregarCampo(JPanel panel, int columna, int fila, String texto, String icono, JComponent componente) {
		JPanel contenedor = new JPanel(new BorderLayout(0, 5));
		contenedor.setOpaque(false);
		contenedor.add(etiqueta(texto, Font.BOLD, TEXTO), BorderLayout.NORTH);

		JPanel conIcono = new JPanel(new BorderLayout(8, 0));
		conIcono.setOpaque(false);
		JLabel lblIcono = new JLabel(icono, SwingConstants.CENTER);
		lblIcono.setForeground(ROSA_FUERTE);
		lblIcono.setFont(new Font("Segoe UI Symbol", Font.BOLD, 18));
		lblIcono.setPreferredSize(new Dimension(24, 34));
		conIcono.add(lblIcono, BorderLayout.WEST);
		conIcono.add(componente, BorderLayout.CENTER);
		contenedor.add(conIcono, BorderLayout.CENTER);

		GridBagConstraints c = new GridBagConstraints();
		c.gridx = columna;
		c.gridy = fila;
		c.weightx = 1.0;
		c.fill = GridBagConstraints.HORIZONTAL;
		c.insets = new Insets(7, 12, 7, 12);
		panel.add(contenedor, c);
	}

	private JLabel etiqueta(String texto, int estilo, Color color) {
		JLabel label = new JLabel(texto);
		label.setForeground(color);
		label.setFont(new Font("Segoe UI", estilo, 13));
		return label;
	}

	private void configurarTabla() {
		tabla.setRowHeight(34);
		tabla.setShowGrid(true);
		tabla.setGridColor(BORDE_CLARO);
		tabla.setSelectionBackground(ROSA_SUAVE);
		tabla.setSelectionForeground(TEXTO);
		tabla.setForeground(TEXTO);
		tabla.setFillsViewportHeight(true);
		tabla.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

		JTableHeader header = tabla.getTableHeader();
		header.setPreferredSize(new Dimension(header.getWidth(), 36));
		header.setBackground(ROSA_SUAVE);
		header.setForeground(ROSA_OSCURO);
		header.setFont(new Font("Segoe UI", Font.BOLD, 13));
		header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE_ROSA));

		NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("es", "CO"));
		fmt.setMaximumFractionDigits(0);

		DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				// Formatear salario (col 6) y subsidio (col 8) como moneda
				if ((column == 6 || column == 8) && value instanceof Number) {
					double v = ((Number) value).doubleValue();
					value = "$ " + fmt.format(v);
				}
				Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				if (!isSelected) {
					c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(255, 245, 250));
					c.setForeground(TEXTO);
				}
				setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
				setHorizontalAlignment(column == 6 || column == 8 ? SwingConstants.RIGHT : SwingConstants.LEFT);
				return c;
			}
		};
		for (int i = 0; i < tabla.getColumnCount(); i++) {
			tabla.getColumnModel().getColumn(i).setCellRenderer(renderer);
		}
	}

	private void aplicarFiltrosDeCaptura() {
		((AbstractDocument) txtCedula.getDocument())
				.setDocumentFilter(new FiltroDocumento(FiltroDocumento.Tipo.NUMERICO, 10));
		((AbstractDocument) txtNombres.getDocument())
				.setDocumentFilter(new FiltroDocumento(FiltroDocumento.Tipo.ALFABETICO, 40));
		((AbstractDocument) txtApellidos.getDocument())
				.setDocumentFilter(new FiltroDocumento(FiltroDocumento.Tipo.ALFABETICO, 40));
		((AbstractDocument) txtCelular.getDocument())
				.setDocumentFilter(new FiltroDocumento(FiltroDocumento.Tipo.NUMERICO, 10));
		((AbstractDocument) txtDireccion.getDocument())
				.setDocumentFilter(new FiltroDocumento(FiltroDocumento.Tipo.ALFANUMERICO_DIRECCION, 60));
		((AbstractDocument) txtTelefono.getDocument())
				.setDocumentFilter(new FiltroDocumento(FiltroDocumento.Tipo.NUMERICO, 10));
		((AbstractDocument) txtSalario.getDocument())
				.setDocumentFilter(new FiltroDocumento(FiltroDocumento.Tipo.NUMERICO, 12));
	}

	// ── Lógica de la interfaz ─────────────────────────────────────────────────

	private void agregarEmpleado() {
		// Validar formulario completo y mostrar TODOS los errores juntos
		if (!validarFormularioCompleto(null))
			return;

		Empleado nuevo = construirEmpleadoDesdeFormulario();
		if (nuevo == null)
			return;

		// PRIMERO: Validar cédula duplicada (validación más importante)
		if (repositorio.existeCedula(nuevo.getCedula())) {
			JOptionPane.showMessageDialog(this, "La cédula " + nuevo.getCedula() + " ya está registrada.",
					"Cédula duplicada", JOptionPane.ERROR_MESSAGE);
			marcarCampoError(txtCedula);
			txtCedula.requestFocus();
			return;
		}

		// SEGUNDO: Validar celular duplicado
		Empleado dupCelular = repositorio.buscarPorCelular(nuevo.getCelular(), "");
		if (dupCelular != null) {
			JOptionPane.showMessageDialog(this, "El celular " + nuevo.getCelular() + " ya está registrado",
					"Celular duplicado", JOptionPane.ERROR_MESSAGE);
			marcarCampoError(txtCelular);
			txtCelular.requestFocus();
			return;
		}

		// TERCERO: Validar teléfono fijo duplicado (solo si no está vacío)
		if (!nuevo.getTelefonoFijo().trim().isEmpty()) {
			Empleado dupTel = repositorio.buscarPorTelefonoFijo(nuevo.getTelefonoFijo(), "");
			if (dupTel != null) {
				JOptionPane.showMessageDialog(this,
						"El teléfono fijo " + nuevo.getTelefonoFijo() + " ya está registrado", "Teléfono duplicado",
						JOptionPane.ERROR_MESSAGE);
				marcarCampoError(txtTelefono);
				txtTelefono.requestFocus();
				return;
			}
		}

		// CUARTO: Advertencia por nombre+apellido duplicado (solo advertencia, no
		// bloquea)
		List<Empleado> mismoNombre = repositorio.buscarPorNombreCompleto(nuevo.getNombres(), nuevo.getApellidos(), "");
		if (!mismoNombre.isEmpty()) {
			int resp = JOptionPane.showConfirmDialog(this,
					"Ya existe un empleado con el nombre " + nuevo.getNombres() + " " + nuevo.getApellidos()
							+ ".\n¿Desea continuar agregando de todas formas?",
					"Nombre duplicado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
			if (resp != JOptionPane.YES_OPTION)
				return;
		}

		// QUINTO: Confirmación antes de agregar (solo si pasó todas las validaciones)
		int conf = JOptionPane
				.showConfirmDialog(this,
						"¿Confirma que desea agregar a " + nuevo.getNombres() + " " + nuevo.getApellidos()
								+ " con cédula " + nuevo.getCedula() + "?",
						"Confirmar agregar", JOptionPane.YES_NO_OPTION);
		if (conf != JOptionPane.YES_OPTION)
			return;

		// Finalmente agregar
		repositorio.agregar(nuevo);
		JOptionPane.showMessageDialog(this, "✔ Empleado agregado correctamente.", "Éxito",
				JOptionPane.INFORMATION_MESSAGE);
		actualizarComboCedulas();
		limpiarCamposSilencioso();
		listarTodos();
	}

	private void modificarEmpleado() {
		if (cedulaOriginalModificar == null) {
			JOptionPane.showMessageDialog(this, "Seleccione una cédula en el combo para modificar.", "Sin selección",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		if (!validarFormularioCompleto(cedulaOriginalModificar))
			return;

		Empleado nuevo = construirEmpleadoDesdeFormulario();
		if (nuevo == null)
			return;

		// Verificar que haya cambios reales
		Empleado original = repositorio.buscarPorCedula(cedulaOriginalModificar);
		if (original != null && sonIguales(original, nuevo)) {
			JOptionPane.showMessageDialog(this, "No se detectaron cambios en los datos del empleado.", "Sin cambios",
					JOptionPane.INFORMATION_MESSAGE);
			return;
		}

		// PRIMERO: Validar que la nueva cédula no esté repetida (si cambió)
		if (!cedulaOriginalModificar.equals(nuevo.getCedula())) {
			if (repositorio.existeCedula(nuevo.getCedula())) {
				JOptionPane
						.showMessageDialog(this,
								"La cédula " + nuevo.getCedula() + " ya está registrada por otro empleado.\n"
										+ "No se puede cambiar a esta cédula.",
								"Cédula duplicada", JOptionPane.ERROR_MESSAGE);
				marcarCampoError(txtCedula);
				txtCedula.requestFocus();
				return;
			}

			// Advertencia si cambia la cédula
			int resp = JOptionPane.showConfirmDialog(this,
					"Está cambiando la cédula de " + cedulaOriginalModificar + " a " + nuevo.getCedula()
							+ ".\n¿Desea continuar?",
					"Cambio de cédula", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
			if (resp != JOptionPane.YES_OPTION)
				return;
		}

		// SEGUNDO: Validar celular duplicado (excluyendo el propio)
		Empleado dupCelular = repositorio.buscarPorCelular(nuevo.getCelular(), cedulaOriginalModificar);
		if (dupCelular != null) {
			JOptionPane.showMessageDialog(this,
					"El celular " + nuevo.getCelular() + " ya está registrado por:\n" + "Nombre: "
							+ dupCelular.getNombres() + " " + dupCelular.getApellidos() + "\n" + "Cédula: "
							+ dupCelular.getCedula(),
					"Celular duplicado", JOptionPane.ERROR_MESSAGE);
			marcarCampoError(txtCelular);
			txtCelular.requestFocus();
			return;
		}

		// TERCERO: Validar teléfono fijo duplicado (excluyendo el propio)
		if (!nuevo.getTelefonoFijo().trim().isEmpty()) {
			Empleado dupTel = repositorio.buscarPorTelefonoFijo(nuevo.getTelefonoFijo(), cedulaOriginalModificar);
			if (dupTel != null) {
				JOptionPane.showMessageDialog(this,
						"El teléfono fijo " + nuevo.getTelefonoFijo() + " ya está registrado por:\n" + "Nombre: "
								+ dupTel.getNombres() + " " + dupTel.getApellidos() + "\n" + "Cédula: "
								+ dupTel.getCedula(),
						"Teléfono duplicado", JOptionPane.ERROR_MESSAGE);
				marcarCampoError(txtTelefono);
				txtTelefono.requestFocus();
				return;
			}
		}

		// CUARTO: Confirmación antes de modificar
		int conf = JOptionPane
				.showConfirmDialog(this,
						"¿Confirma la modificación del empleado " + nuevo.getNombres() + " " + nuevo.getApellidos()
								+ " (cédula: " + nuevo.getCedula() + ")?",
						"Confirmar modificar", JOptionPane.YES_NO_OPTION);
		if (conf != JOptionPane.YES_OPTION)
			return;

		// Finalmente modificar
		if (!repositorio.modificar(cedulaOriginalModificar, nuevo)) {
			JOptionPane.showMessageDialog(this, "No fue posible modificar. Error interno.", "Error",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		JOptionPane.showMessageDialog(this, "✔ Empleado modificado correctamente.", "Éxito",
				JOptionPane.INFORMATION_MESSAGE);
		cedulaOriginalModificar = null;
		btnModificar.setEnabled(false);
		actualizarComboCedulas();
		limpiarCamposSilencioso();
		listarTodos();
	}

	private void eliminarEmpleadoSeleccionado() {
		int fila = tabla.getSelectedRow();
		if (fila < 0) {
			JOptionPane.showMessageDialog(this, "Seleccione una fila en la tabla para eliminar el empleado.",
					"Sin selección", JOptionPane.WARNING_MESSAGE);
			return;
		}
		String cedula = modelo.getValueAt(fila, 0).toString();
		Empleado emp = repositorio.buscarPorCedula(cedula);
		if (emp == null)
			return;

		int confirmar = JOptionPane.showConfirmDialog(this,
				"¿Eliminar a " + emp.getNombres() + " " + emp.getApellidos() + " (cédula: " + cedula + ")?",
				"Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (confirmar != JOptionPane.YES_OPTION)
			return;

		repositorio.eliminar(cedula);
		JOptionPane.showMessageDialog(this, "✔ Empleado eliminado correctamente.", "Éxito",
				JOptionPane.INFORMATION_MESSAGE);
		actualizarComboCedulas();
		limpiarCamposSilencioso();
		listarTodos();
	}

	/** Verifica si dos empleados tienen exactamente los mismos datos. */
	private boolean sonIguales(Empleado a, Empleado b) {
		return a.getCedula().equals(b.getCedula()) && a.getNombres().equals(b.getNombres())
				&& a.getApellidos().equals(b.getApellidos()) && a.getCelular().equals(b.getCelular())
				&& a.getDireccion().equals(b.getDireccion()) && a.getTelefonoFijo().equals(b.getTelefonoFijo())
				&& a.getSalarioBase() == b.getSalarioBase() && a.getDepartamento().equals(b.getDepartamento());
	}

	/**
	 * Valida el formulario completo y muestra TODOS los errores juntos.
	 * 
	 * @param cedulaExcluir cédula a excluir al revisar duplicados (para modificar),
	 *                      null para agregar.
	 */
	private boolean validarFormularioCompleto(String cedulaExcluir) {
		// Limpiar errores previos
		limpiarCampoError(txtCedula);
		limpiarCampoError(txtNombres);
		limpiarCampoError(txtApellidos);
		limpiarCampoError(txtCelular);
		limpiarCampoError(txtDireccion);
		limpiarCampoError(txtTelefono);
		limpiarCampoError(txtSalario);

		String cedula = txtCedula.getText().trim();
		String nombres = txtNombres.getText().trim();
		String apellidos = txtApellidos.getText().trim();
		String celular = txtCelular.getText().trim();
		String direccion = txtDireccion.getText().trim();
		String telefono = txtTelefono.getText().trim();
		String salTxt = txtSalario.getText().trim();
		String depto = cboDepartamento.getSelectedItem() != null ? cboDepartamento.getSelectedItem().toString() : "";

		List<String> errores = Validador.validarFormularioCompleto(cedula, nombres, apellidos, celular, direccion,
				telefono, salTxt, depto);

		// Marcar campos con error
		if (Validador.validarCedula(cedula) != null)
			marcarCampoError(txtCedula);
		if (Validador.validarNombres(nombres) != null)
			marcarCampoError(txtNombres);
		if (Validador.validarApellidos(apellidos) != null)
			marcarCampoError(txtApellidos);
		if (Validador.validarCelular(celular) != null)
			marcarCampoError(txtCelular);
		if (Validador.validarDireccion(direccion) != null)
			marcarCampoError(txtDireccion);
		if (Validador.validarTelefonoFijo(telefono) != null)
			marcarCampoError(txtTelefono);

		// Validar salario por departamento si pasó las validaciones básicas
		if (errores.isEmpty() || errores.stream().noneMatch(s -> s.contains("Salario"))) {
			double sal = Validador.convertirSalario(salTxt);
			if (sal > 0 && !depto.equals("Seleccione un departamento")) {
				if (!Validador.validarReglasSalarioDepartamento(sal, depto)) {
					marcarCampoError(txtSalario);
					return false;
				}
			}
		}

		if (!errores.isEmpty()) {
			StringBuilder sb = new StringBuilder("Por favor corrija los siguientes errores:\n\n");
			for (String err : errores)
				sb.append(err).append("\n");
			JOptionPane.showMessageDialog(this, sb.toString(), "Errores en el formulario", JOptionPane.ERROR_MESSAGE);
			// Foco al primer campo con error
			if (Validador.validarCedula(cedula) != null)
				txtCedula.requestFocus();
			else if (Validador.validarNombres(nombres) != null)
				txtNombres.requestFocus();
			else if (Validador.validarApellidos(apellidos) != null)
				txtApellidos.requestFocus();
			else if (Validador.validarCelular(celular) != null)
				txtCelular.requestFocus();
			else if (Validador.validarDireccion(direccion) != null)
				txtDireccion.requestFocus();
			else if (Validador.validarTelefonoFijo(telefono) != null)
				txtTelefono.requestFocus();
			else
				txtSalario.requestFocus();
			return false;
		}
		return true;
	}

	private Empleado construirEmpleadoDesdeFormulario() {
		String departamento = cboDepartamento.getSelectedItem().toString();
		// Normalizar nombres y apellidos
		String nombres = Validador.formatearNombreApellido(txtNombres.getText().trim());
		String apellidos = Validador.formatearNombreApellido(txtApellidos.getText().trim());
		double salario = Validador.convertirSalario(txtSalario.getText().trim());
		return EmpleadoFactory.crear(departamento, txtCedula.getText().trim(), nombres, apellidos,
				txtCelular.getText().trim(), txtDireccion.getText().trim().replaceAll(" {2,}", " "),
				txtTelefono.getText().trim(), salario);
	}

	/** Carga el empleado de la fila seleccionada en la tabla al formulario. */
	private void cargarDesdeTabla() {
		int fila = tabla.getSelectedRow();
		if (fila < 0)
			return;
		String cedula = modelo.getValueAt(fila, 0).toString();
		Empleado e = repositorio.buscarPorCedula(cedula);
		if (e == null)
			return;

		// Si ya hay datos en el formulario, pedir confirmación
		if (hayDatosEnFormulario()) {
			int resp = JOptionPane.showConfirmDialog(this,
					"¿Desea cargar los datos de " + e.getNombres() + " " + e.getApellidos()
							+ " en el formulario?\nSe perderán los datos actuales no guardados.",
					"Cargar desde tabla", JOptionPane.YES_NO_OPTION);
			if (resp != JOptionPane.YES_OPTION)
				return;
		}
		cargarEmpleadoEnFormulario(e);
	}

	private void cargarEmpleadoSeleccionado() {
		if (cboCedulasModificar.getSelectedIndex() <= 0) {
			btnModificar.setEnabled(false);
			cedulaOriginalModificar = null;
			return;
		}
		String cedula = cboCedulasModificar.getSelectedItem().toString();
		Empleado e = repositorio.buscarPorCedula(cedula);
		if (e == null)
			return;
		cargarEmpleadoEnFormulario(e);
		btnModificar.setEnabled(true);
	}

	private void cargarEmpleadoEnFormulario(Empleado e) {
		cedulaOriginalModificar = e.getCedula();
		txtCedula.setText(e.getCedula());
		txtNombres.setText(e.getNombres());
		txtApellidos.setText(e.getApellidos());
		txtCelular.setText(e.getCelular());
		txtDireccion.setText(e.getDireccion());
		txtTelefono.setText(e.getTelefonoFijo());
		txtSalario.setText(String.valueOf((long) e.getSalarioBase()));
		cboDepartamento.setSelectedItem(e.getDepartamento());
		// Limpiar errores al cargar
		limpiarCampoError(txtCedula);
		limpiarCampoError(txtNombres);
		limpiarCampoError(txtApellidos);
		limpiarCampoError(txtCelular);
		limpiarCampoError(txtDireccion);
		limpiarCampoError(txtTelefono);
		limpiarCampoError(txtSalario);
	}

	private boolean hayDatosEnFormulario() {
		return !txtCedula.getText().trim().isEmpty() || !txtNombres.getText().trim().isEmpty()
				|| !txtApellidos.getText().trim().isEmpty() || !txtCelular.getText().trim().isEmpty();
	}

	/** Muestra confirmación antes de limpiar si hay datos escritos. */
	private void confirmarLimpiar() {
		if (hayDatosEnFormulario()) {
			int resp = JOptionPane.showConfirmDialog(this,
					"¿Desea limpiar todos los campos?\nSe perderán los datos no guardados.", "Confirmar limpieza",
					JOptionPane.YES_NO_OPTION);
			if (resp != JOptionPane.YES_OPTION)
				return;
		}
		limpiarCamposSilencioso();
	}

	private void limpiarCamposSilencioso() {
		txtCedula.setText("");
		limpiarCampoError(txtCedula);
		txtNombres.setText("");
		limpiarCampoError(txtNombres);
		txtApellidos.setText("");
		limpiarCampoError(txtApellidos);
		txtCelular.setText("");
		limpiarCampoError(txtCelular);
		txtDireccion.setText("");
		limpiarCampoError(txtDireccion);
		txtTelefono.setText("");
		limpiarCampoError(txtTelefono);
		txtSalario.setText("");
		limpiarCampoError(txtSalario);
		cboDepartamento.setSelectedIndex(0);
		cboCedulasModificar.setSelectedIndex(0);
		cedulaOriginalModificar = null;
		btnModificar.setEnabled(false);
		txtCedula.requestFocus();
	}

	private void listarReporte() {
		String tipo = cboTipoReporte.getSelectedItem().toString();
		limpiarTabla();

		switch (tipo) {
		case "Todos":
			listar(repositorio.listarTodos());
			break;

		case "Por cédula": {
			String filtro = txtFiltro.getText().trim();
			if (filtro.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Ingrese una cédula para buscar.", "Filtro vacío",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			if (!filtro.matches("[0-9]+")) {
				JOptionPane.showMessageDialog(this, "Para buscar por cédula, ingrese solo números.", "Formato inválido",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			Empleado e = repositorio.buscarPorCedula(filtro);
			if (e != null)
				modelo.addRow(e.toFila());
			else
				JOptionPane.showMessageDialog(this, "No se encontró ningún empleado con la cédula " + filtro + ".",
						"Sin resultados", JOptionPane.INFORMATION_MESSAGE);
			break;
		}

		case "Por nombres o apellidos": {
			String filtro = txtFiltro.getText().trim();
			if (filtro.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Ingrese un nombre o apellido para buscar.", "Filtro vacío",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			if (!filtro.matches("[A-Za-zÁÉÍÓÚáéíóúÑñ ]+")) {
				JOptionPane.showMessageDialog(this, "Para buscar por nombre o apellido, ingrese solo letras.",
						"Formato inválido", JOptionPane.WARNING_MESSAGE);
				return;
			}
			List<Empleado> resultado = repositorio.buscarPorNombreApellido(filtro);
			if (resultado.isEmpty()) {
				JOptionPane.showMessageDialog(this, "No se encontraron empleados con ese nombre o apellido.",
						"Sin resultados", JOptionPane.INFORMATION_MESSAGE);
			} else {
				listar(resultado);
			}
			break;
		}

		case "Por departamento": {
			// Usa el combo especial de departamento
			String dep = cboDepartamentoFiltro.getSelectedItem().toString();
			List<Empleado> resultado = repositorio.buscarPorDepartamento(dep);
			if (resultado.isEmpty()) {
				JOptionPane.showMessageDialog(this, "No hay empleados en el departamento " + dep + ".",
						"Sin resultados", JOptionPane.INFORMATION_MESSAGE);
			} else {
				listar(resultado);
			}
			break;
		}

		case "Con subsidio de transporte": {
			List<Empleado> resultado = repositorio.listarConSubsidio();
			if (resultado.isEmpty()) {
				JOptionPane.showMessageDialog(this, "No hay empleados con subsidio de transporte actualmente.",
						"Sin resultados", JOptionPane.INFORMATION_MESSAGE);
			} else {
				listar(resultado);
			}
			break;
		}
		}
	}

	private void listarTodos() {
		listar(repositorio.listarTodos());
	}

	private void listar(List<Empleado> empleados) {
		limpiarTabla();
		for (Empleado emp : empleados)
			modelo.addRow(emp.toFila());
	}

	private void limpiarTabla() {
		modelo.setRowCount(0);
	}

	private void actualizarComboCedulas() {
		cboCedulasModificar.removeAllItems();
		cboCedulasModificar.addItem("Seleccione cédula para modificar");
		for (Empleado e : repositorio.listarTodos()) {
			cboCedulasModificar.addItem(e.getCedula());
		}
	}

	public static void abrir() {
		SwingUtilities.invokeLater(() -> new FrmEmpleados().setVisible(true));
	}

	// ── Clases internas de UI ─────────────────────────────────────────────────

	private static class PromptTextField extends JTextField {
		private final String prompt;

		PromptTextField(String prompt) {
			this.prompt = prompt;
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			if (getText().isEmpty() && !isFocusOwner()) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
				g2.setColor(new Color(148, 163, 184));
				g2.setFont(getFont());
				FontMetrics fm = g2.getFontMetrics();
				int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
				g2.drawString(prompt, 12, y);
				g2.dispose();
			}
		}
	}

	private static class SeparadorVertical extends JComponent {
		SeparadorVertical() {
			setPreferredSize(new Dimension(24, 40));
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			g.setColor(BORDE_ROSA);
			int x = getWidth() / 2;
			g.drawLine(x, 2, x, getHeight() - 2);
		}
	}

	private static class RoundedBorder extends AbstractBorder {
		private final Color color;
		private final int radius;

		RoundedBorder(Color c, int r) {
			this.color = c;
			this.radius = r;
		}

		@Override
		public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(color);
			g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
			g2.dispose();
		}

		@Override
		public Insets getBorderInsets(Component c) {
			return new Insets(1, 1, 1, 1);
		}

		@Override
		public Insets getBorderInsets(Component c, Insets i) {
			i.left = i.right = i.top = i.bottom = 1;
			return i;
		}
	}

	private static class RoundedHeaderBorder extends AbstractBorder {
		private final Color background, border;
		private final int radius;

		RoundedHeaderBorder(Color bg, Color b, int r) {
			background = bg;
			border = b;
			radius = r;
		}

		@Override
		public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(background);
			g2.fillRoundRect(x, y, w - 1, h + radius, radius, radius);
			g2.setColor(border);
			g2.drawLine(x, y + h - 1, x + w - 1, y + h - 1);
			g2.dispose();
		}

		@Override
		public Insets getBorderInsets(Component c) {
			return new Insets(0, 0, 0, 0);
		}
	}

	private static class ShadowBorder extends AbstractBorder {
		private final Color shadow, border;
		private final int radius;

		ShadowBorder(Color s, Color b, int r) {
			shadow = s;
			border = b;
			radius = r;
		}

		@Override
		public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(new Color(shadow.getRed(), shadow.getGreen(), shadow.getBlue(), 80));
			g2.fillRoundRect(x + 2, y + 3, w - 5, h - 5, radius, radius);
			g2.setColor(Color.WHITE);
			g2.fillRoundRect(x, y, w - 4, h - 4, radius, radius);
			g2.setColor(border);
			g2.drawRoundRect(x, y, w - 4, h - 4, radius, radius);
			g2.dispose();
		}

		@Override
		public Insets getBorderInsets(Component c) {
			return new Insets(4, 4, 7, 7);
		}

		@Override
		public Insets getBorderInsets(Component c, Insets i) {
			i.top = 4;
			i.left = 4;
			i.bottom = 7;
			i.right = 7;
			return i;
		}
	}
}