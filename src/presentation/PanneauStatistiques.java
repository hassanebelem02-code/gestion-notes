package presentation;

import dao.Donnees;
import metier.*;

/** Taux de réussite de la classe et moyenne de la classe par matière. */
public class PanneauStatistiques extends PanneauResultat {
    private static final long serialVersionUID = 1L;

    public PanneauStatistiques(Donnees donnees) {
        super(donnees, "Matière", "Moyenne de la classe / 20");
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
        Periode periode = (Periode) periodes.getSelectedItem();
        for (Matiere matiere : classe.getMatieres()) {
            modele.addRow(new Object[] {matiere.getIntitule(),
                    nombre(calcul().moyenneClasse(classe, matiere, periode))});
        }
        double taux = calcul().tauxReussite(classe, periode);
        resume.setText("Effectif : " + classe.getEffectif() + "  -  Taux de réussite : "
                + (Double.isNaN(taux) ? "aucune note" : nombre(taux) + " %"));
    }

    @Override
    String titreImpression() {
        return "Statistiques - " + classes.getSelectedItem() + " - " + periodes.getSelectedItem();
    }
}
