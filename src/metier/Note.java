package metier;

import java.io.Serializable;

/** Classe d'association entre un étudiant et une évaluation. */
public class Note implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Etudiant etudiant;
    private final Evaluation evaluation;
    private double valeur;

    public Note(Etudiant etudiant, Evaluation evaluation, double valeur) {
        this.etudiant = etudiant;
        this.evaluation = evaluation;
        setValeur(valeur);
    }

    /** Règle 1 : toute note est comprise entre 0 et 20. */
    public void setValeur(double v) {
        if (!(v >= 0 && v <= 20)) {
            throw new IllegalArgumentException("La note doit être comprise entre 0 et 20.");
        }
        valeur = v;
    }

    public double getValeur() { return valeur; }
    public Etudiant getEtudiant() { return etudiant; }
    public Evaluation getEvaluation() { return evaluation; }
}
