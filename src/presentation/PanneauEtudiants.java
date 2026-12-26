package presentation;

import dao.Donnees;
import dao.Sauvegarde;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import metier.Classe;
import metier.Etudiant;

/** Gestion des étudiants : liste, recherche, ajout, modification, suppression. */
public class PanneauEtudiants extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMAT_DATE =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final transient Donnees donnees;
    private final transient Sauvegarde sauvegarde;
    private final transient List<Etudiant> affiches = new ArrayList<>();

    private final JTextField champRecherche = new JTextField(20);
    private final JTextField champMatricule = new JTextField();
    private final JTextField champNom = new JTextField();
    private final JTextField champPrenom = new JTextField();
    private final JTextField champDate = new JTextField();
    private final JComboBox<Classe> listeClasses = new JComboBox<>();

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[] {"Matricule", "Nom", "Prénom", "Né(e) le", "Classe"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable tableau = new JTable(modele);

    public PanneauEtudiants(Donnees donnees, Sauvegarde sauvegarde) {
        super(new BorderLayout(10, 10));
        this.donnees = donnees;
        this.sauvegarde = sauvegarde;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel recherche = new JPanel();
        recherche.add(new JLabel("Rechercher :"));
        recherche.add(champRecherche);
        add(recherche, BorderLayout.NORTH);

        tableau.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tableau), BorderLayout.CENTER);

        JPanel formulaire = new JPanel(new GridLayout(5, 2, 5, 5));
        formulaire.add(new JLabel("Matricule * :"));
        formulaire.add(champMatricule);
        formulaire.add(new JLabel("Nom * :"));
        formulaire.add(champNom);
        formulaire.add(new JLabel("Prénom * :"));
        formulaire.add(champPrenom);
        formulaire.add(new JLabel("Date de naissance (jj/mm/aaaa) * :"));
        formulaire.add(champDate);
        formulaire.add(new JLabel("Classe * :"));
        formulaire.add(listeClasses);
        donnees.getClasses().forEach(listeClasses::addItem);
        // recharge les classes à chaque affichage de l'écran
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                listeClasses.removeAllItems();
                donnees.getClasses().forEach(listeClasses::addItem);
                viderFormulaire();
                actualiser();
            }
        });

        JButton nouveau = new JButton("Nouveau");
        JButton ajouter = new JButton("Ajouter");
        JButton modifier = new JButton("Modifier");
        JButton supprimer = new JButton("Supprimer");
        nouveau.addActionListener(e -> viderFormulaire());
        ajouter.addActionListener(e -> ajouter());
        modifier.addActionListener(e -> modifier());
        supprimer.addActionListener(e -> supprimer());

        JPanel boutons = new JPanel();
        boutons.add(nouveau);
        boutons.add(ajouter);
        boutons.add(modifier);
        boutons.add(supprimer);

        JPanel bas = new JPanel(new BorderLayout());
        bas.add(formulaire, BorderLayout.CENTER);
        bas.add(boutons, BorderLayout.SOUTH);
        add(bas, BorderLayout.SOUTH);

        tableau.getSelectionModel().addListSelectionListener(e -> remplirFormulaire());
        champRecherche.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { actualiser(); }

            @Override
            public void removeUpdate(DocumentEvent e) { actualiser(); }

            @Override
            public void changedUpdate(DocumentEvent e) { actualiser(); }
        });
        actualiser();
    }

    private void actualiser() {
        String filtre = champRecherche.getText().trim().toLowerCase();
        affiches.clear();
        modele.setRowCount(0);
        for (Etudiant e : donnees.getEtudiants()) {
            String texte = (e.getMatricule() + " " + e.getNom() + " " + e.getPrenom()).toLowerCase();
            if (texte.contains(filtre)) {
                affiches.add(e);
                modele.addRow(new Object[] {e.getMatricule(), e.getNom(), e.getPrenom(),
                        e.getDateNaissance().format(FORMAT_DATE), e.getClasse()});
            }
        }
    }

    private Etudiant selection() {
        int ligne = tableau.getSelectedRow();
        return ligne < 0 ? null : affiches.get(ligne);
    }

    private void remplirFormulaire() {
        Etudiant e = selection();
        if (e == null) {
            return;
        }
        champMatricule.setText(e.getMatricule());
        champMatricule.setEditable(false); // le matricule ne change pas
        champNom.setText(e.getNom());
        champPrenom.setText(e.getPrenom());
        champDate.setText(e.getDateNaissance().format(FORMAT_DATE));
        listeClasses.setSelectedItem(e.getClasse());
    }

    private void viderFormulaire() {
        tableau.clearSelection();
        champMatricule.setText("");
        champMatricule.setEditable(true);
        champNom.setText("");
        champPrenom.setText("");
        champDate.setText("");
    }

    /** Retourne la date saisie, ou null après avoir affiché l'erreur. */
    private LocalDate verifierSaisie() {
        if (champMatricule.getText().trim().isEmpty() || champNom.getText().trim().isEmpty()
                || champPrenom.getText().trim().isEmpty() || champDate.getText().trim().isEmpty()
                || listeClasses.getSelectedItem() == null) {
            erreur("Tous les champs sont obligatoires.");
            return null;
        }
        try {
            LocalDate date = LocalDate.parse(champDate.getText().trim(), FORMAT_DATE);
            if (date.isAfter(LocalDate.now())) {
                erreur("La date de naissance ne peut pas être dans le futur.");
                return null;
            }
            return date;
        } catch (DateTimeParseException ex) {
            erreur("Date invalide. Exemple attendu : 12/05/2004.");
            return null;
        }
    }

    private void ajouter() {
        LocalDate date = verifierSaisie();
        if (date == null) {
            return;
        }
        String matricule = champMatricule.getText().trim();
        if (donnees.matriculeExiste(matricule)) {
            erreur("Ce matricule existe déjà.");
            return;
        }
        new Etudiant(matricule, champNom.getText().trim(), champPrenom.getText().trim(),
                date, (Classe) listeClasses.getSelectedItem());
        enregistrer();
    }

    private void modifier() {
        Etudiant e = selection();
        if (e == null) {
            erreur("Sélectionnez d'abord un étudiant dans la liste.");
            return;
        }
        LocalDate date = verifierSaisie();
        if (date == null) {
            return;
        }
        e.setNom(champNom.getText().trim());
        e.setPrenom(champPrenom.getText().trim());
        e.setDateNaissance(date);
        e.setClasse((Classe) listeClasses.getSelectedItem());
        enregistrer();
    }

    private void supprimer() {
        Etudiant e = selection();
        if (e == null) {
            erreur("Sélectionnez d'abord un étudiant dans la liste.");
            return;
        }
        int reponse = JOptionPane.showConfirmDialog(this,
                "Supprimer " + e.getNomComplet() + " et ses notes ?", "Confirmation",
                JOptionPane.YES_NO_OPTION);
        if (reponse == JOptionPane.YES_OPTION) {
            donnees.getNotes().removeIf(n -> n.getEtudiant().getMatricule().equals(e.getMatricule()));
            e.retirerDeSaClasse();
            enregistrer();
        }
    }

    private void enregistrer() {
        try {
            sauvegarde.enregistrer(donnees);
        } catch (IOException ex) {
            erreur("Impossible d'enregistrer : " + ex.getMessage());
        }
        viderFormulaire();
        actualiser();
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Étudiants", JOptionPane.ERROR_MESSAGE);
    }
}
