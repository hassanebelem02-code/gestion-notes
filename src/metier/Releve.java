package metier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Releve {
    private final Etudiant etudiant;
    private final Periode periode;
    private final List<LigneReleve> lignes = new ArrayList<>();

    public Releve(Etudiant etudiant, Periode periode) {
        this.etudiant = etudiant;
        this.periode = periode;
    }

    public void ajouterLigne(Matiere matiere, double moyenne) {
        lignes.add(new LigneReleve(matiere, moyenne));
    }

    /** Règle 3. Retourne NaN si aucune matière n'est évaluée. */
    public double getMoyenneGenerale() {
        double total = 0;
        int coefficients = 0;
        for (LigneReleve ligne : lignes) {
            total += ligne.getMoyenne() * ligne.getMatiere().getCoefficient();
            coefficients += ligne.getMatiere().getCoefficient();
        }
        return coefficients == 0 ? Double.NaN : total / coefficients;
    }

    /** Règle 5 : admis si la moyenne générale est au moins 10. */
    public boolean estAdmis() {
        return getMoyenneGenerale() >= 10;
    }

    public Etudiant getEtudiant() { return etudiant; }
    public Periode getPeriode() { return periode; }
    public List<LigneReleve> getLignes() { return Collections.unmodifiableList(lignes); }
}
