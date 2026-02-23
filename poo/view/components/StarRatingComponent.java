package view.components;

import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;

public class StarRatingComponent extends JPanel {

    private int nota = 0;
    private JLabel[] estrelas = new JLabel[5];

    public StarRatingComponent() {
        inicializar();
    }

    public StarRatingComponent(int notaInicial) {
        inicializar();          
        setNota(notaInicial);   
    }

    private void inicializar() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        for (int i = 0; i < 5; i++) {
            final int index = i;
            estrelas[i] = new JLabel("☆");
            estrelas[i].setFont(new Font("SansSerif", Font.PLAIN, 22));
            estrelas[i].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            estrelas[i].addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    setNota(index + 1);
                }
            });

            add(estrelas[i]);
        }
    }

    public void setNota(int nota) {
        this.nota = nota;
        for (int i = 0; i < 5; i++) {
            estrelas[i].setText(i < nota ? "★" : "☆");
        }
    }

    public int getNota() {
        return nota;
    }
}
