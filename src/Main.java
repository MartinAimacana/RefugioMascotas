import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import interfaz.VentanaLogin;
import negocio.DatosIniciales;
import negocio.Sistema;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                    
                }

                Sistema sistema = new Sistema();
                DatosIniciales.cargar(sistema);

                VentanaLogin login = new VentanaLogin(sistema);
                login.setVisible(true);
            }
        });
    }
}
