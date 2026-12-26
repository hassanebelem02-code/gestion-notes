package metier;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class Evaluation implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private String titre;
    private LocalDate date;
    private Periode periode;
    private final Matiere matiere;
    private final Classe classe;

    protected Evaluation(int id, String titre, LocalDate date, Periode periode, Matiere matiere, Classe classe) {
        this.id = id;
        this.titre = titre;
        this.date = date;
        this.periode = periode;
        this.matiere = matiere;
        this.classe = classe;
    }

    /** Règle 2 : devoir = 1, examen = 2. */
    public abstract int getCoefficient();

    public int getId() { return id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public Periode getPeriode() { return periode; }
    public void setPeriode(Periode periode) { this.periode = periode; }
    public Matiere getMatiere() { return matiere; }
    public Classe getClasse() { return classe; }

    @Override
    public String toString() { return titre; }
}
