package metier;

import java.util.ArrayList;
import java.util.List;

/** Calcule les moyennes, le classement et les statistiques à partir des notes. */
public class CalculMoyenne {
    private final List<Note> notes;

    public CalculMoyenne(List<Note> notes) {
        this.notes = notes;
    }

    /** Règle 2. Retourne NaN si l'étudiant n'a aucune note dans la matière. */
    public double moyenneMatiere(Etudiant etudiant, Matiere matiere, Periode periode) {
        double total = 0;
        int coefficients = 0;
        for (Note note : notes) {
            Evaluation ev = note.getEvaluation();
            if (note.getEtudiant().getMatricule().equals(etudiant.getMatricule())
                    && ev.getMatiere().getCode().equals(matiere.getCode())
                    && ev.getPeriode() == periode) {
                total += note.getValeur() * ev.getCoefficient();
                coefficients += ev.getCoefficient();
            }
        }
        return coefficients == 0 ? Double.NaN : total / coefficients;
    }

    /** Une matière sans note n'est pas ajoutée au relevé. */
    public Releve editerReleve(Etudiant etudiant, Periode periode) {
        Releve releve = new Releve(etudiant, periode);
        for (Matiere matiere : etudiant.getClasse().getMatieres()) {
            double moyenne = moyenneMatiere(etudiant, matiere, periode);
            if (!Double.isNaN(moyenne)) {
                releve.ajouterLigne(matiere, moyenne);
            }
        }
        return releve;
    }

    /** Ordre de mérite ; ex aequo au même rang ; non classés à la fin. */
    public List<LigneClassement> etablirClassement(Classe classe, Periode periode) {
        List<Releve> classes = new ArrayList<>();
        List<Etudiant> nonClasses = new ArrayList<>();
        for (Etudiant etudiant : classe.getEtudiants()) {
            Releve releve = editerReleve(etudiant, periode);
            if (Double.isNaN(releve.getMoyenneGenerale())) {
                nonClasses.add(etudiant);
            } else {
                classes.add(releve);
            }
        }
        classes.sort((a, b) -> Double.compare(b.getMoyenneGenerale(), a.getMoyenneGenerale()));

        List<LigneClassement> resultat = new ArrayList<>();
        int rang = 0;
        double precedente = -1;
        for (int i = 0; i < classes.size(); i++) {
            double moyenne = classes.get(i).getMoyenneGenerale();
            // comparaison au centième, comme à l'affichage
            if (Math.round(moyenne * 100) != Math.round(precedente * 100)) {
                rang = i + 1;
            }
            precedente = moyenne;
            resultat.add(new LigneClassement(rang, classes.get(i).getEtudiant(), moyenne));
        }
        for (Etudiant etudiant : nonClasses) {
            resultat.add(new LigneClassement(0, etudiant, Double.NaN));
        }
        return resultat;
    }

    /** Pourcentage d'admis parmi les étudiants classés. */
    public double tauxReussite(Classe classe, Periode periode) {
        int evalues = 0;
        int admis = 0;
        for (Etudiant etudiant : classe.getEtudiants()) {
            Releve releve = editerReleve(etudiant, periode);
            if (!Double.isNaN(releve.getMoyenneGenerale())) {
                evalues++;
                if (releve.estAdmis()) {
                    admis++;
                }
            }
        }
        return evalues == 0 ? Double.NaN : 100.0 * admis / evalues;
    }

    public double moyenneClasse(Classe classe, Matiere matiere, Periode periode) {
        double total = 0;
        int nombre = 0;
        for (Etudiant etudiant : classe.getEtudiants()) {
            double moyenne = moyenneMatiere(etudiant, matiere, periode);
            if (!Double.isNaN(moyenne)) {
                total += moyenne;
                nombre++;
            }
        }
        return nombre == 0 ? Double.NaN : total / nombre;
    }
}
