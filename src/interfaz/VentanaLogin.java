package interfaz;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import excepciones.*;
import modelo.*;
import negocio.*;

public class VentanaLogin extends JFrame {

    private Sistema sistema;
    private GestorUsuarios gestorUsuarios;
    private GestorPostulantes gestorPostulantes;

    private JTextField txtUsuario;
    private JPasswordField txtClave;
    private JLabel lblMensaje;

    public VentanaLogin(Sistema sistema) {
        this.sistema = sistema;
        this.gestorUsuarios = new GestorUsuarios(sistema);
        this.gestorPostulantes = new GestorPostulantes(sistema, gestorUsuarios);

        setTitle("Refugio de Mascotas - Acceso");
        setSize(520, 440);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setContentPane(crearPanelLogin());
    }

    private JPanel crearPanelLogin() {
        JPanel principal = new JPanel(new BorderLayout());
        principal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel("Sistema de Adopcion Responsable", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        principal.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        txtUsuario = new JTextField(20);
        txtClave = new JPasswordField(20);
        lblMensaje = SwingUtil.mensaje();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblUser = new JLabel("Usuario:");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 14));
        form.add(lblUser, gbc);

        gbc.gridx = 1;
        form.add(txtUsuario, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblPass = new JLabel("Contrasena:");
        lblPass.setFont(new Font("SansSerif", Font.BOLD, 14));
        form.add(lblPass, gbc);

        gbc.gridx = 1;
        form.add(txtClave, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        form.add(lblMensaje, gbc);

        JButton btnIngresar = new JButton("Iniciar sesion");
        JButton btnRegistro = new JButton("Registrarse como postulante");
        JButton btnRecuperar = new JButton("Olvide mi contrasena");

        Font btnFont = new Font("SansSerif", Font.BOLD, 13);
        btnIngresar.setFont(btnFont);
        btnRegistro.setFont(btnFont);
        btnRecuperar.setFont(btnFont);

        btnIngresar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { iniciarSesion(); }
        });
        btnRegistro.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { abrirRegistroPostulante(); }
        });
        btnRecuperar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { abrirRecuperarContrasena(); }
        });
        txtClave.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { iniciarSesion(); }
        });

        JPanel botones = new JPanel(new GridLayout(3, 1, 8, 8));
        botones.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        botones.add(btnIngresar);
        botones.add(btnRegistro);
        botones.add(btnRecuperar);

        principal.add(form, BorderLayout.CENTER);
        principal.add(botones, BorderLayout.SOUTH);
        return principal;
    }

    private void iniciarSesion() {
        try {
            String usuario = SwingUtil.texto(txtUsuario);
            String clave = new String(txtClave.getPassword());
            Usuario u = gestorUsuarios.iniciarSesion(usuario, clave);
            VentanaPrincipal principal = new VentanaPrincipal(sistema, u);
            principal.setVisible(true);
            dispose();
        } catch (AutenticacionException e) {
            SwingUtil.error(lblMensaje, e.getMessage());
        }
    }

    private void abrirRegistroPostulante() {
        FormularioRegistroPostulante dialog = new FormularioRegistroPostulante(this, sistema, gestorPostulantes);
        dialog.setVisible(true);
    }

    private void abrirRecuperarContrasena() {
        JDialog dlg1 = new JDialog(this, "Recuperar contrasena - paso 1", true);
        dlg1.setSize(380, 180);
        dlg1.setLocationRelativeTo(this);
        dlg1.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JTextField txtUserRec = new JTextField(15);
        JLabel lIcono = new JLabel(UIManager.getIcon("OptionPane.questionIcon"));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridheight = 2;
        dlg1.add(lIcono, gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.gridheight = 1;
        JLabel lblUserLabel = new JLabel("Usuario:");
        lblUserLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        dlg1.add(lblUserLabel, gbc);

        gbc.gridx = 2;
        dlg1.add(txtUserRec, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        JPanel pBotones = new JPanel(new FlowLayout());
        JButton btnOk = new JButton("OK");
        JButton btnCancel = new JButton("Cancel");
        btnOk.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCancel.setFont(new Font("SansSerif", Font.BOLD, 12));

        btnOk.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String username = SwingUtil.texto(txtUserRec);
                    Usuario u = gestorUsuarios.buscarUsuarioPorLoginObligatorio(username);
                    
                    if (!(u instanceof Administrador) && !(u instanceof Postulante)) {
                        JOptionPane.showMessageDialog(dlg1, "Pregunte al admin por su contraseña.", "Recuperación no permitida", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    
                    dlg1.dispose();
                    abrirRecuperarContrasenaPaso2(u);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg1, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnCancel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { dlg1.dispose(); }
        });

        pBotones.add(btnOk);
        pBotones.add(btnCancel);
        dlg1.add(pBotones, gbc);

        dlg1.setVisible(true);
    }

    private void abrirRecuperarContrasenaPaso2(Usuario u) {
        JDialog dlg2 = new JDialog(this, "Recuperar contrasena - paso 2", true);
        dlg2.setSize(440, 240);
        dlg2.setLocationRelativeTo(this);
        dlg2.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JTextField txtRespuesta = new JTextField(15);
        JPasswordField txtNuevaClave = new JPasswordField(15);

        Font fontBold = new Font("SansSerif", Font.BOLD, 13);

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lPreg = new JLabel("Pregunta de seguridad:"); lPreg.setFont(fontBold);
        dlg2.add(lPreg, gbc);
        gbc.gridx = 1;
        JLabel lPreguntaTexto = new JLabel(u.getPreguntaSeguridad());
        lPreguntaTexto.setFont(new Font("SansSerif", Font.PLAIN, 13));
        dlg2.add(lPreguntaTexto, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lResp = new JLabel("Respuesta:"); lResp.setFont(fontBold);
        dlg2.add(lResp, gbc);
        gbc.gridx = 1;
        dlg2.add(txtRespuesta, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lClave = new JLabel("Nueva contrasena:"); lClave.setFont(fontBold);
        dlg2.add(lClave, gbc);
        gbc.gridx = 1;
        dlg2.add(txtNuevaClave, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        JPanel pBotones = new JPanel(new FlowLayout());
        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");
        btnGuardar.setFont(fontBold);
        btnCancelar.setFont(fontBold);

        btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String resp = SwingUtil.texto(txtRespuesta);
                    String nuevaClave = new String(txtNuevaClave.getPassword());

                    gestorUsuarios.recuperarClave(u.getUsuario(), resp, nuevaClave);
                    SwingUtil.guardar(sistema, lblMensaje);
                    JOptionPane.showMessageDialog(dlg2, "Contraseña actualizada con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    dlg2.dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg2, ex.getMessage(), "Error al actualizar", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { dlg2.dispose(); }
        });

        pBotones.add(btnGuardar);
        pBotones.add(btnCancelar);
        dlg2.add(pBotones, gbc);

        dlg2.setVisible(true);
    }
}




class FormularioRegistroPostulante extends JDialog {

    private Sistema sistema;
    private GestorPostulantes gestorPostulantes;

    private JTextField txtCedula;
    private JTextField txtNombre;
    private JComboBox<String> cboVivienda;
    private JComboBox<String> cboTiempo;
    private JComboBox<String> cboExperiencia;
    private JCheckBox chkNinos;
    private JCheckBox chkMascotas;
    private JTextArea txtMotivo;
    private JTextField txtUsuario;
    private JPasswordField txtClave;
    private JTextField txtPregunta;
    private JTextField txtRespuesta;
    private JLabel lblMensaje;

    public FormularioRegistroPostulante(Frame owner, Sistema sistema, GestorPostulantes gestorPostulantes) {
        super(owner, "Registro de postulante", true);
        this.sistema = sistema;
        this.gestorPostulantes = gestorPostulantes;
        setSize(620, 680);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JLabel titulo = new JLabel("Registro de postulante", SwingConstants.CENTER);
        titulo.setFont(SwingUtil.FUENTE_TITULO);
        add(titulo, BorderLayout.NORTH);

        JPanel form = SwingUtil.panelConBorde("Datos del interesado");
        txtCedula = new JTextField(20);
        txtNombre = new JTextField(20);
        cboVivienda = new JComboBox<String>(new String[]{"Casa", "Departamento", "Finca", "Otro"});
        cboTiempo = new JComboBox<String>(new String[]{"Bajo", "Medio", "Alto"});
        cboExperiencia = new JComboBox<String>(new String[]{"Ninguna", "Media", "Alta"});
        chkNinos = new JCheckBox("Convive con niños");
        chkMascotas = new JCheckBox("Tiene otras mascotas");
        txtMotivo = new JTextArea(3, 20);
        txtUsuario = new JTextField(20);
        txtClave = new JPasswordField(20);
        txtPregunta = new JTextField(20);
        txtRespuesta = new JTextField(20);
        lblMensaje = SwingUtil.mensaje();

        int y = 0;
        SwingUtil.agregar(form, SwingUtil.etiqueta("Cédula ecuatoriana:"), 0, y, 1);
        SwingUtil.agregar(form, txtCedula, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Nombre completo:"), 0, y, 1);
        SwingUtil.agregar(form, txtNombre, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Tipo de vivienda:"), 0, y, 1);
        SwingUtil.agregar(form, cboVivienda, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Tiempo disponible:"), 0, y, 1);
        SwingUtil.agregar(form, cboTiempo, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Experiencia con mascotas:"), 0, y, 1);
        SwingUtil.agregar(form, cboExperiencia, 1, y++, 1);
        SwingUtil.agregar(form, chkNinos, 0, y, 1);
        SwingUtil.agregar(form, chkMascotas, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Motivo de adopción:"), 0, y, 1);
        SwingUtil.agregar(form, new JScrollPane(txtMotivo), 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Usuario:"), 0, y, 1);
        SwingUtil.agregar(form, txtUsuario, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Contraseña:"), 0, y, 1);
        SwingUtil.agregar(form, txtClave, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Mínimo 8 caracteres, un número y un signo especial."), 0, y++, 2);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Pregunta de seguridad:"), 0, y, 1);
        SwingUtil.agregar(form, txtPregunta, 1, y++, 1);
        SwingUtil.agregar(form, SwingUtil.etiqueta("Respuesta de seguridad:"), 0, y, 1);
        SwingUtil.agregar(form, txtRespuesta, 1, y++, 1);
        SwingUtil.agregar(form, lblMensaje, 0, y++, 2);

        JButton btnRegistrar = new JButton("Registrar");
        JButton btnCancelar = new JButton("Cancelar");

        btnRegistrar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { registrar(); }
        });
        btnCancelar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { dispose(); }
        });

        JPanel botones = new JPanel();
        botones.add(btnRegistrar);
        botones.add(btnCancelar);

        add(form, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
    }

    private void registrar() {
        try {
            gestorPostulantes.registrarPostulante(
                    SwingUtil.texto(txtCedula),
                    SwingUtil.texto(txtNombre),
                    SwingUtil.valorCombo(cboVivienda),
                    SwingUtil.valorCombo(cboTiempo),
                    SwingUtil.valorCombo(cboExperiencia),
                    chkNinos.isSelected(),
                    chkMascotas.isSelected(),
                    SwingUtil.texto(txtMotivo),
                    SwingUtil.texto(txtUsuario),
                    new String(txtClave.getPassword()),
                    SwingUtil.texto(txtPregunta),
                    SwingUtil.texto(txtRespuesta)
            );
            SwingUtil.guardar(sistema, lblMensaje);
            SwingUtil.exito(lblMensaje, "Registro correcto. Ya puede iniciar sesión.");
        } catch (Exception e) {
            SwingUtil.error(lblMensaje, e.getMessage());
        }
    }
}
