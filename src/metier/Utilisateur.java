package metier;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/** Classe mère abstraite de l'enseignant et de l'administrateur. */
public abstract class Utilisateur implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private String nom;
    private String prenom;
    private String login;
    private String motDePasse; // empreinte du mot de passe, jamais le texte en clair

    protected Utilisateur(int id, String nom, String prenom, String login, String motDePasse) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.login = login;
        this.motDePasse = hacher(motDePasse);
    }

    public boolean verifierMotDePasse(String mdp) {
        return motDePasse.equals(hacher(mdp));
    }

    public abstract String getRole();

    private static String hacher(String texte) {
        try {
            byte[] octets = MessageDigest.getInstance("SHA-256")
                    .digest(texte.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(octets);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }

    public void setNom(String nom) { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setLogin(String login) { this.login = login; }
    public void changerMotDePasse(String nouveau) { this.motDePasse = hacher(nouveau); }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getLogin() { return login; }
}
