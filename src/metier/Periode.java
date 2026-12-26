package metier;

public enum Periode {
    SEMESTRE_1,
    SEMESTRE_2;

    @Override
    public String toString() {
        return this == SEMESTRE_1 ? "Semestre 1" : "Semestre 2";
    }
}
