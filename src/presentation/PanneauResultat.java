package presentation;

import dao.Donnees;
import java.awt.BorderLayout;
import java.awt.print.PrinterException;
import java.text.MessageFormat;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import metier.CalculMoyenne;
import metier.Classe;
import metier.Periode;

/** Base commune aux écrans Relevés, Classement et Statistiques. */
abstract class PanneauResultat extends JPanel {
    private static final long serialVersionUID = 1L;

    final transient Donnees donnees;
    final JComboBox<Classe> classes = new JComboBox<>();
    final JComboBox<Periode> periodes = new JComboBox<>(Periode.values());
    final JPanel choix = new JPanel();
    final DefaultTableModel modele;
    final JTable tableau;
    final JLabel resume = new JLabel(" ", SwingConstants.CENTER);

    PanneauResultat(Donnees donnees, String... colonnes) {
        super(new BorderLayout(10, 10));
        this.donnees = donnees;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        modele = new DefaultTableModel(colonnes, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
        tableau = new JTable(modele);
        tableau.setRowHeight(24);

        choix.add(new JLabel("Classe :"));
        choix.add(classes);
        choix.add(new JLabel("Période :"));
        choix.add(periodes);

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(choix, BorderLayout.NORTH);
        haut.add(Outils.barreRecherche(tableau), BorderLayout.SOUTH);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(tableau), BorderLayout.CENTER);

        JButton imprimer = new JButton("Imprimer / PDF");
        imprimer.addActionListener(e -> imprimer());
        JPanel bas = new JPanel(new BorderLayout());
        bas.add(resume, BorderLayout.NORTH);
        JPanel boutons = new JPanel();
        boutons.add(imprimer);
        bas.add(boutons, BorderLayout.SOUTH);
        add(bas, BorderLayout.SOUTH);
    }

    /** À appeler à la fin du constructeur de chaque écran. */
    void demarrer() {
        classes.addActionListener(e -> classeChoisie());
        periodes.addActionListener(e -> afficher());
        Outils.aLAffichage(this, this::recharger);
        recharger();
    }

    private void recharger() {
        classes.removeAllItems();
        donnees.getClasses().forEach(classes::addItem);
        classeChoisie();
    }

    void classeChoisie() {
        afficher();
    }

    CalculMoyenne calcul() {
        return new CalculMoyenne(donnees.getNotes());
    }

    static String nombre(double valeur) {
        return Double.isNaN(valeur) ? "-" : String.format("%.2f", valeur);
    }

    abstract void afficher();

    abstract String titreImpression();

    private void imprimer() {
        if (modele.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Il n'y a rien à imprimer.");
            return;
        }
        try {
            // les apostrophes sont doublées pour MessageFormat
            tableau.print(JTable.PrintMode.FIT_WIDTH,
                    new MessageFormat(echapper(titreImpression())),
                    new MessageFormat(echapper(resume.getText())));
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Impression impossible : " + ex.getMessage(),
                    "Impression", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String echapper(String texte) {
        return texte.replace("'", "''").replace("{", "(").replace("}", ")");
    }
}
