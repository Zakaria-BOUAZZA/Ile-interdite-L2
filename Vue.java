import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

class Vue extends JPanel {
    private JFrame frame;

    public Vue(Plateau p){
        frame = new JFrame("Ile interdite");
        frame.setBackground(Color.WHITE);
        frame.setLayout(new BorderLayout());
        frame.setSize(1000, 650);

        frame.add(new VueControleurs(p, frame));
        frame.add(new VuePlateau(p));

        frame.setVisible(true);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    }

    public void maj(){
        frame.repaint();
        frame.requestFocusInWindow();
    }
}


class VuePlateau extends JPanel{
    private Plateau p;

    public VuePlateau(Plateau p){
        this.p = p;
    }

    public void paintComponent(Graphics g){
        for(int i=0; i<p.taille; i++){
            for(int j=0; j<p.taille; j++){
                Case c = p.getCase(i, j);
                if(c.getInonde()){
                    g.setColor(Color.BLUE);
                }else{
                    g.setColor(Color.WHITE);
                }
                g.fillRect(c.getX(), c.getY(), 80, 80);
            }
        }
        g.setColor(Color.BLACK);
        g.fillOval(p.getJoueurs()[0].getX(), p.getJoueurs()[0].getY(), 10, 10);
        g.setColor(Color.GREEN);
        g.fillOval(p.getJoueurs()[1].getX(), p.getJoueurs()[1].getY(), 10, 10);
    }
}


class VueControleurs extends JPanel{
    public VueControleurs(Plateau p, JFrame frame){

        // Bouton fin de tour
        JButton j = new JButton("Fin de tour");
        frame.add(j, BorderLayout.EAST);
        j.addActionListener(new ControleurFinDeTour(p));

        // Bouton Assécher

        // Mouvements des joueurs
        frame.setFocusable(true);
        frame.addKeyListener(new ControleurJoueur(p));
    }
}