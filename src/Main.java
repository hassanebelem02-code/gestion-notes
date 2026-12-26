import dao.Donnees;
import dao.Sauvegarde;
import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import presentation.FenetreConnexion;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Sauvegarde sauvegarde = new Sauvegarde();
                Donnees donnees = sauvegarde.charger();
                new FenetreConnexion(donnees, sauvegarde).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Impossible de charger les données : " + e.getMessage());
            }
        });
    }
}
