import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class Controleur implements KeyListener {
    Modele modele;

    public Controleur(Modele modele) { this.modele = modele; }

    public void keyPressed(KeyEvent e){
        Joueur j = modele.getJoueur(modele.getTour());
        int i = (j.getY()-15)/115;
        int k = (j.getX()-15)/115;
        // Flèche du haut
        if(e.getKeyCode()==38 && j.getActions()<3 && j.getY()>90 && !modele.getCase(i-1, k).estSubmergee()){
            modele.mvmtJoueur(0, -115);
        }

        // Flèche du bas
        if(e.getKeyCode()==40 && j.getActions()<3 && j.getY()<610 && !modele.getCase(i+1, k).estSubmergee()){
            modele.mvmtJoueur(0, 115);
        }

        // Flèche de gauche
        if(e.getKeyCode()==37 && j.getActions()<3 && j.getX()>90 && !modele.getCase(i, k-1).estSubmergee()){
            modele.mvmtJoueur(-115, 0);
        }

        // Flèche de droite
        if(e.getKeyCode()==39 && j.getActions()<3 && j.getX()<610 && !modele.getCase(i, k+1).estSubmergee()){
            modele.mvmtJoueur(115, 0);
        }
    }

    public void keyReleased(KeyEvent e) {}
    public void keyTyped(KeyEvent e) {}
}