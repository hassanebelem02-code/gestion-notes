package metier;

public class LigneReleve {
    private final Matiere matiere;
    private final double moyenne;

    LigneReleve(Matiere matiere, double moyenne) {
        this.matiere = matiere;
        this.moyenne = moyenne;
    }

    public Matiere getMatiere() { return matiere; }
    public double getMoyenne() { return moyenne; }
}
