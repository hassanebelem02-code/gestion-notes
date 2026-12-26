package presentation;

import dao.Donnees;
import dao.Sauvegarde;
import java.awt.BorderLayout;
import java.awt.Component;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import metier.*;

/** Saisie, consultation et modification des notes d'une évaluation. */
public class PanneauNotes extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient Donnees donnees;
    private final transient Sauvegarde sauvegarde;
    private final transient Utilisateur enseignant;
    private final transient List<Etudiant> affiches = new ArrayList<>();

    private final JComboBox<Evaluation> evaluations = new JComboBox<>();
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[] {"Matricule", "Nom", "Prénom", "Note / 20"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return colonne == 3;
        }
    };
    private final JTable tableau = new JTable(modele);

    public PanneauNotes(Donnees donnees, Sauvegarde sauvegarde, Utilisateur enseignant) {
        super(new BorderLayout(10, 10));
        this.donnees = donnees;
        this.sauvegarde = sauvegarde;
        this.enseignant = enseignant;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        evaluations.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> liste, Object valeur, int index,
                    boolean choisi, boolean focus) {
                super.getListCellRendererComponent(liste, valeur, index, choisi, focus);
                if (valeur instanceof Evaluation) {
                    Evaluation e = (Evaluation) valeur;
                    setText(e.getTitre() + " | " + e.getMatiere() + " | " + e.getClasse()
                            + " | " + e.getPeriode());
                }
                return this;
            }
        });

        JPanel haut = new JPanel(new BorderLayout());
        JPanel choix = new JPanel();
        choix.add(new JLabel("Évaluation :"));
        choix.add(evaluations);
        haut.add(choix, BorderLayout.NORTH);
        haut.add(Outils.barreRecherche(tableau), BorderLayout.SOUTH);
        add(haut, BorderLayout.NORTH);

        // la saisie est validée même si on clique directement sur Enregistrer
        tableau.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        tableau.setRowHeight(24);
        add(new JScrollPane(tableau), BorderLayout.CENTER);

        JButton bouton = new JButton("Enregistrer les notes");
        bouton.addActionListener(e -> enregistrer());
        JPanel bas = new JPanel();
        bas.add(bouton);
        add(bas, BorderLayout.SOUTH);

        evaluations.addActionListener(e -> afficherNotes());
        Outils.aLAffichage(this, this::actualiser);
        actualiser();
    }

    private void actualiser() {
        evaluations.removeAllItems();
        for (Evaluation e : donnees.getEvaluations()) {
            if (e.getMatiere().getEnseignant().getId() == enseignant.getId()) {
                evaluations.addItem(e);
            }
        }
        afficherNotes();
    }

    private void afficherNotes() {
        if (tableau.isEditing()) {
            tableau.getCellEditor().cancelCellEditing();
        }
        affiches.clear();
        modele.setRowCount(0);
        Evaluation evaluation = (Evaluation) evaluations.getSelectedItem();
        if (evaluation == null) {
            return;
        }
        for (Etudiant etudiant : evaluation.getClasse().getEtudiants()) {
            String valeur = "";
            for (Note note : donnees.getNotes()) {
                if (note.getEtudiant().getMatricule().equals(etudiant.getMatricule())
                        && note.getEvaluation().getId() == evaluation.getId()) {
                    valeur = String.valueOf(note.getValeur());
                }
            }
            affiches.add(etudiant);
            modele.addRow(new Object[] {etudiant.getMatricule(), etudiant.getNom(),
                    etudiant.getPrenom(), valeur});
        }
    }

    private void enregistrer() {
        if (tableau.isEditing()) {
            tableau.getCellEditor().stopCellEditing();
        }
        Evaluation evaluation = (Evaluation) evaluations.getSelectedItem();
        if (evaluation == null || affiches.isEmpty()) {
            message("Aucune note à enregistrer.", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // on vérifie tout avant d'enregistrer : en cas d'erreur, rien ne change
        Double[] valeurs = new Double[affiches.size()];
        for (int i = 0; i < valeurs.length; i++) {
            String texte = String.valueOf(modele.getValueAt(i, 3)).trim().replace(',', '.');
            if (texte.isEmpty()) {
                continue;
            }
            if (!texte.matches("\\d{1,2}(\\.\\d{1,2})?") || Double.parseDouble(texte) > 20) {
                message("Note invalide pour " + affiches.get(i).getNomComplet()
                        + " : entrez un nombre entre 0 et 20.", JOptionPane.ERROR_MESSAGE);
                return;
            }
            valeurs[i] = Double.valueOf(texte);
        }
        for (int i = 0; i < valeurs.length; i++) {
            Etudiant etudiant = affiches.get(i);
            if (valeurs[i] == null) {
                // champ vidé : la note est retirée
                donnees.getNotes().removeIf(n -> n.getEvaluation().getId() == evaluation.getId()
                        && n.getEtudiant().getMatricule().equals(etudiant.getMatricule()));
            } else {
                donnees.enregistrerNote(etudiant, evaluation, valeurs[i]);
            }
        }
        try {
            sauvegarde.enregistrer(donnees);
            message("Notes enregistrées.", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            message("Impossible d'enregistrer : " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
        afficherNotes();
    }

    private void message(String texte, int genre) {
        JOptionPane.showMessageDialog(this, texte, "Notes", genre);
    }
}
