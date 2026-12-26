package presentation;

import dao.Donnees;
import dao.Sauvegarde;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import metier.*;

/** Gestion des devoirs et examens des matières de l'enseignant connecté. */
public class PanneauEvaluations extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient Donnees donnees;
    private final transient Sauvegarde sauvegarde;
    private final transient Utilisateur enseignant;
    private final transient List<Evaluation> affichees = new ArrayList<>();

    private final JTextField titre = new JTextField();
    private final JTextField date = new JTextField();
    private final JComboBox<String> type = new JComboBox<>(new String[] {"Devoir", "Examen"});
    private final JComboBox<Periode> periode = new JComboBox<>(Periode.values());
    private final JComboBox<Matiere> matiere = new JComboBox<>();
    private final JComboBox<Classe> classe = new JComboBox<>();

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[] {"Titre", "Type", "Date", "Période", "Matière", "Classe"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable tableau = new JTable(modele);

    public PanneauEvaluations(Donnees donnees, Sauvegarde sauvegarde, Utilisateur enseignant) {
        super(new BorderLayout(10, 10));
        this.donnees = donnees;
        this.sauvegarde = sauvegarde;
        this.enseignant = enseignant;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(Outils.barreRecherche(tableau), BorderLayout.NORTH);
        tableau.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tableau), BorderLayout.CENTER);

        JPanel formulaire = new JPanel(new GridLayout(6, 2, 5, 5));
        formulaire.add(new JLabel("Titre * :"));
        formulaire.add(titre);
        formulaire.add(new JLabel("Type * :"));
        formulaire.add(type);
        formulaire.add(new JLabel("Date (jj/mm/aaaa) * :"));
        formulaire.add(date);
        formulaire.add(new JLabel("Période * :"));
        formulaire.add(periode);
        formulaire.add(new JLabel("Matière * :"));
        formulaire.add(matiere);
        formulaire.add(new JLabel("Classe * :"));
        formulaire.add(classe);

        JPanel boutons = new JPanel();
        ajouterBouton(boutons, "Nouveau", this::vider);
        ajouterBouton(boutons, "Ajouter", this::ajouter);
        ajouterBouton(boutons, "Modifier", this::modifier);
        ajouterBouton(boutons, "Supprimer", this::supprimer);

        JPanel bas = new JPanel(new BorderLayout());
        bas.add(formulaire, BorderLayout.CENTER);
        bas.add(boutons, BorderLayout.SOUTH);
        add(bas, BorderLayout.SOUTH);

        matiere.addActionListener(e -> chargerClasses());
        tableau.getSelectionModel().addListSelectionListener(e -> remplir());
        Outils.aLAffichage(this, this::actualiser);
        actualiser();
    }

    private void ajouterBouton(JPanel panneau, String texte, Runnable action) {
        JButton bouton = new JButton(texte);
        bouton.addActionListener(e -> action.run());
        panneau.add(bouton);
    }

    private boolean estAMoi(Matiere m) {
        return m.getEnseignant().getId() == enseignant.getId();
    }

    private void actualiser() {
        matiere.removeAllItems();
        donnees.getMatieres().stream().filter(this::estAMoi).forEach(matiere::addItem);
        chargerClasses();
        affichees.clear();
        modele.setRowCount(0);
        for (Evaluation e : donnees.getEvaluations()) {
            if (estAMoi(e.getMatiere())) {
                affichees.add(e);
                modele.addRow(new Object[] {e.getTitre(), e instanceof Devoir ? "Devoir" : "Examen",
                        e.getDate().format(Outils.DATE), e.getPeriode(), e.getMatiere(), e.getClasse()});
            }
        }
        vider();
    }

    /** Seules les classes qui suivent la matière sont proposées. */
    private void chargerClasses() {
        classe.removeAllItems();
        Matiere m = (Matiere) matiere.getSelectedItem();
        donnees.getClasses().stream().filter(c -> c.getMatieres().contains(m)).forEach(classe::addItem);
    }

    private Evaluation selection() {
        int ligne = tableau.getSelectedRow();
        return ligne < 0 ? null : affichees.get(tableau.convertRowIndexToModel(ligne));
    }

    private void remplir() {
        Evaluation e = selection();
        if (e == null) {
            return;
        }
        titre.setText(e.getTitre());
        type.setSelectedIndex(e instanceof Devoir ? 0 : 1);
        date.setText(e.getDate().format(Outils.DATE));
        periode.setSelectedItem(e.getPeriode());
        matiere.setSelectedItem(e.getMatiere());
        classe.setSelectedItem(e.getClasse());
        // type, matière et classe ne changent pas après la création
        type.setEnabled(false);
        matiere.setEnabled(false);
        classe.setEnabled(false);
    }

    private void vider() {
        tableau.clearSelection();
        titre.setText("");
        date.setText("");
        type.setEnabled(true);
        matiere.setEnabled(true);
        classe.setEnabled(true);
    }

    private LocalDate verifier() {
        if (titre.getText().trim().isEmpty() || date.getText().trim().isEmpty()
                || matiere.getSelectedItem() == null || classe.getSelectedItem() == null) {
            erreur("Tous les champs sont obligatoires.\n"
                    + "Si la liste Classe est vide, aucune classe ne suit cette matière.");
            return null;
        }
        try {
            return LocalDate.parse(date.getText().trim(), Outils.DATE);
        } catch (DateTimeParseException ex) {
            erreur("Date invalide. Exemple attendu : 15/12/2026.");
            return null;
        }
    }

    private void ajouter() {
        if (selection() != null) {
            erreur("Cliquez d'abord sur Nouveau.");
            return;
        }
        LocalDate jour = verifier();
        if (jour == null) {
            return;
        }
        int id = donnees.getEvaluations().stream().mapToInt(Evaluation::getId).max().orElse(0) + 1;
        String nom = titre.getText().trim();
        Periode p = (Periode) periode.getSelectedItem();
        Matiere m = (Matiere) matiere.getSelectedItem();
        Classe c = (Classe) classe.getSelectedItem();
        donnees.getEvaluations().add(type.getSelectedIndex() == 0
                ? new Devoir(id, nom, jour, p, m, c)
                : new Examen(id, nom, jour, p, m, c));
        enregistrer();
    }

    private void modifier() {
        Evaluation e = selection();
        if (e == null) {
            erreur("Sélectionnez d'abord une évaluation.");
            return;
        }
        LocalDate jour = verifier();
        if (jour == null) {
            return;
        }
        e.setTitre(titre.getText().trim());
        e.setDate(jour);
        e.setPeriode((Periode) periode.getSelectedItem());
        enregistrer();
    }

    private void supprimer() {
        Evaluation e = selection();
        if (e == null) {
            erreur("Sélectionnez d'abord une évaluation.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Supprimer " + e.getTitre() + " et ses notes ?",
                "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            donnees.getNotes().removeIf(n -> n.getEvaluation().getId() == e.getId());
            donnees.getEvaluations().remove(e);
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
        JOptionPane.showMessageDialog(this, message, "Évaluations", JOptionPane.ERROR_MESSAGE);
    }
}
