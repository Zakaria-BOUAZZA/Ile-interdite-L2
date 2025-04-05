package Projet;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.Random;


interface Observer {
    public void update();
}


abstract class Observable {
    private ArrayList<Observer> observers;
    public Observable() {
        this.observers = new ArrayList<Observer>();
    }
    public void addObserver(Observer o) {
        observers.add(o);
    }

    public void notifyObservers() {
        for(Observer o : observers) {
            o.update();
        }
    }
}

public class IleInterdite {
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            Modele modele = new Modele();
            Vue vue = new Vue(modele);
        });
    }
}


class Modele extends Observable {
    public static final int taille = 6;
    private Case[][] plateau;
    private int casesSeches, tour;
    private Joueur[] joueurs;

    public Modele(){
        tour = 0;
        joueurs = new Joueur[2];
        joueurs[0] = new Joueur(45, 45);
        joueurs[1] = new Joueur(85, 45);
        casesSeches = taille*taille;
        plateau = new Case[taille][taille];
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                plateau[i][j] = new Case(30 + 100*j, 30 + 100*i);
            }
        }
    }

    // Getters
    public Case getCase(int i, int j) { return plateau[i][j]; }
    public int getCasesSeches(){ return casesSeches;}
    public int getTour(){ return tour; }
    public Joueur getJoueur(int i){ return joueurs[i]; }

    public void inonder(){
        if(casesSeches>=3) {
            int count = 0;
            while (count != 3) {
                Random r = new Random();
                int i = r.nextInt(taille), j = r.nextInt(taille);
                Case c = getCase(i, j);
                if (!c.getEtatInondation()) {
                    count++;
                    c.setEtatInondation(true);
                    casesSeches--;
                }
            }
        }
        joueurs[tour].setActions(0);
        if(tour == joueurs.length-1){
            tour = 0;
        }else{
            tour++;
        }
        notifyObservers();
    }

    public void mvmtJoueur(int dirX, int dirY){
        Joueur j = joueurs[tour];
        j.setX(j.getX()+dirX);
        j.setY(j.getY()+dirY);
        j.setActions(j.getActions()+1);
        notifyObservers();
    }
}


class Case {
    //Attributs
    private final int x, y;
    private boolean etatInondation;

    // Constructeur
    public Case(int x, int y) {
        this.x = x;
        this.y = y;
        etatInondation = false;
    }

    // Getters
    public int getX() { return x;}
    public int getY() { return y;}
    public boolean getEtatInondation(){ return etatInondation; }

    // Setters
    public void setEtatInondation(boolean b) { etatInondation = b; }
}


class Joueur {
    private int x, y, actions;

    public Joueur(int x, int y){
        this.x = x;
        this.y = y;
        actions = 0;
    }

    // Getters
    public int getX() { return x;}
    public int getY() { return y;}
    public int getActions(){ return actions; }

    //Setters
    public void setX(int n){ x=n; }
    public void setY(int n){ y=n; }
    public void setActions(int n){ actions = n; }
}


class Vue {
    private JFrame frame;
    private VuePlateau plateau;
    private VueCommandes commandes;

    public Vue(Modele modele) {
        frame = new JFrame();
        frame.setTitle("Ile interdite");

        frame.setLayout(new FlowLayout());

        plateau = new VuePlateau(modele);
        frame.add(plateau);
        commandes = new VueCommandes(modele);
        frame.add(commandes);

        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}


class VuePlateau extends JPanel implements Observer {
    private Modele modele;

    public VuePlateau(Modele modele) {
        this.modele = modele;
        modele.addObserver(this);
        Dimension dim = new Dimension(640, 640);
        this.setPreferredSize(dim);
    }

    public void update() { repaint(); }

    public void paintComponent(Graphics g) {
        //super.repaint();
        super.paintComponent(g);
        for(int i=0; i<Modele.taille; i++) {
            for(int j=0; j<Modele.taille; j++) {
                Case c = modele.getCase(i, j);
                if(c.getEtatInondation()){
                    g.setColor(Color.BLUE);
                }else{
                    g.setColor(Color.WHITE);
                }
                g.fillRect(c.getX(), c.getY(), 80, 80);
            }
        }
        g.setColor(Color.BLACK);
        g.fillOval(modele.getJoueur(0).getX(), modele.getJoueur(0).getY(), 10, 10);
        g.setColor(Color.GREEN);
        g.fillOval(modele.getJoueur(1).getX(), modele.getJoueur(1).getY(), 10, 10);
    }
}


class VueCommandes extends JPanel {
    private Modele modele;

    public VueCommandes(Modele modele) {
        this.modele = modele;
        JButton boutonFinDeTour = new JButton("Fin de tour");
        this.add(boutonFinDeTour);
        Controleur ctrl = new Controleur(modele);
        boutonFinDeTour.addActionListener(ctrl);

        this.addKeyListener(ctrl);
        this.setFocusable(true);
    }
}


class Controleur extends JPanel implements ActionListener, KeyListener{
    Modele modele;

    public Controleur(Modele modele) { this.modele = modele; }

    public void actionPerformed(ActionEvent e) {
        modele.inonder();
        JButton boutonFinDeTour = (JButton) e.getSource();
        boutonFinDeTour.setFocusable(false);
    }

    public void keyPressed(KeyEvent e){
        Joueur j = modele.getJoueur(modele.getTour());
        // Flèche du haut
        if(e.getKeyCode()==38 && j.getY()>130 && j.getActions()!=3){
            modele.mvmtJoueur(0, -100);
        }
        // Flèche du bas
        if(e.getKeyCode()==40 && j.getY()<500 && j.getActions()!=3){
            modele.mvmtJoueur(0, 100);
        }
        // Flèche de gauche
        if(e.getKeyCode()==37 && j.getX()>130 && j.getActions()!=3){
            modele.mvmtJoueur(-100, 0);
        }
        // Flèche de droite
        if(e.getKeyCode()==39 && j.getX()<500 && j.getActions()!=3){
            modele.mvmtJoueur(100, 0);
        }
    }

    public void	keyReleased(KeyEvent e){}
    public void keyTyped(KeyEvent e){}
}