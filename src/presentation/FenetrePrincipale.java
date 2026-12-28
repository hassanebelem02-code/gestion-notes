package presentation;

import dao.Donnees;
import dao.Sauvegarde;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridLayout;
import javax.swing.*;
import metier.Administrateur;
import metier.Utilisateur;

/** Écran principal avec la barre de navigation. */
public class FenetrePrincipale extends JFrame {
    private static final long serialVersionUID = 1L;

    private final CardLayout cartes = new CardLayout();
    private final JPanel contenu = new JPanel(cartes);

    public FenetrePrincipale(Donnees donnees, Sauvegarde sauvegarde, Utilisateur utilisateur) {
        super("Gestion des notes - " + utilisateur.getRole());

        // chaque rôle ne voit que ses fonctionnalités
        String[] pages = utilisateur instanceof Administrateur
                ? new String[] {"Étudiants", "Classes et matières", "Relevés", "Classement", "Statistiques"}
                : new String[] {"Évaluations", "Notes"};

        JPanel menu = new JPanel(new GridLayout(10, 1, 0, 8));
        menu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // seul l'administrateur principal crée et gère les comptes
        if (donnees.estAdministrateurPrincipal(utilisateur)) {
            pages = java.util.Arrays.copyOf(pages, pages.length + 1);
            pages[pages.length - 1] = "Comptes";
            setTitle("Gestion des notes - Administrateur principal");
        }

        String accueil = "Bienvenue " + utilisateur.getPrenom() + " " + utilisateur.getNom();
        contenu.add(new JLabel(accueil, SwingConstants.CENTER), "Accueil");

        for (String page : pages) {
            contenu.add(creerEcran(page, donnees, sauvegarde, utilisateur), page);
            JButton bouton = new JButton(page);
            bouton.addActionListener(e -> cartes.show(contenu, page));
            menu.add(bouton);
        }

        JButton deconnexion = new JButton("Se déconnecter");
        deconnexion.addActionListener(e -> {
            new FenetreConnexion(donnees, sauvegarde).setVisible(true);
            dispose();
        });
        menu.add(deconnexion);

        add(menu, BorderLayout.WEST);
        add(contenu, BorderLayout.CENTER);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 550);
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH); // s'ouvre en plein écran
    }

    private JComponent creerEcran(String page, Donnees donnees, Sauvegarde sauvegarde, Utilisateur utilisateur) {
        switch (page) {
            case "Étudiants":
                return new PanneauEtudiants(donnees, sauvegarde);
            case "Classes et matières":
                return new PanneauClasses(donnees, sauvegarde);
            case "Évaluations":
                return new PanneauEvaluations(donnees, sauvegarde, utilisateur);
            case "Notes":
                return new PanneauNotes(donnees, sauvegarde, utilisateur);
            case "Relevés":
                return new PanneauReleves(donnees);
            case "Classement":
                return new PanneauClassement(donnees);
            case "Statistiques":
                return new PanneauStatistiques(donnees);
            case "Comptes":
                return new PanneauComptes(donnees, sauvegarde, utilisateur);
            default:
                return new JLabel(page + " : écran à construire", SwingConstants.CENTER);
        }
    }
}
