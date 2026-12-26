package presentation;

import dao.Donnees;
import dao.Sauvegarde;
import java.awt.GridLayout;
import javax.swing.*;
import metier.Utilisateur;

/** Écran d'authentification. */
public class FenetreConnexion extends JFrame {
    private static final long serialVersionUID = 1L;

    private final transient Donnees donnees;
    private final transient Sauvegarde sauvegarde;
    private final JTextField champLogin = new JTextField(15);
    private final JPasswordField champMotDePasse = new JPasswordField(15);

    public FenetreConnexion(Donnees donnees, Sauvegarde sauvegarde) {
        super("Gestion des notes - Connexion");
        this.donnees = donnees;
        this.sauvegarde = sauvegarde;

        JButton bouton = new JButton("Se connecter");
        bouton.addActionListener(e -> connecter());

        JPanel panneau = new JPanel(new GridLayout(3, 2, 10, 10));
        panneau.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panneau.add(new JLabel("Identifiant :"));
        panneau.add(champLogin);
        panneau.add(new JLabel("Mot de passe :"));
        panneau.add(champMotDePasse);
        panneau.add(new JLabel());
        panneau.add(bouton);

        add(panneau);
        getRootPane().setDefaultButton(bouton); // la touche Entrée valide
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setSize(420, getHeight()); // assez large pour le titre
        setLocationRelativeTo(null);
    }

    private void connecter() {
        String login = champLogin.getText().trim();
        String motDePasse = new String(champMotDePasse.getPassword());
        if (login.isEmpty() || motDePasse.isEmpty()) {
            erreur("Veuillez remplir les deux champs.");
            return;
        }
        Utilisateur utilisateur = donnees.authentifier(login, motDePasse);
        if (utilisateur == null) {
            erreur("Identifiant ou mot de passe incorrect.");
            champMotDePasse.setText("");
            return;
        }
        new FenetrePrincipale(donnees, sauvegarde, utilisateur).setVisible(true);
        dispose();
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Connexion", JOptionPane.ERROR_MESSAGE);
    }
}
