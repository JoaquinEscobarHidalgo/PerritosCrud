package cl.mjl.perritos;

import cl.mjl.perritos.config.Database;
import cl.mjl.perritos.dao.PerritoDaoJdbc;
import cl.mjl.perritos.ui.MainFrame;
import cl.mjl.perritos.ui.Theme;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.sql.SQLException;

public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(App::iniciar);
    }

    private static void iniciar() {
        Theme.aplicarGlobal();
        Database database = Database.fromConfig();

        try {
            database.inicializar();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo conectar a PostgreSQL en:\n" + database.getUrl()
                            + "\n\n¿Levantaste la base de datos? En la carpeta del proyecto ejecuta:\n"
                            + "    docker compose up -d\n\nDetalle: " + e.getMessage(),
                    "Sin conexión a la base de datos", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }

        new MainFrame(new PerritoDaoJdbc(database), database.getUrl()).setVisible(true);
    }
}
