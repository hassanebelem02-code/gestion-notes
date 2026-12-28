package presentation;

import dao.Donnees;
import dao.Sauvegarde;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.*;
import metier.Classe;
import metier.Enseignant;
import metier.Matiere;
import metier.Utilisateur;

/** Gestion des classes et des matières (deux onglets). */
public class PanneauClasses extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient Donnees donnees;
    private final transient Sauvegarde sauvegarde;

    // onglet Classes
    private final DefaultListModel<Classe> modeleClasses = new DefaultListModel<>();
    private final JList<Classe> listeClasses = new JList<>(modeleClasses);
    private final JTextField codeClasse = new JTextField();
    private final JTextField intituleClasse = new JTextField();
    private final JTextField filiereClasse = new JTextField();
    private final DefaultListModel<Matiere> modeleSuivies = new DefaultListModel<>();
    private final JList<Matiere> matieresSuivies = new JList<>(modeleSuivies);

    // onglet Matières
    private final DefaultListModel<Matiere> modeleMatieres = new DefaultListModel<>();
    private final JList<Matiere> listeMatieres = new JList<>(modeleMatieres);
    private final JTextField codeMatiere = new JTextField();
    private final JTextField intituleMatiere = new JTextField();
    private final JTextField coefficient = new JTextField();
    private final JComboBox<Enseignant> enseignants = new JComboBox<>();

    public PanneauClasses(Donnees donnees, Sauvegarde sauvegarde) {
        super(new BorderLayout());
        this.donnees = donnees;
        this.sauvegarde = sauvegarde;

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Classes", ongletClasses());
        onglets.addTab("Matières", ongletMatieres());
        add(onglets);
        actualiser();
    }

    private JPanel ongletClasses() {
        JPanel champs = new JPanel(new GridLayout(3, 2, 5, 5));
        champs.add(new JLabel("Code * (ex. L1INFO) :"));
        champs.add(codeClasse);
        champs.add(new JLabel("Niveau * (ex. Licence 1) :"));
        champs.add(intituleClasse);
        champs.add(new JLabel("Filière * (ex. Informatique) :"));
        champs.add(filiereClasse);

        JPanel droite = new JPanel(new BorderLayout(5, 5));
        droite.add(champs, BorderLayout.NORTH);
        JScrollPane defilement = new JScrollPane(matieresSuivies);
        defilement.setBorder(BorderFactory.createTitledBorder(
                "Matières suivies (Ctrl + clic pour en choisir plusieurs)"));
        droite.add(defilement, BorderLayout.CENTER);
        droite.add(boutons(this::viderClasse, this::ajouterClasse, this::modifierClasse,
                this::supprimerClasse), BorderLayout.SOUTH);

        listeClasses.addListSelectionListener(e -> remplirClasse());
        return assembler(listeClasses, droite);
    }

    private JPanel ongletMatieres() {
        JPanel champs = new JPanel(new GridLayout(4, 2, 5, 5));
        champs.add(new JLabel("Code * (ex. BD) :"));
        champs.add(codeMatiere);
        champs.add(new JLabel("Intitulé * :"));
        champs.add(intituleMatiere);
        champs.add(new JLabel("Coefficient * :"));
        champs.add(coefficient);
        champs.add(new JLabel("Enseignant * :"));
        champs.add(enseignants);
        enseignants.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> liste, Object valeur, int index,
                    boolean choisi, boolean focus) {
                super.getListCellRendererComponent(liste, valeur, index, choisi, focus);
                if (valeur instanceof Enseignant) {
                    Enseignant e = (Enseignant) valeur;
                    setText(e.getPrenom() + " " + e.getNom());
                }
                return this;
            }
        });
        chargerEnseignants();
        // un compte créé sur l'écran Comptes apparaît au retour sur cet écran
        Outils.aLAffichage(this, () -> {
            chargerEnseignants();
            viderMatiere();
        });

        JPanel droite = new JPanel(new BorderLayout(5, 5));
        droite.add(champs, BorderLayout.NORTH);
        droite.add(boutons(this::viderMatiere, this::ajouterMatiere, this::modifierMatiere,
                this::supprimerMatiere), BorderLayout.SOUTH);

        listeMatieres.addListSelectionListener(e -> remplirMatiere());
        return assembler(listeMatieres, droite);
    }

    private JPanel assembler(JList<?> liste, JPanel formulaire) {
        liste.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel panneau = new JPanel(new GridLayout(1, 2, 15, 0));
        panneau.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panneau.add(new JScrollPane(liste));
        panneau.add(formulaire);
        return panneau;
    }

    private JPanel boutons(Runnable nouveau, Runnable ajouter, Runnable modifier, Runnable supprimer) {
        JPanel panneau = new JPanel(new GridLayout(2, 2, 5, 5));
        String[] textes = {"Nouveau", "Ajouter", "Modifier", "Supprimer"};
        Runnable[] actions = {nouveau, ajouter, modifier, supprimer};
        for (int i = 0; i < textes.length; i++) {
            Runnable action = actions[i];
            JButton bouton = new JButton(textes[i]);
            bouton.addActionListener(e -> action.run());
            panneau.add(bouton);
        }
        return panneau;
    }

    private void chargerEnseignants() {
        enseignants.removeAllItems();
        for (Utilisateur u : donnees.getUtilisateurs()) {
            if (u instanceof Enseignant) {
                enseignants.addItem((Enseignant) u);
            }
        }
    }

    private void actualiser() {
        modeleClasses.clear();
        donnees.getClasses().forEach(modeleClasses::addElement);
        modeleMatieres.clear();
        modeleSuivies.clear();
        for (Matiere m : donnees.getMatieres()) {
            modeleMatieres.addElement(m);
            modeleSuivies.addElement(m);
        }
    }

    // ---------- classes ----------

    private void remplirClasse() {
        Classe c = listeClasses.getSelectedValue();
        if (c == null) {
            return;
        }
        codeClasse.setText(c.getCode());
        codeClasse.setEditable(false);
        intituleClasse.setText(c.getIntitule());
        filiereClasse.setText(c.getFiliere());
        matieresSuivies.clearSelection();
        for (int i = 0; i < modeleSuivies.size(); i++) {
            if (c.getMatieres().contains(modeleSuivies.get(i))) {
                matieresSuivies.addSelectionInterval(i, i);
            }
        }
    }

    private void viderClasse() {
        listeClasses.clearSelection();
        matieresSuivies.clearSelection();
        codeClasse.setText("");
        codeClasse.setEditable(true);
        intituleClasse.setText("");
        filiereClasse.setText("");
    }

    private boolean classeValide() {
        if (codeClasse.getText().trim().isEmpty() || intituleClasse.getText().trim().isEmpty()
                || filiereClasse.getText().trim().isEmpty()) {
            erreur("Le code, le niveau et la filière sont obligatoires.");
            return false;
        }
        return true;
    }

    private void ajouterClasse() {
        if (!classeValide()) {
            return;
        }
        String code = codeClasse.getText().trim();
        if (donnees.getClasses().stream().anyMatch(c -> c.getCode().equalsIgnoreCase(code))) {
            erreur("Ce code de classe existe déjà.");
            return;
        }
        Classe classe = new Classe(code, intituleClasse.getText().trim());
        classe.setFiliere(filiereClasse.getText().trim());
        matieresSuivies.getSelectedValuesList().forEach(classe::ajouterMatiere);
        donnees.getClasses().add(classe);
        enregistrer();
    }

    private void modifierClasse() {
        Classe c = listeClasses.getSelectedValue();
        if (c == null) {
            erreur("Sélectionnez d'abord une classe.");
            return;
        }
        if (!classeValide()) {
            return;
        }
        c.setIntitule(intituleClasse.getText().trim());
        c.setFiliere(filiereClasse.getText().trim());
        c.getMatieres().clear();
        matieresSuivies.getSelectedValuesList().forEach(c::ajouterMatiere);
        enregistrer();
    }

    private void supprimerClasse() {
        Classe c = listeClasses.getSelectedValue();
        if (c == null) {
            erreur("Sélectionnez d'abord une classe.");
        } else if (c.getEffectif() > 0
                || donnees.getEvaluations().stream().anyMatch(e -> e.getClasse().getCode().equals(c.getCode()))) {
            erreur("Impossible : cette classe a des étudiants ou des évaluations.");
        } else if (confirmer("Supprimer la classe " + c + " ?")) {
            donnees.getClasses().remove(c);
            enregistrer();
        }
    }

    // ---------- matières ----------

    private void remplirMatiere() {
        Matiere m = listeMatieres.getSelectedValue();
        if (m == null) {
            return;
        }
        codeMatiere.setText(m.getCode());
        codeMatiere.setEditable(false);
        intituleMatiere.setText(m.getIntitule());
        coefficient.setText(String.valueOf(m.getCoefficient()));
        enseignants.setSelectedItem(m.getEnseignant());
    }

    private void viderMatiere() {
        listeMatieres.clearSelection();
        codeMatiere.setText("");
        codeMatiere.setEditable(true);
        intituleMatiere.setText("");
        coefficient.setText("");
    }

    /** Retourne le coefficient saisi, ou 0 après avoir affiché l'erreur. */
    private int verifierMatiere() {
        if (codeMatiere.getText().trim().isEmpty() || intituleMatiere.getText().trim().isEmpty()
                || enseignants.getSelectedItem() == null) {
            erreur("Tous les champs sont obligatoires.");
            return 0;
        }
        try {
            int valeur = Integer.parseInt(coefficient.getText().trim());
            if (valeur > 0) {
                return valeur;
            }
        } catch (NumberFormatException ex) {
            // le message ci-dessous couvre aussi ce cas
        }
        erreur("Le coefficient doit être un nombre entier supérieur à 0.");
        return 0;
    }

    private void ajouterMatiere() {
        int valeur = verifierMatiere();
        if (valeur == 0) {
            return;
        }
        String code = codeMatiere.getText().trim();
        if (donnees.getMatieres().stream().anyMatch(m -> m.getCode().equalsIgnoreCase(code))) {
            erreur("Ce code de matière existe déjà.");
            return;
        }
        donnees.getMatieres().add(new Matiere(code, intituleMatiere.getText().trim(), valeur,
                (Enseignant) enseignants.getSelectedItem()));
        enregistrer();
    }

    private void modifierMatiere() {
        Matiere m = listeMatieres.getSelectedValue();
        if (m == null) {
            erreur("Sélectionnez d'abord une matière.");
            return;
        }
        int valeur = verifierMatiere();
        if (valeur == 0) {
            return;
        }
        m.setIntitule(intituleMatiere.getText().trim());
        m.setCoefficient(valeur);
        m.setEnseignant((Enseignant) enseignants.getSelectedItem());
        enregistrer();
    }

    private void supprimerMatiere() {
        Matiere m = listeMatieres.getSelectedValue();
        if (m == null) {
            erreur("Sélectionnez d'abord une matière.");
        } else if (donnees.getEvaluations().stream()
                .anyMatch(e -> e.getMatiere().getCode().equals(m.getCode()))) {
            erreur("Impossible : cette matière a des évaluations.");
        } else if (confirmer("Supprimer la matière " + m.getIntitule() + " ?")) {
            donnees.getClasses().forEach(c -> c.getMatieres().remove(m));
            donnees.getMatieres().remove(m);
            enregistrer();
        }
    }

    // ---------- commun ----------

    private void enregistrer() {
        try {
            sauvegarde.enregistrer(donnees);
        } catch (IOException ex) {
            erreur("Impossible d'enregistrer : " + ex.getMessage());
        }
        viderClasse();
        viderMatiere();
        actualiser();
    }

    private boolean confirmer(String question) {
        return JOptionPane.showConfirmDialog(this, question, "Confirmation",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Classes et matières", JOptionPane.ERROR_MESSAGE);
    }
}
