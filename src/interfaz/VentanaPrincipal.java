package interfaz;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import negocio.*;
import modelo.*;
import estructuras.AlgoritmosBusquedaOrdenamiento;

public class VentanaPrincipal extends JFrame {

    private Sistema sistema;
    private Usuario usuarioActual;

    private GestorUsuarios gestorUsuarios;
    private GestorPerros gestorPerros;
    private GestorPostulantes gestorPostulantes;
    private GestorSolicitudes gestorSolicitudes;
    private GestorEvaluaciones gestorEvaluaciones;

    public VentanaPrincipal(Sistema sistema, Usuario usuarioActual) {
        this.sistema = sistema;
        this.usuarioActual = usuarioActual;
        this.gestorUsuarios = new GestorUsuarios(sistema);
        this.gestorPerros = new GestorPerros(sistema);
        this.gestorPostulantes = new GestorPostulantes(sistema, gestorUsuarios);
        this.gestorSolicitudes = new GestorSolicitudes(sistema);
        this.gestorEvaluaciones = new GestorEvaluaciones(sistema, gestorPostulantes);

        setTitle("Refugio de Mascotas - Avance 2 - " + usuarioActual.getRol() + " - " + usuarioActual.getUsuario());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel titulo = new JLabel("Sistema de Adopción Responsable - Usuario: " + usuarioActual.getUsuario()
                + " | Rol: " + usuarioActual.getRol());
        titulo.setFont(SwingUtil.FUENTE_TITULO);
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titulo, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        cargarPestanas(pestanas);
        add(pestanas, BorderLayout.CENTER);

        JButton cerrarSesion = new JButton("Cerrar sesión");
        cerrarSesion.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cerrarSesion();
            }
        });
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sur.add(cerrarSesion);
        add(sur, BorderLayout.SOUTH);
    }

    private void cargarPestanas(JTabbedPane pestanas) {
        if (usuarioActual instanceof Administrador) {
            pestanas.addTab("1. Gestión de perros", new PanelPerros(sistema, gestorPerros));
            pestanas.addTab("2. Adopciones - Postulantes",
                    new PanelPostulantes(sistema, gestorPostulantes, gestorSolicitudes));
        } else if (usuarioActual instanceof Evaluador) {
            pestanas.addTab("2. Evaluación de adopciones",
                    new PanelEvaluaciones(sistema, gestorEvaluaciones, gestorSolicitudes, (Evaluador) usuarioActual));
        } else if (usuarioActual instanceof Veterinario) {
            pestanas.addTab("1. Gestión de perros - Salud", new PanelSalud(sistema, gestorPerros, usuarioActual));
        } else if (usuarioActual instanceof EspecialistaConducta) {
            pestanas.addTab("1. Gestión de perros - Conducta", new PanelConducta(sistema, gestorPerros, usuarioActual));
        } else if (usuarioActual instanceof Postulante) {
            JTabbedPane adopciones = new JTabbedPane();
            adopciones.addTab("Solicitar adopción",
                    new PanelCatalogo(sistema, gestorPerros, gestorSolicitudes, gestorEvaluaciones, (Postulante) usuarioActual));
            adopciones.addTab("Mis solicitudes", new PanelMisSolicitudes(sistema, gestorSolicitudes, (Postulante) usuarioActual));
            pestanas.addTab("2. Evaluación de adopciones", adopciones);
        }
    }

    private void cerrarSesion() {
        dispose();
        VentanaLogin login = new VentanaLogin(sistema);
        login.setVisible(true);
    }
}

class PanelPerros extends JPanel {

    private Sistema sistema;
    private GestorPerros gestorPerros;

    private JTable tabla;
    private DefaultTableModel modelo;
    private JTable tablaAdoptados;
    private DefaultTableModel modeloAdoptados;
    private JTextField txtNombre;
    private JTextField txtEdad;
    private JComboBox<String> cboUnidad;
    private JComboBox<String> cboTamano;
    private JComboBox<String> cboSalud;
    private JTextArea txtDetalleSalud;
    private JComboBox<String> cboConducta;
    private JComboBox<String> cboEnergia;
    private JCheckBox chkNinos;
    private JCheckBox chkAnimales;
    private JLabel lblMensaje;
    private JButton btnRegistrar;
    private JButton btnActualizar;

    private JComboBox<String> cboFiltroSalud;
    private JComboBox<String> cboFiltroConducta;
    private JComboBox<String> cboFiltroTamano;
    private JComboBox<String> cboFiltroEstado;

    public PanelPerros(Sistema sistema, GestorPerros gestorPerros) {
        this.sistema = sistema;
        this.gestorPerros = gestorPerros;
        setLayout(new BorderLayout());

        modelo = SwingUtil.modelo(new String[] { "Código", "Nombre", "Edad", "Tamaño", "Salud", "Conducta", "Energía",
                "Estado", "Condición" });
        tabla = new JTable(modelo);
        SwingUtil.ajustarColumnas(tabla, new int[] { 50, 90, 65, 75, 75, 75, 65, 130, 200 });

        modeloAdoptados = SwingUtil.modelo(new String[] { "Código", "Nombre", "Edad", "Tamaño", "Salud", "Conducta",
                "Energía", "Estado", "Condición" });
        tablaAdoptados = new JTable(modeloAdoptados);
        SwingUtil.ajustarColumnas(tablaAdoptados, new int[] { 50, 90, 65, 75, 75, 75, 65, 130, 200 });

        JPanel panelActivos = new JPanel(new BorderLayout());
        panelActivos.setBorder(BorderFactory.createTitledBorder("Animales activos (Disponibles y en tratamiento)"));
        panelActivos.add(SwingUtil.scrollTabla(tabla), BorderLayout.CENTER);

        JPanel panelAdoptados = new JPanel(new BorderLayout());
        panelAdoptados.setBorder(BorderFactory.createTitledBorder("Animales adoptados"));
        panelAdoptados.add(SwingUtil.scrollTabla(tablaAdoptados), BorderLayout.CENTER);

        JSplitPane splitTablas = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelActivos, panelAdoptados);
        splitTablas.setDividerLocation(200);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(splitTablas, BorderLayout.CENTER);
        centerPanel.add(crearPanelFiltros(), BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        JPanel form = crearFormulario();
        add(form, BorderLayout.EAST);

        tabla.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    if (tabla.getSelectedRow() >= 0) {
                        tablaAdoptados.clearSelection();
                        cargarSeleccion();
                    } else if (tablaAdoptados.getSelectedRow() < 0) {
                        setFormEditable(true);
                        limpiar();
                    }
                }
            }
        });
        tablaAdoptados.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    if (tablaAdoptados.getSelectedRow() >= 0) {
                        tabla.clearSelection();
                        cargarSeleccionAdoptados();
                    } else if (tabla.getSelectedRow() < 0) {
                        setFormEditable(true);
                        limpiar();
                    }
                }
            }
        });

        tabla.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (tabla.rowAtPoint(e.getPoint()) < 0) {
                    tabla.clearSelection();
                }
            }
        });
        tablaAdoptados.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (tablaAdoptados.rowAtPoint(e.getPoint()) < 0) {
                    tablaAdoptados.clearSelection();
                }
            }
        });
        cargarTabla();
    }

    private JPanel crearPanelFiltros() {
        JPanel panel = SwingUtil.panelConBorde("Filtrar por categoria");
        panel.setLayout(new FlowLayout(FlowLayout.LEFT));
        cboFiltroSalud = new JComboBox<String>(new String[] { "Todos", "Buena", "Regular", "Delicada" });
        cboFiltroConducta = new JComboBox<String>(new String[] { "Todos", "Tranquila", "Nerviosa", "Agresiva" });
        cboFiltroTamano = new JComboBox<String>(new String[] { "Todos", "Pequeño", "Mediano", "Grande" });
        cboFiltroEstado = new JComboBox<String>(
                new String[] { "Todos", "Listo para evaluacion", "En recuperacion", "Aprobado" });
        JButton btnFiltrar = new JButton("Filtrar");
        JButton btnLimpiarFiltros = new JButton("Quitar filtros");
        btnFiltrar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cargarTabla();
            }
        });
        btnLimpiarFiltros.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cboFiltroSalud.setSelectedIndex(0);
                cboFiltroConducta.setSelectedIndex(0);
                cboFiltroTamano.setSelectedIndex(0);
                cboFiltroEstado.setSelectedIndex(0);
                cargarTabla();
            }
        });
        panel.add(new JLabel("Salud:"));
        panel.add(cboFiltroSalud);
        panel.add(new JLabel("Conducta:"));
        panel.add(cboFiltroConducta);
        panel.add(new JLabel("Tamaño:"));
        panel.add(cboFiltroTamano);
        panel.add(new JLabel("Estado:"));
        panel.add(cboFiltroEstado);
        panel.add(btnFiltrar);
        panel.add(btnLimpiarFiltros);
        return panel;
    }

    private String obtenerCondicion(Perro p) {
        boolean tieneProblemaSalud = !p.getSalud().equalsIgnoreCase("Buena");
        boolean tieneProblemaConducta = p.getConducta().equalsIgnoreCase("Agresiva")
                || p.getConducta().equalsIgnoreCase("Nerviosa");
        if (tieneProblemaSalud && tieneProblemaConducta) {
            String detalle = p.getDetallesSalud();
            if (detalle == null || detalle.trim().isEmpty()) {
                detalle = "Salud delicada";
            }
            return detalle + " y problema de conducta es " + p.getConducta().toLowerCase();
        } else if (tieneProblemaSalud) {
            String detalle = p.getDetallesSalud();
            if (detalle == null || detalle.trim().isEmpty()) {
                return "Salud delicada";
            }
            return detalle;
        } else if (tieneProblemaConducta) {
            return "Problema de conducta es " + p.getConducta().toLowerCase();
        } else {
            return "Estable";
        }
    }

    private JPanel crearFormulario() {
        JPanel form = SwingUtil.panelConBorde("Registro básico del animal");
        txtNombre = new JTextField(14);
        txtEdad = new JTextField(14);
        cboUnidad = new JComboBox<String>(Perro.UNIDAD_EDAD);
        cboTamano = new JComboBox<String>(Perro.TAMANO_VALORES);
        cboSalud = new JComboBox<String>(Perro.SALUD_VALORES);
        txtDetalleSalud = new JTextArea(3, 14);
        cboConducta = new JComboBox<String>(Perro.CONDUCTA_VALORES);
        cboEnergia = new JComboBox<String>(Perro.ENERGIA_VALORES);
        chkNinos = new JCheckBox("Convive con niños");
        chkAnimales = new JCheckBox("Convive con otros animales");
        lblMensaje = SwingUtil.mensaje();
        int y = 0;
        SwingUtil.agregar(form, SwingUtil.etiqueta("Nombre:"), 0, y, 1);
        SwingUtil.agregar(form, txtNombre, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Edad:"), 0, y, 1);
        SwingUtil.agregar(form, txtEdad, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Unidad:"), 0, y, 1);
        SwingUtil.agregar(form, cboUnidad, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Tamaño:"), 0, y, 1);
        SwingUtil.agregar(form, cboTamano, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Salud inicial:"), 0, y, 1);
        SwingUtil.agregar(form, cboSalud, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Detalle salud:"), 0, y, 1);
        SwingUtil.agregar(form, new JScrollPane(txtDetalleSalud), 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Conducta inicial:"), 0, y, 1);
        SwingUtil.agregar(form, cboConducta, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Energía:"), 0, y, 1);
        SwingUtil.agregar(form, cboEnergia, 1, y++, 1);
        SwingUtil.agregar(form, chkNinos, 0, y++, 2);
        SwingUtil.agregar(form, chkAnimales, 0, y++, 2);
        btnRegistrar = new JButton("Registrar animal");
        btnActualizar = new JButton("Actualizar edad");
        JButton btnEliminar = new JButton("Eliminar");
        btnRegistrar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                registrar();
            }
        });
        btnActualizar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                actualizar();
            }
        });
        btnEliminar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                eliminar();
            }
        });
        SwingUtil.agregar(form, btnRegistrar, 0, y++, 2);
        SwingUtil.agregar(form, btnActualizar, 0, y++, 2);
        SwingUtil.agregar(form, btnEliminar, 0, y++, 2);
        SwingUtil.agregar(form, lblMensaje, 0, y++, 2);
        return form;
    }

    private void registrar() {
        if (btnRegistrar.isVisible() && !txtNombre.isEditable()) {
            SwingUtil.error(lblMensaje, "Deseleccione el animal de la tabla para registrar uno nuevo.");
            return;
        }
        try {
            gestorPerros.crearCaso(SwingUtil.texto(txtNombre), SwingUtil.entero(txtEdad, "edad"),
                    SwingUtil.valorCombo(cboUnidad), SwingUtil.valorCombo(cboTamano),
                    SwingUtil.valorCombo(cboSalud), SwingUtil.texto(txtDetalleSalud),
                    SwingUtil.valorCombo(cboConducta), SwingUtil.valorCombo(cboEnergia),
                    chkNinos.isSelected(), chkAnimales.isSelected());
            SwingUtil.guardar(sistema, lblMensaje);
            SwingUtil.exito(lblMensaje, "Animal registrado correctamente.");
            limpiar();
            cargarTabla();
        } catch (Exception e) {
            SwingUtil.error(lblMensaje, e.getMessage());
        }
    }

    private void actualizar() {
        try {
            int codigo = codigoSeleccionado();
            int nuevaEdad = SwingUtil.entero(txtEdad, "edad");
            Perro p = gestorPerros.buscarPorCodigo(codigo);
            p.setEdad(nuevaEdad);
            SwingUtil.guardar(sistema, lblMensaje);
            SwingUtil.exito(lblMensaje, "Edad del animal actualizada.");
            cargarTabla();
        } catch (Exception e) {
            SwingUtil.error(lblMensaje, e.getMessage());
        }
    }

    private void eliminar() {
        try {
            gestorPerros.eliminarPerro(codigoSeleccionado());
            SwingUtil.guardar(sistema, lblMensaje);
            SwingUtil.exito(lblMensaje, "Animal eliminado.");
            limpiar();
            cargarTabla();
        } catch (Exception e) {
            SwingUtil.error(lblMensaje, e.getMessage());
        }
    }

    private int codigoSeleccionado() throws Exception {
        int filaActivos = tabla.getSelectedRow();
        int filaAdoptados = tablaAdoptados.getSelectedRow();
        if (filaActivos >= 0) {
            return Integer.parseInt(modelo.getValueAt(tabla.convertRowIndexToModel(filaActivos), 0).toString());
        }
        if (filaAdoptados >= 0) {
            return Integer.parseInt(
                    modeloAdoptados.getValueAt(tablaAdoptados.convertRowIndexToModel(filaAdoptados), 0).toString());
        }
        throw new Exception("Debe seleccionar un animal de la tabla.");
    }

    private void cargarSeleccion() {
        if (tabla.getSelectedRow() < 0) {
            setFormEditable(true);
            limpiar();
            return;
        }
        try {
            Perro p = gestorPerros.buscarPorCodigo(codigoSeleccionado());
            txtNombre.setText(p.getNombre());
            txtEdad.setText(String.valueOf(p.getEdad()));
            cboUnidad.setSelectedItem(p.getUnidadEdad());
            cboTamano.setSelectedItem(p.getTamano());
            cboSalud.setSelectedItem(p.getSalud());
            txtDetalleSalud.setText(p.getDetallesSalud());
            cboConducta.setSelectedItem(p.getConducta());
            cboEnergia.setSelectedItem(p.getEnergia());
            chkNinos.setSelected(p.isConviveNinos());
            chkAnimales.setSelected(p.isConviveOtrosAnimales());
            setFormEditable(false);
        } catch (Exception e) {
            SwingUtil.error(lblMensaje, e.getMessage());
        }
    }

    private void cargarSeleccionAdoptados() {
        if (tablaAdoptados.getSelectedRow() < 0) {
            setFormEditable(true);
            limpiar();
            return;
        }
        try {
            Perro p = gestorPerros.buscarPorCodigo(codigoSeleccionado());
            txtNombre.setText(p.getNombre());
            txtEdad.setText(String.valueOf(p.getEdad()));
            cboUnidad.setSelectedItem(p.getUnidadEdad());
            cboTamano.setSelectedItem(p.getTamano());
            cboSalud.setSelectedItem(p.getSalud());
            txtDetalleSalud.setText(p.getDetallesSalud());
            cboConducta.setSelectedItem(p.getConducta());
            cboEnergia.setSelectedItem(p.getEnergia());
            chkNinos.setSelected(p.isConviveNinos());
            chkAnimales.setSelected(p.isConviveOtrosAnimales());
            setFormEditable(false);
        } catch (Exception e) {
            SwingUtil.error(lblMensaje, e.getMessage());
        }
    }

    private void setFormEditable(boolean editable) {
        txtNombre.setEditable(editable);
        txtEdad.setEditable(true);
        txtDetalleSalud.setEditable(editable);
        cboUnidad.setEnabled(editable);
        cboTamano.setEnabled(editable);
        cboSalud.setEnabled(editable);
        cboConducta.setEnabled(editable);
        cboEnergia.setEnabled(editable);
        chkNinos.setEnabled(editable);
        chkAnimales.setEnabled(editable);
        if (btnRegistrar != null) {
            btnRegistrar.setVisible(editable);
        }
        if (btnActualizar != null) {
            btnActualizar.setVisible(!editable);
        }
    }

    private void cargarTabla() {
        String filtroSalud = cboFiltroSalud != null ? SwingUtil.valorCombo(cboFiltroSalud) : "Todos";
        String filtroConducta = cboFiltroConducta != null ? SwingUtil.valorCombo(cboFiltroConducta) : "Todos";
        String filtroTamano = cboFiltroTamano != null ? SwingUtil.valorCombo(cboFiltroTamano) : "Todos";
        String filtroEstado = cboFiltroEstado != null ? SwingUtil.valorCombo(cboFiltroEstado) : "Todos";
        modelo.setRowCount(0);
        if (modeloAdoptados != null) {
            modeloAdoptados.setRowCount(0);
        }
        for (Perro p : gestorPerros.listarTodos()) {
            if (!filtroSalud.equals("Todos") && !p.getSalud().equalsIgnoreCase(filtroSalud))
                continue;
            if (!filtroConducta.equals("Todos") && !p.getConducta().equalsIgnoreCase(filtroConducta))
                continue;
            if (!filtroTamano.equals("Todos") && !p.getTamano().equalsIgnoreCase(filtroTamano))
                continue;
            if (!filtroEstado.equals("Todos") && !p.getEstadoCaso().equalsIgnoreCase(filtroEstado))
                continue;

            Object[] row = new Object[] { p.getCodigo(), p.getNombre(), p.getEdad() + " " + p.getUnidadEdad(),
                    p.getTamano(), p.getSalud(), p.getConducta(), p.getEnergia(), p.getEstadoCaso(),
                    obtenerCondicion(p) };

            if (p.isRetirado()) {
                if (modeloAdoptados != null) {
                    modeloAdoptados.addRow(row);
                }
            } else {
                modelo.addRow(row);
            }
        }
    }

    private void limpiar() {
        txtNombre.setText("");
        txtEdad.setText("");
        txtDetalleSalud.setText("");
        chkNinos.setSelected(false);
        chkAnimales.setSelected(false);
    }
}

class PanelPostulantes extends JPanel {

    private Sistema sistema;
    private GestorPostulantes gestorPostulantes;
    private GestorSolicitudes gestorSolicitudes;
    private JTable tabla;
    private DefaultTableModel modelo;
    private JTextField txtCedula, txtNombre;
    private JComboBox<String> cboVivienda, cboTiempo, cboExperiencia;
    private JCheckBox chkNinos, chkMascotas;
    private JTextArea txtMotivo, areaIntereses;
    private JLabel lblMensaje;

    public PanelPostulantes(Sistema sistema, GestorPostulantes gestorPostulantes, GestorSolicitudes gestorSolicitudes) {
        this.sistema = sistema;
        this.gestorPostulantes = gestorPostulantes;
        this.gestorSolicitudes = gestorSolicitudes;
        setLayout(new BorderLayout());
        modelo = SwingUtil.modelo(
                new String[] { "Cédula", "Nombre", "Vivienda", "Tiempo", "Experiencia", "Estado", "Solicitudes" });
        tabla = new JTable(modelo);
        SwingUtil.ajustarColumnas(tabla, new int[] { 90, 140, 110, 80, 90, 160, 70 });
        add(SwingUtil.scrollTabla(tabla), BorderLayout.CENTER);
        add(crearFormulario(), BorderLayout.EAST);
        cargarTabla();
        tabla.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                cargarSeleccion();
            }
        });
        tabla.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (tabla.rowAtPoint(e.getPoint()) < 0)
                    tabla.clearSelection();
            }
        });
    }

    private JPanel crearFormulario() {
        JPanel form = SwingUtil.panelConBorde("Postulante");
        txtCedula = new JTextField(13);
        txtCedula.setEditable(false);
        txtNombre = new JTextField(13);
        txtNombre.setEditable(false);
        cboVivienda = new JComboBox<String>(new String[] { "Casa", "Departamento", "Finca", "Otro" });
        cboVivienda.setEnabled(false);
        cboTiempo = new JComboBox<String>(new String[] { "Bajo", "Medio", "Alto" });
        cboTiempo.setEnabled(false);
        cboExperiencia = new JComboBox<String>(new String[] { "Ninguna", "Media", "Alta" });
        cboExperiencia.setEnabled(false);
        chkNinos = new JCheckBox("Tiene niños");
        chkNinos.setEnabled(false);
        chkMascotas = new JCheckBox("Tiene mascotas");
        chkMascotas.setEnabled(false);
        txtMotivo = new JTextArea(3, 13);
        txtMotivo.setEditable(false);
        areaIntereses = new JTextArea(5, 13);
        areaIntereses.setEditable(false);
        lblMensaje = SwingUtil.mensaje();
        int y = 0;
        SwingUtil.agregar(form, SwingUtil.etiqueta("Cédula:"), 0, y, 1);
        SwingUtil.agregar(form, txtCedula, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Nombre:"), 0, y, 1);
        SwingUtil.agregar(form, txtNombre, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Vivienda:"), 0, y, 1);
        SwingUtil.agregar(form, cboVivienda, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Tiempo:"), 0, y, 1);
        SwingUtil.agregar(form, cboTiempo, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Experiencia:"), 0, y, 1);
        SwingUtil.agregar(form, cboExperiencia, 1, y++, 1);
        SwingUtil.agregar(form, chkNinos, 0, y, 1);
        SwingUtil.agregar(form, chkMascotas, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Motivo:"), 0, y, 1);
        SwingUtil.agregar(form, new JScrollPane(txtMotivo), 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Solicitudes:"), 0, y, 1);
        SwingUtil.agregar(form, new JScrollPane(areaIntereses), 1, y++, 1);
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnDesactivar = new JButton("Desactivar");
        JButton btnReactivar = new JButton("Reactivar");
        btnEliminar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                eliminar();
            }
        });
        btnDesactivar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                desactivar();
            }
        });
        btnReactivar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                reactivar();
            }
        });
        SwingUtil.agregar(form, btnEliminar, 0, y++, 2);
        SwingUtil.agregar(form, btnDesactivar, 0, y++, 2);
        SwingUtil.agregar(form, btnReactivar, 0, y++, 2);
        SwingUtil.agregar(form, lblMensaje, 0, y++, 2);
        return form;
    }

    private void eliminar() {
        try {
            gestorPostulantes.eliminarPostulante(cedulaSeleccionada());
            SwingUtil.guardar(sistema, lblMensaje);
            SwingUtil.exito(lblMensaje, "Postulante eliminado.");
            limpiar();
            cargarTabla();
        } catch (Exception e) {
            SwingUtil.error(lblMensaje, e.getMessage());
        }
    }

    private void desactivar() {
        try {
            gestorPostulantes.desactivarPostulante(cedulaSeleccionada());
            SwingUtil.guardar(sistema, lblMensaje);
            SwingUtil.exito(lblMensaje, "Postulante inhabilitado.");
            cargarTabla();
        } catch (Exception e) {
            SwingUtil.error(lblMensaje, e.getMessage());
        }
    }

    private void reactivar() {
        try {
            gestorPostulantes.reactivarPostulante(cedulaSeleccionada());
            SwingUtil.guardar(sistema, lblMensaje);
            SwingUtil.exito(lblMensaje, "Postulante reactivado.");
            cargarTabla();
        } catch (Exception e) {
            SwingUtil.error(lblMensaje, e.getMessage());
        }
    }

    private String cedulaSeleccionada() throws Exception {
        int fila = tabla.getSelectedRow();
        if (fila < 0)
            throw new Exception("Debe seleccionar un postulante.");
        return modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0).toString();
    }

    private void cargarSeleccion() {
        if (tabla.getSelectedRow() < 0) {
            limpiar();
            return;
        }
        try {
            Postulante p = gestorPostulantes.buscarPorCedulaObligatorio(cedulaSeleccionada());
            txtCedula.setText(p.getCedula());
            txtNombre.setText(p.getNombre());
            cboVivienda.setSelectedItem(p.getVivienda());
            cboTiempo.setSelectedItem(p.getTiempoDisponible());
            cboExperiencia.setSelectedItem(p.getExperiencia());
            chkNinos.setSelected(p.isTieneNinos());
            chkMascotas.setSelected(p.isTieneOtrasMascotas());
            txtMotivo.setText(p.getMotivo());
            String texto = "";
            for (Solicitud s : gestorSolicitudes.solicitudesDePostulante(p.getCedula())) {
                texto += s.getPerro().getNombre() + " - " + s.getPreferencia().getEtiqueta() + "\n";
            }
            areaIntereses.setText(texto);
        } catch (Exception e) {
            SwingUtil.error(lblMensaje, e.getMessage());
        }
    }

    private void limpiar() {
        txtCedula.setText("");
        txtNombre.setText("");
        txtMotivo.setText("");
        areaIntereses.setText("");
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        for (Postulante p : gestorPostulantes.listarTodos()) {
            String estadoLabel = p.getEstadoPostulante().getEtiqueta();
            modelo.addRow(new Object[] { p.getCedula(), p.getNombre(), p.getVivienda(), p.getTiempoDisponible(),
                    p.getExperiencia(), estadoLabel,
                    String.valueOf(gestorSolicitudes.totalSolicitudesPostulante(p.getCedula())) });
        }
    }
}

class PanelEvaluaciones extends JPanel {

    private Sistema sistema;
    private GestorEvaluaciones gestorEvaluaciones;
    private GestorSolicitudes gestorSolicitudes;
    private Evaluador evaluador;
    private JTable tablaSolicitudes, tablaEvaluaciones;
    private DefaultTableModel modeloSolicitudes, modeloEvaluaciones;
    private JComboBox<String> cboDecision;
    private JTextArea txtMotivo;
    private JLabel lblMensaje;
    private JTextField txtFiltroPerro, txtFiltroPostulante;
    private JComboBox<String> cboFiltroNivel;
    private Map<Integer, String> motivosTemporales = new HashMap<>();
    private Map<Integer, String> decisionesTemporales = new HashMap<>();

    public PanelEvaluaciones(Sistema sistema, GestorEvaluaciones gestorEvaluaciones,
            GestorSolicitudes gestorSolicitudes, Evaluador evaluador) {
        this.sistema = sistema;
        this.gestorEvaluaciones = gestorEvaluaciones;
        this.gestorSolicitudes = gestorSolicitudes;
        this.evaluador = evaluador;
        setLayout(new BorderLayout());
        add(crearPanelBusqueda(), BorderLayout.NORTH);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setTopComponent(crearPanelSolicitudes());
        split.setBottomComponent(crearPanelEvaluaciones());
        split.setDividerLocation(220);
        add(split, BorderLayout.CENTER);
        add(crearPanelAcciones(), BorderLayout.SOUTH);
        this.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent e) {
                cargarTablas();
            }

            public void ancestorRemoved(javax.swing.event.AncestorEvent e) {
            }

            public void ancestorMoved(javax.swing.event.AncestorEvent e) {
            }
        });
        cargarTablas();
    }

    private JPanel crearPanelBusqueda() {
        JPanel panel = SwingUtil.panelConBorde("Buscar solicitudes y evaluaciones");
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 5));
        txtFiltroPerro = new JTextField(12);
        txtFiltroPostulante = new JTextField(12);
        cboFiltroNivel = new JComboBox<String>(new String[] { "Todas", "Opción principal", "Opción secundaria" });
        cboFiltroNivel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cargarTablas();
            }
        });
        JButton btnLimpiar = new JButton("Limpiar filtros");
        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                cargarTablas();
            }

            public void removeUpdate(DocumentEvent e) {
                cargarTablas();
            }

            public void changedUpdate(DocumentEvent e) {
                cargarTablas();
            }
        };
        txtFiltroPerro.getDocument().addDocumentListener(dl);
        txtFiltroPostulante.getDocument().addDocumentListener(dl);
        btnLimpiar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                txtFiltroPerro.setText("");
                txtFiltroPostulante.setText("");
                cboFiltroNivel.setSelectedIndex(0);
            }
        });
        panel.add(new JLabel("Filtrar por Perro:"));
        panel.add(txtFiltroPerro);
        panel.add(new JLabel("Filtrar por Postulante (Nombre/Cédula):"));
        panel.add(txtFiltroPostulante);
        panel.add(new JLabel("Filtrar por Nivel:"));
        panel.add(cboFiltroNivel);
        panel.add(btnLimpiar);
        return panel;
    }

    private JPanel crearPanelSolicitudes() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Solicitudes reales registradas por postulantes"));
        modeloSolicitudes = SwingUtil
                .modelo(new String[] { "Perro", "Código", "Postulante", "Cédula", "Nivel", "Intereses postulante" });
        tablaSolicitudes = new JTable(modeloSolicitudes);
        tablaSolicitudes.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting())
                    lblMensaje.setText(" ");
            }
        });
        panel.add(SwingUtil.scrollTabla(tablaSolicitudes), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelEvaluaciones() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Evaluaciones"));
        modeloEvaluaciones = SwingUtil
                .modelo(new String[] { "Código", "Perro", "Postulante", "Puntaje", "Resultado", "Decisión" });
        tablaEvaluaciones = new JTable(modeloEvaluaciones);
        tablaEvaluaciones.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    lblMensaje.setText(" ");
                    cargarEvaluacionSeleccionada();
                }
            }
        });
        tablaEvaluaciones.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = tablaEvaluaciones.rowAtPoint(e.getPoint());
                int col = tablaEvaluaciones.columnAtPoint(e.getPoint());
                if (row >= 0 && col == 3) {
                    try {
                        int modelRow = tablaEvaluaciones.convertRowIndexToModel(row);
                        int codigo = Integer.parseInt(modeloEvaluaciones.getValueAt(modelRow, 0).toString());
                        Evaluacion ev = gestorEvaluaciones.buscarEvaluacion(codigo);
                        JOptionPane.showMessageDialog(PanelEvaluaciones.this,
                                "El sistema determinó un puntaje de " + ev.getPuntaje()
                                        + "/100 por el siguiente motivo:\n\n" + ev.getRecomendacion(),
                                "Detalle y Motivo de Puntaje", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(PanelEvaluaciones.this, ex.getMessage(), "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
        panel.add(SwingUtil.scrollTabla(tablaEvaluaciones), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelAcciones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnEvaluar = new JButton("Evaluar solicitud seleccionada");
        JButton btnDecision = new JButton("Registrar decisión");
        cboDecision = new JComboBox<String>(GestorEvaluaciones.DECISIONES_VALIDAS);
        cboDecision.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int fila = tablaEvaluaciones.getSelectedRow();
                if (fila >= 0) {
                    try {
                        int modelRow = tablaEvaluaciones.convertRowIndexToModel(fila);
                        int codigo = Integer.parseInt(modeloEvaluaciones.getValueAt(modelRow, 0).toString());
                        Evaluacion ev = gestorEvaluaciones.buscarEvaluacion(codigo);
                        if (ev.getDecision().equalsIgnoreCase("Pendiente"))
                            decisionesTemporales.put(codigo, SwingUtil.valorCombo(cboDecision));
                    } catch (Exception ex) {
                    }
                }
            }
        });
        txtMotivo = new JTextArea(2, 25);
        txtMotivo.setEditable(true);
        txtMotivo.setOpaque(true);
        txtMotivo.setBackground(Color.WHITE);
        txtMotivo.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        txtMotivo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        txtMotivo.setLineWrap(true);
        txtMotivo.setWrapStyleWord(true);
        txtMotivo.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void update() {
                int fila = tablaEvaluaciones.getSelectedRow();
                if (fila >= 0) {
                    try {
                        int modelRow = tablaEvaluaciones.convertRowIndexToModel(fila);
                        int codigo = Integer.parseInt(modeloEvaluaciones.getValueAt(modelRow, 0).toString());
                        Evaluacion ev = gestorEvaluaciones.buscarEvaluacion(codigo);
                        if (ev.getDecision().equalsIgnoreCase("Pendiente")) {
                            motivosTemporales.put(codigo, txtMotivo.getText());
                        }
                    } catch (Exception ex) {
                    }
                }
            }

            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                update();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                update();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                update();
            }
        });
        lblMensaje = SwingUtil.mensaje();
        btnEvaluar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                evaluarSolicitud();
            }
        });
        btnDecision.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                registrarDecision();
            }
        });
        panel.add(btnEvaluar);
        panel.add(new JLabel("Decisión:"));
        panel.add(cboDecision);
        panel.add(new JLabel("Motivo:"));
        panel.add(txtMotivo);
        panel.add(btnDecision);
        panel.add(lblMensaje);
        return panel;
    }

    private void cargarEvaluacionSeleccionada() {
        int fila = tablaEvaluaciones.getSelectedRow();
        if (fila < 0) {
            cboDecision.setSelectedIndex(0);
            txtMotivo.setText("");
            return;
        }
        try {
            int modelRow = tablaEvaluaciones.convertRowIndexToModel(fila);
            int codigo = Integer.parseInt(modeloEvaluaciones.getValueAt(modelRow, 0).toString());
            Evaluacion ev = gestorEvaluaciones.buscarEvaluacion(codigo);
            txtMotivo.setText("");
            if (!ev.getDecision().equalsIgnoreCase("Pendiente")) {
                cboDecision.setSelectedItem(ev.getDecision());
            } else {
                cboDecision.setSelectedItem(decisionesTemporales.getOrDefault(ev.getCodigo(), "Aprobado"));
            }
        } catch (Exception ex) {
            cboDecision.setSelectedIndex(0);
            txtMotivo.setText("");
        }
    }

    private void evaluarSolicitud() {
        try {
            Solicitud s = solicitudSeleccionada();
            Evaluacion ev = gestorEvaluaciones.evaluarCompatibilidad(s.getPerro(), s.getPostulante(), evaluador);
            SwingUtil.guardar(sistema, lblMensaje);
            SwingUtil.exito(lblMensaje, "Evaluación creada. Puntaje: " + ev.getPuntaje() + "/100.");
            cargarTablas();
        } catch (Exception e) {
            SwingUtil.error(lblMensaje, e.getMessage());
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error al evaluar solicitud",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void registrarDecision() {
        try {
            int codigo = evaluacionSeleccionada();
            String decision = SwingUtil.valorCombo(cboDecision);
            String motivo = SwingUtil.texto(txtMotivo);

            gestorEvaluaciones.registrarDecision(codigo, decision, motivo, evaluador);

            SwingUtil.guardar(sistema, lblMensaje);
            SwingUtil.exito(lblMensaje, "Decisión registrada.");
            cargarTablas();
        } catch (Exception e) {
            SwingUtil.error(lblMensaje, e.getMessage());
            JOptionPane.showMessageDialog(this, e.getMessage(), "Alerta - No es posible registrar decisión",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private Solicitud solicitudSeleccionada() throws Exception {
        int fila = tablaSolicitudes.getSelectedRow();
        if (fila < 0)
            throw new Exception("Debe seleccionar una solicitud de la tabla superior.");
        int modelRow = tablaSolicitudes.convertRowIndexToModel(fila);
        int codigoPerro = Integer.parseInt(modeloSolicitudes.getValueAt(modelRow, 1).toString());
        String cedula = modeloSolicitudes.getValueAt(modelRow, 3).toString();
        for (Solicitud s : gestorSolicitudes.listarSolicitudesActivas()) {
            if (s.getPerro().getCodigo() == codigoPerro && s.getPostulante().getCedula().equals(cedula))
                return s;
        }
        throw new Exception("No se encontró la solicitud seleccionada.");
    }

    private int evaluacionSeleccionada() throws Exception {
        int fila = tablaEvaluaciones.getSelectedRow();
        if (fila < 0)
            throw new Exception("Debe seleccionar una evaluación de la tabla inferior.");
        return Integer
                .parseInt(modeloEvaluaciones.getValueAt(tablaEvaluaciones.convertRowIndexToModel(fila), 0).toString());
    }

    private void cargarTablas() {
        String filtroPerro = txtFiltroPerro != null ? txtFiltroPerro.getText().trim().toLowerCase() : "";
        String filtroPostulante = txtFiltroPostulante != null ? txtFiltroPostulante.getText().trim().toLowerCase() : "";
        String filtroNivel = cboFiltroNivel != null ? SwingUtil.valorCombo(cboFiltroNivel) : "Todas";
        modeloSolicitudes.setRowCount(0);
        for (Solicitud s : gestorSolicitudes.listarSolicitudesActivas()) {
            boolean matchPerro = filtroPerro.isEmpty() || s.getPerro().getNombre().toLowerCase().contains(filtroPerro);
            boolean matchPostulante = filtroPostulante.isEmpty()
                    || s.getPostulante().getNombre().toLowerCase().contains(filtroPostulante)
                    || s.getPostulante().getCedula().contains(filtroPostulante);
            boolean matchNivel = filtroNivel.equalsIgnoreCase("Todas")
                    || s.getPreferencia().getEtiqueta().equalsIgnoreCase(filtroNivel);
            if (matchPerro && matchPostulante && matchNivel) {
                modeloSolicitudes.addRow(new Object[] { s.getPerro().getNombre(), s.getPerro().getCodigo(),
                        s.getPostulante().getNombre(), s.getPostulante().getCedula(), s.getPreferencia().getEtiqueta(),
                        String.valueOf(gestorSolicitudes.totalSolicitudesPostulante(s.getPostulante().getCedula())) });
            }
        }
        modeloEvaluaciones.setRowCount(0);
        for (Evaluacion ev : gestorEvaluaciones.listarOrdenadasPorPuntajeDesc()) {
            boolean matchPerro = filtroPerro.isEmpty() || ev.getPerro().getNombre().toLowerCase().contains(filtroPerro);
            boolean matchPostulante = filtroPostulante.isEmpty()
                    || ev.getPostulante().getNombre().toLowerCase().contains(filtroPostulante)
                    || ev.getPostulante().getCedula().contains(filtroPostulante);
            if (matchPerro && matchPostulante) {
                modeloEvaluaciones.addRow(new Object[] { ev.getCodigo(), ev.getPerro().getNombre(),
                        ev.getPostulante().getNombre(), ev.getPuntaje(), ev.getResultado(), ev.getDecision() });
            }
        }
    }
}

class PanelSalud extends JPanel {

    private Sistema sistema;
    private GestorPerros gestorPerros;
    private Usuario usuarioActual;
    private JTable tabla;
    private DefaultTableModel modelo;
    private JComboBox<String> cboSalud;
    private JTextArea txtDetalle, txtHistorial;
    private JLabel lblMensaje;

    public PanelSalud(Sistema sistema, GestorPerros gestorPerros, Usuario usuarioActual) {
        this.sistema = sistema;
        this.gestorPerros = gestorPerros;
        this.usuarioActual = usuarioActual;
        setLayout(new BorderLayout());
        modelo = SwingUtil.modelo(new String[] { "Código", "Nombre", "Salud", "Detalle", "Estado" });
        tabla = new JTable(modelo);
        SwingUtil.ajustarColumnas(tabla, new int[] { 60, 150, 90, 260, 200 });
        add(SwingUtil.scrollTabla(tabla), BorderLayout.CENTER);
        JPanel panelSur = new JPanel(new BorderLayout());
        panelSur.add(crearAcciones(), BorderLayout.NORTH);
        JPanel panelHistorial = new JPanel(new BorderLayout());
        panelHistorial.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        txtHistorial = new JTextArea(4, 40);
        txtHistorial.setEditable(false);
        txtHistorial.setOpaque(false);
        txtHistorial.setBackground(panelSur.getBackground());
        txtHistorial.setFont(new Font("SansSerif", Font.PLAIN, 12));
        txtHistorial.setLineWrap(true);
        txtHistorial.setWrapStyleWord(true);
        panelHistorial.add(txtHistorial, BorderLayout.CENTER);
        panelSur.add(panelHistorial, BorderLayout.SOUTH);
        add(panelSur, BorderLayout.SOUTH);
        tabla.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting())
                    cargarHistorial();
            }
        });
        this.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent e) {
                if (lblMensaje != null)
                    lblMensaje.setText("");
                cargarTabla();
                cargarHistorial();
            }

            public void ancestorRemoved(javax.swing.event.AncestorEvent e) {
            }

            public void ancestorMoved(javax.swing.event.AncestorEvent e) {
            }
        });
        cargarTabla();
        cargarHistorial();
    }

    private JPanel crearAcciones() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cboSalud = new JComboBox<String>(Perro.SALUD_VALORES);
        txtDetalle = new JTextArea(2, 25);
        JButton btnSalud = new JButton("Actualizar salud");
        lblMensaje = SwingUtil.mensaje();
        btnSalud.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                actualizarSalud();
            }
        });
        p.add(new JLabel("Nueva salud:"));
        p.add(cboSalud);
        p.add(new JLabel("Detalle:"));
        p.add(new JScrollPane(txtDetalle));
        p.add(btnSalud);
        p.add(lblMensaje);
        return p;
    }

    private void actualizarSalud() {
        try {
            int codigo = codigoSeleccionado();
            gestorPerros.actualizarSalud(codigo, SwingUtil.valorCombo(cboSalud), SwingUtil.texto(txtDetalle),
                    usuarioActual);
            SwingUtil.guardar(sistema, lblMensaje);
            SwingUtil.exito(lblMensaje, "Salud actualizada.");
            txtDetalle.setText("");
            cargarTabla();
            cargarHistorial();
        } catch (Exception e) {
            SwingUtil.error(lblMensaje, e.getMessage());
        }
    }

    private int codigoSeleccionado() throws Exception {
        int fila = tabla.getSelectedRow();
        if (fila < 0)
            throw new Exception("Debe seleccionar un animal.");
        return Integer.parseInt(modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0).toString());
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        ArrayList<Perro> perros = gestorPerros.listarConProblemasDeSalud();
        for (Perro p : perros)
            modelo.addRow(new Object[] { p.getCodigo(), p.getNombre(), p.getSalud(), p.getDetallesSalud(),
                    p.getEstadoCaso() });
    }

    private void cargarHistorial() {
        int fila = tabla.getSelectedRow();
        if (tabla.getRowCount() == 0) {
            txtHistorial.setText("No hay perros para analizar.");
            return;
        }
        if (fila < 0) {
            txtHistorial.setText("Para ver el historial del animal, seleccione su nombre.");
            return;
        }
        try {
            Perro p = gestorPerros.buscarPorCodigo(codigoSeleccionado());
            StringBuilder sb = new StringBuilder();
            sb.append("Historial de controles de ").append(p.getNombre()).append(" (Código: ").append(p.getCodigo())
                    .append("):\n");
            if (p.getHistorialControles().isEmpty())
                sb.append("  - No hay controles registrados aún.");
            else
                for (String control : p.getHistorialControles())
                    sb.append("  - ").append(control).append("\n");
            txtHistorial.setText(sb.toString());
        } catch (Exception e) {
            txtHistorial.setText("Error al cargar historial: " + e.getMessage());
        }
    }
}

class PanelConducta extends JPanel {

    private Sistema sistema;
    private GestorPerros gestorPerros;
    private Usuario usuarioActual;
    private JTable tabla;
    private DefaultTableModel modelo;
    private JComboBox<String> cboConducta;
    private JTextArea txtObservacion, txtHistorial;
    private JLabel lblMensaje;

    public PanelConducta(Sistema sistema, GestorPerros gestorPerros, Usuario usuarioActual) {
        this.sistema = sistema;
        this.gestorPerros = gestorPerros;
        this.usuarioActual = usuarioActual;
        setLayout(new BorderLayout());
        modelo = SwingUtil.modelo(new String[] { "Código", "Nombre", "Conducta", "Energía", "Estado" });
        tabla = new JTable(modelo);
        SwingUtil.ajustarColumnas(tabla, new int[] { 60, 150, 100, 100, 230 });
        add(SwingUtil.scrollTabla(tabla), BorderLayout.CENTER);
        JPanel panelSur = new JPanel(new BorderLayout());
        panelSur.add(crearAcciones(), BorderLayout.NORTH);
        JPanel panelHistorial = new JPanel(new BorderLayout());
        panelHistorial.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        txtHistorial = new JTextArea(4, 40);
        txtHistorial.setEditable(false);
        txtHistorial.setOpaque(false);
        txtHistorial.setBackground(panelSur.getBackground());
        txtHistorial.setFont(new Font("SansSerif", Font.PLAIN, 12));
        txtHistorial.setLineWrap(true);
        txtHistorial.setWrapStyleWord(true);
        panelHistorial.add(txtHistorial, BorderLayout.CENTER);
        panelSur.add(panelHistorial, BorderLayout.SOUTH);
        add(panelSur, BorderLayout.SOUTH);
        tabla.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting())
                    cargarHistorial();
            }
        });
        this.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent e) {
                if (lblMensaje != null)
                    lblMensaje.setText("");
                cargarTabla();
                cargarHistorial();
            }

            public void ancestorRemoved(javax.swing.event.AncestorEvent e) {
            }

            public void ancestorMoved(javax.swing.event.AncestorEvent e) {
            }
        });
        cargarTabla();
        cargarHistorial();
    }

    private JPanel crearAcciones() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cboConducta = new JComboBox<String>(Perro.CONDUCTA_VALORES);
        txtObservacion = new JTextArea(2, 20);
        JButton btnConducta = new JButton("Actualizar conducta");
        lblMensaje = SwingUtil.mensaje();
        btnConducta.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                actualizarConducta();
            }
        });
        p.add(new JLabel("Nueva conducta:"));
        p.add(cboConducta);
        p.add(new JLabel("Observación:"));
        p.add(new JScrollPane(txtObservacion));
        p.add(btnConducta);
        p.add(lblMensaje);
        return p;
    }

    private void actualizarConducta() {
        try {
            int codigo = codigoSeleccionado();
            gestorPerros.actualizarConducta(codigo, SwingUtil.valorCombo(cboConducta), SwingUtil.texto(txtObservacion),
                    usuarioActual);
            SwingUtil.guardar(sistema, lblMensaje);
            SwingUtil.exito(lblMensaje, "Conducta actualizada.");
            txtObservacion.setText("");
            cargarTabla();
            cargarHistorial();
        } catch (Exception e) {
            SwingUtil.error(lblMensaje, e.getMessage());
        }
    }

    private int codigoSeleccionado() throws Exception {
        int fila = tabla.getSelectedRow();
        if (fila < 0)
            throw new Exception("Debe seleccionar un animal.");
        return Integer.parseInt(modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0).toString());
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        ArrayList<Perro> perros = gestorPerros.listarConProblemasDeConducta();
        for (Perro p : perros)
            modelo.addRow(
                    new Object[] { p.getCodigo(), p.getNombre(), p.getConducta(), p.getEnergia(), p.getEstadoCaso() });
    }

    private void cargarHistorial() {
        int fila = tabla.getSelectedRow();
        if (tabla.getRowCount() == 0) {
            txtHistorial.setText("No hay perros para analizar.");
            return;
        }
        if (fila < 0) {
            txtHistorial.setText("Para ver el historial del animal, seleccione su nombre.");
            return;
        }
        try {
            Perro p = gestorPerros.buscarPorCodigo(codigoSeleccionado());
            StringBuilder sb = new StringBuilder();
            sb.append("Historial de controles de ").append(p.getNombre()).append(" (Código: ").append(p.getCodigo())
                    .append("):\n");
            if (p.getHistorialControles().isEmpty())
                sb.append("  - No hay controles registrados aún.");
            else
                for (String control : p.getHistorialControles())
                    sb.append("  - ").append(control).append("\n");
            txtHistorial.setText(sb.toString());
        } catch (Exception e) {
            txtHistorial.setText("Error al cargar historial: " + e.getMessage());
        }
    }
}

class PanelCatalogo extends JPanel {

    private Sistema sistema;
    private GestorPerros gestorPerros;
    private GestorSolicitudes gestorSolicitudes;
    private Postulante postulante;
    private JTable tabla;
    private DefaultTableModel modelo;
    private JLabel lblMensaje;

    public PanelCatalogo(Sistema sistema, GestorPerros gestorPerros, GestorSolicitudes gestorSolicitudes,
            GestorEvaluaciones gestorEvaluaciones, Postulante postulante) {
        this.sistema = sistema;
        this.gestorPerros = gestorPerros;
        this.gestorSolicitudes = gestorSolicitudes;
        this.postulante = postulante;
        setLayout(new BorderLayout());
        modelo = SwingUtil.modelo(new String[] { "Código", "Nombre", "Edad", "Tamaño", "Salud", "Conducta", "Energía",
                "Niños", "Mascotas", "Estado" });
        tabla = new JTable(modelo);
        SwingUtil.ajustarColumnas(tabla, new int[] { 55, 120, 80, 80, 80, 90, 80, 60, 70, 160 });
        add(SwingUtil.scrollTabla(tabla), BorderLayout.CENTER);
        add(crearPanelControl(), BorderLayout.NORTH);
        cargarTabla();
    }

    private JPanel crearPanelControl() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lblMensaje = SwingUtil.mensaje();
        JButton btnInteres = new JButton("Solicitar adopción");
        btnInteres.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                marcarSolicitud();
            }
        });
        panel.add(btnInteres);
        JLabel lblNota = new JLabel(
                "  * Nota: Solo se permite una opción principal (la primera solicitud). Las demás solicitudes serán registradas automáticamente como opción secundaria.");
        lblNota.setFont(new Font("SansSerif", Font.ITALIC, 11));
        panel.add(lblNota);
        panel.add(lblMensaje);
        return panel;
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        for (Perro p : gestorPerros.listarDisponibles()) {
            if (!p.getEstadoCaso().equalsIgnoreCase("Listo para evaluacion"))
                continue;
            if (postulante.tieneSolicitudDe(p.getCodigo()))
                continue;
            modelo.addRow(new Object[] { p.getCodigo(), p.getNombre(), p.getEdad() + " " + p.getUnidadEdad(),
                    p.getTamano(), p.getSalud(), p.getConducta(), p.getEnergia(), p.isConviveNinos() ? "Sí" : "No",
                    p.isConviveOtrosAnimales() ? "Sí" : "No", p.getEstadoCaso() });
        }
    }

    private void marcarSolicitud() {
        try {
            Perro p = perroSeleccionado();
            gestorSolicitudes.registrarSolicitud(postulante, p, Solicitud.Preferencia.PRINCIPAL);
            SwingUtil.guardar(sistema, lblMensaje);
            SwingUtil.exito(lblMensaje, "Solicitud de adopción registrada.");
            cargarTabla();
        } catch (Exception e) {
            SwingUtil.error(lblMensaje, e.getMessage());
        }
    }

    private Perro perroSeleccionado() throws Exception {
        int fila = tabla.getSelectedRow();
        if (fila < 0)
            throw new Exception("Debe seleccionar un perro del catálogo.");
        int codigo = Integer.parseInt(modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0).toString());
        return gestorPerros.buscarPorCodigo(codigo);
    }
}

class PanelMisSolicitudes extends JPanel {

    private Sistema sistema;
    private GestorSolicitudes gestorSolicitudes;
    private Postulante postulante;
    private JTable tabla;
    private DefaultTableModel modelo;
    private JTextArea txtResultado;
    private JLabel lblMensaje;

    public PanelMisSolicitudes(Sistema sistema, GestorSolicitudes gestorSolicitudes, Postulante postulante) {
        this.sistema = sistema;
        this.gestorSolicitudes = gestorSolicitudes;
        this.postulante = postulante;
        setLayout(new BorderLayout());
        modelo = SwingUtil
                .modelo(new String[] { "Código", "Perro", "Preferencia", "Fecha de Solicitud", "Estado Perro" });
        tabla = new JTable(modelo);
        SwingUtil.ajustarColumnas(tabla, new int[] { 60, 150, 140, 150, 150 });
        tabla.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting())
                    cargarResultadoSolicitud();
            }
        });
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(SwingUtil.scrollTabla(tabla), BorderLayout.CENTER);
        JPanel panelDetalle = SwingUtil.panelConBorde("Detalle del estado de mi solicitud de adopción");
        txtResultado = new JTextArea(4, 50);
        txtResultado.setEditable(false);
        txtResultado.setOpaque(false);
        txtResultado.setBackground(panelDetalle.getBackground());
        txtResultado.setFont(new Font("SansSerif", Font.PLAIN, 12));
        txtResultado.setLineWrap(true);
        txtResultado.setWrapStyleWord(true);
        panelDetalle.add(txtResultado);
        centerPanel.add(panelDetalle, BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRetirar = new JButton("Retirar solicitud");
        lblMensaje = SwingUtil.mensaje();
        btnRetirar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                retirar();
            }
        });
        sur.add(btnRetirar);
        sur.add(lblMensaje);
        add(sur, BorderLayout.SOUTH);
        this.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent e) {
                cargarTabla();
                cargarResultadoSolicitud();
            }

            public void ancestorRemoved(javax.swing.event.AncestorEvent e) {
            }

            public void ancestorMoved(javax.swing.event.AncestorEvent e) {
            }
        });
        cargarTabla();
        cargarResultadoSolicitud();
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        for (Solicitud s : gestorSolicitudes.solicitudesDePostulante(postulante.getCedula())) {
            String preferencia = s.getPreferencia() == Solicitud.Preferencia.PRINCIPAL ? "Opción principal"
                    : "Opción secundaria";
            Evaluacion ev = null;
            for (Evaluacion e : sistema.getEvaluaciones()) {
                if (e.getPostulante().getCedula().equals(postulante.getCedula())
                        && e.getPerro().getCodigo() == s.getPerro().getCodigo()) {
                    ev = e;
                    break;
                }
            }
            String estadoSolicitud = "Pendiente";
            if (ev != null) {
                estadoSolicitud = ev.getDecision();
            }
            modelo.addRow(new Object[] { s.getPerro().getCodigo(), s.getPerro().getNombre(), preferencia,
                    s.getFecha().toString(), estadoSolicitud });
        }
    }

    private void cargarResultadoSolicitud() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            txtResultado.setText("Selecciona una solicitud de la tabla superior para ver su estado actual.");
            return;
        }
        try {
            int modelRow = tabla.convertRowIndexToModel(fila);
            int codigoPerro = Integer.parseInt(modelo.getValueAt(modelRow, 0).toString());
            Evaluacion ev = null;
            for (Evaluacion e : sistema.getEvaluaciones()) {
                if (e.getPostulante().getCedula().equals(postulante.getCedula())
                        && e.getPerro().getCodigo() == codigoPerro) {
                    ev = e;
                    break;
                }
            }
            StringBuilder sb = new StringBuilder();
            if (ev == null) {
                sb.append("ESTADO: RECIBIDA (Pendiente de evaluación de compatibilidad)\n");
                sb.append("DETALLE: El refugio está procesando la compatibilidad inicial con el animal.");
            } else {
                String dec = ev.getDecision();
                sb.append("ESTADO: ").append(dec.toUpperCase()).append("\n");
                if (dec.equalsIgnoreCase("Pendiente")) {
                    sb.append("DETALLE: Compatibilidad preliminar evaluada con puntaje ").append(ev.getPuntaje())
                            .append("/100 (").append(ev.getResultado()).append(").\n");
                    sb.append("MOTIVO SATE: ").append(ev.getRecomendacion()).append("\n");
                    sb.append("ESTADO FINAL: Pendiente de aprobación final por parte del evaluador del refugio.");
                } else if (dec.equalsIgnoreCase("Aprobado")) {
                    sb.append("DETALLE: ¡FELICIDADES! Tu solicitud de adopción ha sido formalmente APROBADA.\n");
                    sb.append("INDICACIÓN: El personal del refugio se contactará contigo a la brevedad.\n");
                    sb.append("OBSERVACIÓN: ").append(ev.getMotivoDecision());
                } else if (dec.equalsIgnoreCase("Rechazado")) {
                    sb.append("DETALLE: Tu solicitud de adopción ha sido RECHAZADA en esta ocasión.\n");
                    sb.append("OBSERVACIÓN: ").append(ev.getMotivoDecision());
                } else {
                    sb.append("DETALLE: Proceso en curso (Requiere paso adicional obligatorio).\n");
                    sb.append("OBSERVACIÓN: ").append(ev.getMotivoDecision())
                            .append(". El evaluador asignado te contactará.");
                }
            }
            txtResultado.setText(sb.toString());
        } catch (Exception ex) {
            txtResultado.setText("Error al cargar detalles de la solicitud: " + ex.getMessage());
        }
    }

    private void retirar() {
        try {
            int fila = tabla.getSelectedRow();
            if (fila < 0)
                throw new Exception("Debe seleccionar una solicitud para retirar.");
            int codigo = Integer.parseInt(modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0).toString());
            gestorSolicitudes.retirarSolicitud(postulante, codigo);
            SwingUtil.guardar(sistema, lblMensaje);
            SwingUtil.exito(lblMensaje, "Solicitud de adopción retirada.");
            cargarTabla();
            cargarResultadoSolicitud();
        } catch (Exception e) {
            SwingUtil.error(lblMensaje, e.getMessage());
        }
    }
}

