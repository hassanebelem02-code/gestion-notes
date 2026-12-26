package metier;

public class Enseignant extends Utilisateur {
    private static final long serialVersionUID = 1L;

    public Enseignant(int id, String nom, String prenom, String login, String motDePasse) {
        super(id, nom, prenom, login, motDePasse);
    }

    @Override
    public String getRole() {
        return "Enseignant";
    }
}
