import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class Controleur implements KeyListener {
    Modele modele;

    public Controleur(Modele modele) { this.modele = modele; }

    public void keyPressed(KeyEvent e){
        Joueur j = modele.getJoueur(modele.getTour());
        // Flèche du haut
        if(e.getKeyCode()==38 && j.getActions()<3 && j.getY()>45){
            modele.mvmtJoueur(0, -100);
        }

        // Flèche du bas
        if(e.getKeyCode()==40 && j.getActions()<3 && j.getY()<545){
            modele.mvmtJoueur(0, 100);
        }

        // Flèche de gauche
        if(e.getKeyCode()==37 && j.getActions()<3 && j.getX()>45){
            modele.mvmtJoueur(-100, 0);
        }

        // Flèche de droite
        if(e.getKeyCode()==39 && j.getActions()<3 && j.getX()<545){
            modele.mvmtJoueur(100, 0);
        }
    }

    public void keyReleased(KeyEvent e) {}
    public void keyTyped(KeyEvent e) {}
}