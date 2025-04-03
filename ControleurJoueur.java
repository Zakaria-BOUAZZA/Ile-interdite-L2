import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;

public class ControleurJoueur implements KeyListener {
    private Plateau p;

    public ControleurJoueur(Plateau p){
        this.p = p;
    }

    public void keyPressed(KeyEvent e){
        Joueur j = p.getJoueurs()[p.getTour()];
        // Flèche du haut
        if(e.getKeyCode()==38 && j.getY()>130 && j.getActions()!=3){
            j.setY(j.getY()-100);
            j.setActions(j.getActions()+1);
        }
        // Flèche du bas
        if(e.getKeyCode()==40 && j.getY()<500 && j.getActions()!=3){
            j.setY(j.getY()+100);
            j.setActions(j.getActions()+1);
        }
        // Flèche de gauche
        if(e.getKeyCode()==37 && j.getX()>130 && j.getActions()!=3){
            j.setX(j.getX()-100);
            j.setActions(j.getActions()+1);
        }
        // Flèche de droite
        if(e.getKeyCode()==39 && j.getX()<500 && j.getActions()!=3){
            j.setX(j.getX()+100);
            j.setActions(j.getActions()+1);
        }
    }

    public void	keyReleased(KeyEvent e){}
    public void keyTyped(KeyEvent e){}
}
