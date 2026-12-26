package metier;

import java.io.Serializable;

public class Matiere implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String code;
    private String intitule;
    private int coefficient;
    private Enseignant enseignant;

    public Matiere(String code, String intitule, int coefficient, Enseignant enseignant) {
        this.code = code;
        this.intitule = intitule;
        setCoefficient(coefficient);
        this.enseignant = enseignant;
    }

    public void setCoefficient(int coefficient) {
        if (coefficient <= 0) {
            throw new IllegalArgumentException("Le coefficient doit être supérieur à 0.");
        }
        this.coefficient = coefficient;
    }

    public String getCode() { return code; }
    public String getIntitule() { return intitule; }
    public void setIntitule(String intitule) { this.intitule = intitule; }
    public int getCoefficient() { return coefficient; }
    public Enseignant getEnseignant() { return enseignant; }
    public void setEnseignant(Enseignant enseignant) { this.enseignant = enseignant; }

    @Override
    public String toString() { return intitule; }
}
