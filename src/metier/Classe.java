package metier;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Classe implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String code;
    private String intitule; // niveau, ex. Licence 1
    private String filiere;  // ex. Informatique
    private final List<Etudiant> etudiants = new ArrayList<>();
    private final List<Matiere> matieres = new ArrayList<>();

    public Classe(String code, String intitule) {
        this.code = code;
        this.intitule = intitule;
    }

    public int getEffectif() {
        return etudiants.size();
    }

    void ajouterEtudiant(Etudiant e) {
        etudiants.add(e);
    }

    void retirerEtudiant(Etudiant e) {
        etudiants.remove(e);
    }

    public void ajouterMatiere(Matiere m) {
        if (!matieres.contains(m)) {
            matieres.add(m);
        }
    }

    public String getFiliere() { return filiere == null ? "" : filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }
    public String getCode() { return code; }
    public String getIntitule() { return intitule; }
    public void setIntitule(String intitule) { this.intitule = intitule; }
    public List<Etudiant> getEtudiants() { return etudiants; }
    public List<Matiere> getMatieres() { return matieres; }

    @Override
    public String toString() { return (intitule + " " + getFiliere()).trim(); }
}
