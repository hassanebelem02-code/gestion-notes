package metier;

public class LigneClassement {
    private final int rang; // 0 = non classé
    private final Etudiant etudiant;
    private final double moyenne;

    LigneClassement(int rang, Etudiant etudiant, double moyenne) {
        this.rang = rang;
        this.etudiant = etudiant;
        this.moyenne = moyenne;
    }

    public int getRang() { return rang; }
    public Etudiant getEtudiant() { return etudiant; }
    public double getMoyenne() { return moyenne; }
}
