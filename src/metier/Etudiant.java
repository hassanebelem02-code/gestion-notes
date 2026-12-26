package metier;

import java.io.Serializable;
import java.time.LocalDate;

public class Etudiant implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String matricule;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private Classe classe;

    public Etudiant(String matricule, String nom, String prenom, LocalDate dateNaissance, Classe classe) {
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
        setClasse(classe);
    }

    public String getNomComplet() {
        return nom + " " + prenom;
    }

    public void setClasse(Classe nouvelle) {
        if (classe != null) {
            classe.retirerEtudiant(this);
        }
        classe = nouvelle;
        nouvelle.ajouterEtudiant(this);
    }

    /** Utilisé lors de la suppression d'un étudiant. */
    public void retirerDeSaClasse() {
        classe.retirerEtudiant(this);
    }

    public String getMatricule() { return matricule; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public LocalDate getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(LocalDate date) { this.dateNaissance = date; }
    public Classe getClasse() { return classe; }

    @Override
    public String toString() { return matricule + " - " + getNomComplet(); }
}
