package presentation;

import dao.Donnees;
import javax.swing.*;
import metier.*;

/** Relevé de notes d'un étudiant pour une période. */
public class PanneauReleves extends PanneauResultat {
    private static final long serialVersionUID = 1L;

    private final JComboBox<Etudiant> etudiants = new JComboBox<>();

    public PanneauReleves(Donnees donnees) {
        super(donnees, "Matière", "Coefficient", "Moyenne / 20");
        choix.add(new JLabel("Étudiant :"));
        choix.add(etudiants);
        etudiants.addActionListener(e -> afficher());
        demarrer();
    }

    @Override
    void classeChoisie() {
        etudiants.removeAllItems();
        Classe classe = (Classe) classes.getSelectedItem();
        if (classe != null) {
            classe.getEtudiants().forEach(etudiants::addItem);
        }
        afficher();
    }

    @Override
    void afficher() {
        modele.setRowCount(0);
        Etudiant etudiant = (Etudiant) etudiants.getSelectedItem();
        if (etudiant == null) {
            resume.setText("Aucun étudiant dans cette classe.");
            return;
        }
        Periode periode = (Periode) periodes.getSelectedItem();
        Releve releve = calcul().editerReleve(etudiant, periode);
        if (releve.getLignes().isEmpty()) {
            resume.setText("Aucune note pour cette période : pas de relevé.");
            return;
        }
        for (Matiere matiere : etudiant.getClasse().getMatieres()) {
            double moyenne = calcul().moyenneMatiere(etudiant, matiere, periode);
            modele.addRow(new Object[] {matiere.getIntitule(), matiere.getCoefficient(),
                    Double.isNaN(moyenne) ? "Non évaluée" : nombre(moyenne)});
        }
        resume.setText("Moyenne générale : " + nombre(releve.getMoyenneGenerale()) + " / 20  -  "
                + (releve.estAdmis() ? "Admis" : "Non admis"));
    }

    @Override
    String titreImpression() {
        Etudiant e = (Etudiant) etudiants.getSelectedItem();
        return "Relevé de notes - " + e + " - " + periodes.getSelectedItem();
    }
}
