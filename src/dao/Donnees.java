package dao;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import metier.*;

/** Toutes les données de l'application, enregistrées ensemble. */
public class Donnees implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Utilisateur> utilisateurs = new ArrayList<>();
    private final List<Classe> classes = new ArrayList<>();
    private final List<Matiere> matieres = new ArrayList<>();
    private final List<Evaluation> evaluations = new ArrayList<>();
    private final List<Note> notes = new ArrayList<>();

    public List<Utilisateur> getUtilisateurs() { return utilisateurs; }
    public List<Classe> getClasses() { return classes; }
    public List<Matiere> getMatieres() { return matieres; }
    public List<Evaluation> getEvaluations() { return evaluations; }
    public List<Note> getNotes() { return notes; }

    public List<Etudiant> getEtudiants() {
        List<Etudiant> tous = new ArrayList<>();
        for (Classe classe : classes) {
            tous.addAll(classe.getEtudiants());
        }
        return tous;
    }

    public boolean matriculeExiste(String matricule) {
        for (Etudiant e : getEtudiants()) {
            if (e.getMatricule().equalsIgnoreCase(matricule)) {
                return true;
            }
        }
        return false;
    }

    /** Retourne l'utilisateur, ou null si les identifiants sont faux. */
    public Utilisateur authentifier(String login, String motDePasse) {
        for (Utilisateur u : utilisateurs) {
            if (u.getLogin().equals(login) && u.verifierMotDePasse(motDePasse)) {
                return u;
            }
        }
        return null;
    }

    /** Règle 4 : une seule note par étudiant et par évaluation. */
    public void enregistrerNote(Etudiant etudiant, Evaluation evaluation, double valeur) {
        for (Note note : notes) {
            if (note.getEtudiant().getMatricule().equals(etudiant.getMatricule())
                    && note.getEvaluation().getId() == evaluation.getId()) {
                note.setValeur(valeur);
                return;
            }
        }
        notes.add(new Note(etudiant, evaluation, valeur));
    }

    /** L'administrateur principal est le premier compte administrateur créé (plus petit numéro). */
    public boolean estAdministrateurPrincipal(metier.Utilisateur u) {
        int premier = getUtilisateurs().stream()
                .filter(x -> x instanceof metier.Administrateur)
                .mapToInt(metier.Utilisateur::getId)
                .min().orElse(-1);
        return u.getId() == premier;
    }
}
