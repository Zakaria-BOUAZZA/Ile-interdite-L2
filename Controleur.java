import java.awt.event.*;

public class Controleur implements KeyListener {
    Modele modele;

    public Controleur(Modele modele) { this.modele = modele; }

    public void keyPressed(KeyEvent e){
        Joueur j = modele.getJoueur(modele.getTour());
        int x = j.getCase().getX();
        int y = j.getCase().getY();
        // Flèche du haut
        if(e.getKeyCode()==38 && j.getActions()<3 && x>0 && !modele.getCase(x-1, y).estSubmergee()){
            modele.mvmtJoueur(-1, 0);
        }

        // Flèche du bas
        if(e.getKeyCode()==40 && j.getActions()<3 && x<modele.TAILLE-1 && !modele.getCase(x+1, y).estSubmergee()){
            modele.mvmtJoueur(1, 0);
        }

        // Flèche de gauche
        if(e.getKeyCode()==37 && j.getActions()<3 && y>0 && !modele.getCase(x, y-1).estSubmergee()){
            modele.mvmtJoueur(0, -1);
        }

        // Flèche de droite
        if(e.getKeyCode()==39 && j.getActions()<3 && y<modele.TAILLE-1 && !modele.getCase(x, y+1).estSubmergee()){
            modele.mvmtJoueur(0, 1);
        }
    }

    public void keyReleased(KeyEvent e) {}
    public void keyTyped(KeyEvent e) {}
}


class Bonus implements MouseListener {
    Modele modele;

    public Bonus(Modele modele) { this.modele = modele; }

    public void mouseClicked ( MouseEvent e ) {modele.curseur(e.getX(), e.getY());}

    public void mousePressed ( MouseEvent e ) {}
    public void mouseReleased ( MouseEvent e ) {}
    public void mouseEntered ( MouseEvent e ) {}
    public void mouseExited ( MouseEvent e ) {}
}