package metier;

import java.time.LocalDate;

public class Devoir extends Evaluation {
    private static final long serialVersionUID = 1L;

    public Devoir(int id, String titre, LocalDate date, Periode periode, Matiere matiere, Classe classe) {
        super(id, titre, date, periode, matiere, classe);
    }

    @Override
    public int getCoefficient() {
        return 1;
    }
}
