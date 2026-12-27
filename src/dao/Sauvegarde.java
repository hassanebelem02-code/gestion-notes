package dao;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import metier.*;

/** Lit et écrit les données dans un fichier (sérialisation). */
public class Sauvegarde {
    private final Path fichier = Paths.get("data", "notes.dat");

    /** Recharge les données, ou crée les données de démonstration au premier lancement. */
    public Donnees charger() throws IOException {
        if (!Files.exists(fichier)) {
            Donnees donnees = donneesDeDepart();
            enregistrer(donnees);
            return donnees;
        }
        try (ObjectInputStream entree = new ObjectInputStream(Files.newInputStream(fichier))) {
            return (Donnees) entree.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException("Le fichier de données est illisible.", e);
        }
    }

    public void enregistrer(Donnees donnees) throws IOException {
        Files.createDirectories(fichier.getParent());
        // écriture dans un fichier temporaire pour ne pas abîmer l'ancien en cas de panne
        Path temporaire = fichier.resolveSibling("notes.tmp");
        try (ObjectOutputStream sortie = new ObjectOutputStream(Files.newOutputStream(temporaire))) {
            sortie.writeObject(donnees);
        }
        Files.move(temporaire, fichier, StandardCopyOption.REPLACE_EXISTING);
    }

    /** Comptes de test et données fictives de démonstration. */
    private Donnees donneesDeDepart() {
        Donnees donnees = new Donnees();
        donnees.getUtilisateurs().add(new Administrateur(1, "Administration", "Scolarite", "admin", "groupe3"));
        Enseignant prof = new Enseignant(2, "Enseignant", "Test", "Kaboré", "Tanguy01");
        donnees.getUtilisateurs().add(prof);

        Matiere java = matiere(donnees, "JAVA", "Programmation Java", 3, prof);
        Matiere reseau = matiere(donnees, "RES", "Réseaux", 2, prof);
        Matiere marketing = matiere(donnees, "MKT", "Marketing", 3, prof);
        Matiere com = matiere(donnees, "COM", "Communication", 2, prof);

        Classe info = classe(donnees, "L1INFO", "Informatique", java, reseau);
        Classe mkt = classe(donnees, "L1MKT", "Marketing", marketing, com);

        Etudiant fatou = new Etudiant("24IST-02/2144", "BELEM", "Hassane", LocalDate.of(2006, 3, 15), info);
        Etudiant ali = new Etudiant("24IST-02/2152", "DIARRA", "Issa", LocalDate.of(2005, 7, 2), info);
        Etudiant marie = new Etudiant("24IST-02/2318", "YAOGO", "Charles", LocalDate.of(2006, 1, 20), mkt);
        Etudiant paul = new Etudiant("24IST-02/1942", "COMPAORÉ", "Inoussa", LocalDate.of(2005, 11, 8), mkt);
        Etudiant sheida = new Etudiant("24IST-02/1223", "COULIBALY", "Sheïda", LocalDate.of(2005, 5, 10), info);

        // notes : devoir puis examen
        evaluer(donnees, java, info, fatou, 12, 15, ali, 8, 11);
        evaluer(donnees, reseau, info, fatou, 9, 9, ali, 16, 13);
        evaluer(donnees, marketing, mkt, marie, 16, 16, paul, 6, 9);
        evaluer(donnees, com, mkt, marie, 10, 13, paul, 7, 7);

        // notes de Sheïda : 10 en Java, 13 en Réseaux
        for (Evaluation ev : donnees.getEvaluations()) {
            if (ev.getClasse() == info) {
                donnees.enregistrerNote(sheida, ev, ev.getMatiere() == java ? 10 : 13);
            }
        }
        return donnees;
    }

    private Matiere matiere(Donnees donnees, String code, String intitule, int coefficient, Enseignant prof) {
        Matiere m = new Matiere(code, intitule, coefficient, prof);
        donnees.getMatieres().add(m);
        return m;
    }

    private Classe classe(Donnees donnees, String code, String filiere, Matiere m1, Matiere m2) {
        Classe c = new Classe(code, "Licence 1");
        c.setFiliere(filiere);
        c.ajouterMatiere(m1);
        c.ajouterMatiere(m2);
        donnees.getClasses().add(c);
        return c;
    }

    private void evaluer(Donnees donnees, Matiere m, Classe c,
            Etudiant e1, double devoir1, double examen1,
            Etudiant e2, double devoir2, double examen2) {
        LocalDate date = LocalDate.of(2026, 12, 1);
        int id = donnees.getEvaluations().size() + 1;
        Evaluation devoir = new Devoir(id, "Devoir " + m.getIntitule(), date, Periode.SEMESTRE_1, m, c);
        Evaluation examen = new Examen(id + 1, "Examen " + m.getIntitule(), date, Periode.SEMESTRE_1, m, c);
        donnees.getEvaluations().add(devoir);
        donnees.getEvaluations().add(examen);
        donnees.enregistrerNote(e1, devoir, devoir1);
        donnees.enregistrerNote(e1, examen, examen1);
        donnees.enregistrerNote(e2, devoir, devoir2);
        donnees.enregistrerNote(e2, examen, examen2);
    }
}