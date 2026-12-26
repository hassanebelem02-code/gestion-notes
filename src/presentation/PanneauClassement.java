package presentation;

import dao.Donnees;
import metier.*;

/** Classement des étudiants d'une classe par ordre de mérite. */
public class PanneauClassement extends PanneauResultat {
    private static final long serialVersionUID = 1L;

    public PanneauClassement(Donnees donnees) {
        super(donnees, "Rang", "Matricule", "Nom", "Prénom", "Moyenne / 20");
        demarrer();
    }

    @Override
    void afficher() {
        modele.setRowCount(0);
        resume.setText(" ");
        Classe classe = (Classe) classes.getSelectedItem();
        if (classe == null) {
            return;
        }
        int classesAvecNote = 0;
        for (LigneClassement ligne : calcul().etablirClassement(classe, (Periode) periodes.getSelectedItem())) {
            Etudiant e = ligne.getEtudiant();
            modele.addRow(new Object[] {ligne.getRang() == 0 ? "Non classé" : ligne.getRang(),
                    e.getMatricule(), e.getNom(), e.getPrenom(), nombre(ligne.getMoyenne())});
            if (ligne.getRang() > 0) {
                classesAvecNote++;
            }
        }
        if (classesAvecNote == 0) {
            modele.setRowCount(0);
            resume.setText("Aucune note pour cette classe : pas de classement.");
        } else {
            resume.setText("Étudiants classés : " + classesAvecNote);
        }
    }

    @Override
    String titreImpression() {
        return "Classement - " + classes.getSelectedItem() + " - " + periodes.getSelectedItem();
    }
}
