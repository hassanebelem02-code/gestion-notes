package presentation;

import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

/** Petites fonctions communes aux écrans. */
final class Outils {
    static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Outils() {
    }

    /** Exécute l'action à chaque fois que l'écran est affiché. */
    static void aLAffichage(JComponent ecran, Runnable action) {
        ecran.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                action.run();
            }
        });
    }

    /** Filtre les lignes du tableau pendant la frappe. */
    static JPanel barreRecherche(JTable tableau) {
        TableRowSorter<TableModel> tri = new TableRowSorter<>(tableau.getModel());
        tableau.setRowSorter(tri);
        JTextField champ = new JTextField(20);
        champ.getDocument().addDocumentListener(new DocumentListener() {
            private void filtrer() {
                tri.setRowFilter(RowFilter.regexFilter("(?iu)" + Pattern.quote(champ.getText().trim())));
            }

            @Override
            public void insertUpdate(DocumentEvent e) { filtrer(); }

            @Override
            public void removeUpdate(DocumentEvent e) { filtrer(); }

            @Override
            public void changedUpdate(DocumentEvent e) { filtrer(); }
        });
        JPanel panneau = new JPanel();
        panneau.add(new JLabel("Rechercher :"));
        panneau.add(champ);
        return panneau;
    }
}
