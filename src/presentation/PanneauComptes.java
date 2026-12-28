package presentation;

import dao.Donnees;
import dao.Sauvegarde;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import metier.*;

/** Comptes des enseignants et des agents, réservés à l'administrateur principal. */
public class PanneauComptes extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient Donnees donnees;
    private final transient Sauvegarde sauvegarde;
    private final transient Utilisateur connecte;
    private final transient List<Utilisateur> affiches = new ArrayList<>();

    private final JComboBox<String> role = new JComboBox<>(new String[] {"Enseignant", "Agent de scolarité"});
    private final JTextField nom = new JTextField();
    private final JTextField prenom = new JTextField();
    private final JTextField identifiant = new JTextField();
    private final JPasswordField motDePasse = new JPasswordField();

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[] {"Rôle", "Nom", "Prénom", "Identifiant"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable tableau = new JTable(modele);

    public PanneauComptes(Donnees donnees, Sauvegarde sauvegarde, Utilisateur connecte) {
        super(new BorderLayout(10, 10));
        this.donnees = donnees;
        this.sauvegarde = sauvegarde;
        this.connecte = connecte;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(Outils.barreRecherche(tableau), BorderLayout.NORTH);
        tableau.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tableau), BorderLayout.CENTER);

        JPanel formulaire = new JPanel(new GridLayout(5, 2, 5, 5));
        formulaire.add(new JLabel("Rôle * :"));
        formulaire.add(role);
        formulaire.add(new JLabel("Nom * :"));
        formulaire.add(nom);
        formulaire.add(new JLabel("Prénom * :"));
        formulaire.add(prenom);
        formulaire.add(new JLabel("Identifiant * :"));
        formulaire.add(identifiant);
        formulaire.add(new JLabel("Mot de passe (6 caractères minimum) :"));
        formulaire.add(motDePasse);

        JPanel boutons = new JPanel();
        ajouterBouton(boutons, "Nouveau", this::vider);
        ajouterBouton(boutons, "Ajouter", this::ajouter);
        ajouterBouton(boutons, "Modifier", this::modifier);
        ajouterBouton(boutons, "Supprimer", this::supprimer);

        JPanel bas = new JPanel(new BorderLayout());
        bas.add(formulaire, BorderLayout.CENTER);
        bas.add(boutons, BorderLayout.SOUTH);
        add(bas, BorderLayout.SOUTH);

        tableau.getSelectionModel().addListSelectionListener(e -> remplir());
        Outils.aLAffichage(this, this::actualiser);
        actualiser();
    }

    private void ajouterBouton(JPanel panneau, String texte, Runnable action) {
        JButton bouton = new JButton(texte);
        bouton.addActionListener(e -> action.run());
        panneau.add(bouton);
    }

    private void actualiser() {
        affiches.clear();
        modele.setRowCount(0);
        for (Utilisateur u : donnees.getUtilisateurs()) {
            affiches.add(u);
            modele.addRow(new Object[] {libelle(u), u.getNom(), u.getPrenom(), u.getLogin()});
        }
        vider();
    }

    private String libelle(Utilisateur u) {
        if (u instanceof Enseignant) {
            return "Enseignant";
        }
        return donnees.estAdministrateurPrincipal(u) ? "Administrateur principal" : "Agent de scolarité";
    }

    private Utilisateur selection() {
        int ligne = tableau.getSelectedRow();
        return ligne < 0 ? null : affiches.get(tableau.convertRowIndexToModel(ligne));
    }

    private void remplir() {
        Utilisateur u = selection();
        if (u == null) {
            return;
        }
        role.setSelectedIndex(u instanceof Enseignant ? 0 : 1);
        role.setEnabled(false); // le rôle ne change pas
        nom.setText(u.getNom());
        prenom.setText(u.getPrenom());
        identifiant.setText(u.getLogin());
        motDePasse.setText(""); // vide : le mot de passe est conservé
    }

    private void vider() {
        tableau.clearSelection();
        role.setEnabled(true);
        nom.setText("");
        prenom.setText("");
        identifiant.setText("");
        motDePasse.setText("");
    }

    /** Vérifie les champs communs ; "sauf" est le compte en cours de modification. */
    private boolean valide(Utilisateur sauf, String mdp, boolean mdpObligatoire) {
        String login = identifiant.getText().trim();
        if (nom.getText().trim().isEmpty() || prenom.getText().trim().isEmpty() || login.isEmpty()
                || (mdpObligatoire && mdp.isEmpty())) {
            erreur("Tous les champs sont obligatoires.");
            return false;
        }
        if (!mdp.isEmpty() && mdp.length() < 6) {
            erreur("Le mot de passe doit contenir au moins 6 caractères.");
            return false;
        }
        for (Utilisateur u : donnees.getUtilisateurs()) {
            if (u != sauf && u.getLogin().equalsIgnoreCase(login)) {
                erreur("Cet identifiant est déjà utilisé.");
                return false;
            }
        }
        return true;
    }

    private void ajouter() {
        if (selection() != null) {
            erreur("Cliquez d'abord sur Nouveau.");
            return;
        }
        String mdp = new String(motDePasse.getPassword());
        if (!valide(null, mdp, true)) {
            return;
        }
        int id = donnees.getUtilisateurs().stream().mapToInt(Utilisateur::getId).max().orElse(0) + 1;
        String n = nom.getText().trim();
        String p = prenom.getText().trim();
        String login = identifiant.getText().trim();
        donnees.getUtilisateurs().add(role.getSelectedIndex() == 0
                ? new Enseignant(id, n, p, login, mdp)
                : new Administrateur(id, n, p, login, mdp));
        enregistrer();
    }

    private void modifier() {
        Utilisateur u = selection();
        if (u == null) {
            erreur("Sélectionnez d'abord un compte.");
            return;
        }
        String mdp = new String(motDePasse.getPassword());
        if (!valide(u, mdp, false)) {
            return;
        }
        u.setNom(nom.getText().trim());
        u.setPrenom(prenom.getText().trim());
        u.setLogin(identifiant.getText().trim());
        if (!mdp.isEmpty()) {
            u.changerMotDePasse(mdp);
        }
        enregistrer();
    }

    private void supprimer() {
        Utilisateur u = selection();
        if (u == null) {
            erreur("Sélectionnez d'abord un compte.");
        } else if (u.getId() == connecte.getId()) {
            erreur("Vous ne pouvez pas supprimer votre propre compte.");
        } else if (donnees.getMatieres().stream().anyMatch(m -> m.getEnseignant().getId() == u.getId())) {
            erreur("Cet enseignant a des matières. Confiez-les d'abord à un autre enseignant.");
        } else if (JOptionPane.showConfirmDialog(this, "Supprimer le compte " + u.getLogin() + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            donnees.getUtilisateurs().remove(u);
            enregistrer();
        }
    }

    private void enregistrer() {
        try {
            sauvegarde.enregistrer(donnees);
        } catch (IOException ex) {
            erreur("Impossible d'enregistrer : " + ex.getMessage());
        }
        actualiser();
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Comptes", JOptionPane.ERROR_MESSAGE);
    }
}
