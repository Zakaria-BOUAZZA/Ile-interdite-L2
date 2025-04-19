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
    public static final int TAILLE=6;
    private Case[][] plateau;
    private int casesSauvables, tour;
    private Joueur[] joueurs;

    public Modele() {
        plateau = new Case[TAILLE][TAILLE];
        casesSauvables = 36;
        joueurs = new Joueur[2];
        joueurs[0] = new Joueur(45, 45);
        joueurs[1] = new Joueur(85, 45);
        tour = 0;
        for(int i=0; i<TAILLE; i++) {
            for(int j=0; j<TAILLE; j++) {
                plateau[i][j] = new Case(30+j*100, 30+i*100);
            }
        }
    }

    public Case getCase(int i, int j){return plateau[i][j];}
    public Joueur getJoueur(int i){ return joueurs[i]; }
    public int getTour() { return tour;}

    public void inonder() {
        if(casesSauvables>=3) {
            int count = 0;
            while (count < 3) {
                Random r = new Random();
                int i = r.nextInt(TAILLE);
                int j = r.nextInt(TAILLE);
                if (plateau[i][j].getNiveauEau()<10) {
                    count++;
                    plateau[i][j].setNiveauEau(plateau[i][j].getNiveauEau()+2);
                    if(plateau[i][j].getNiveauEau()==10){
                        casesSauvables--;
                    }
                }
            }
        }
        if(tour==joueurs.length-1){
            tour = 0;
        }else {
            tour++;
        }
        joueurs[tour].setActions(0);
        notifyObservers();
    }

    public void assecher(int i, int j){
        if(plateau[i][j].getNiveauEau()<10 && plateau[i][j].getNiveauEau()>0){
            plateau[i][j].setNiveauEau(plateau[i][j].getNiveauEau()-2);
            joueurs[tour].setActions(joueurs[tour].getActions()+1);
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
    protected int niveauEau;
    private final int x, y;

    public Case(int x, int y) {
        this.niveauEau = 0;
        this.x = x;
        this.y = y;
    }

    public int getX(){return x;}
    public int getY(){return y;}
    public int getNiveauEau(){return niveauEau;}

    public void setNiveauEau(int n){niveauEau=n;}
}


class Joueur{
    private int x, y, actions;

    public Joueur(int x, int y){
        this.x = x;
        this.y = y;
        actions = 0;
    }

    public int getX(){return x;}
    public int getY(){return y;}
    public int getActions(){return actions;}

    public void setX(int x){this.x=x;}
    public void setY(int y){this.y=y;}
    public void setActions(int actions){this.actions=actions;}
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
        super.paintComponent(g);
        for (int i = 0; i < Modele.TAILLE; i++) {
            for (int j = 0; j < Modele.TAILLE; j++) {
                Case c = modele.getCase(i, j);
                if(c.getNiveauEau()==10) {
                    g.setColor(Color.RED);
                }else if(c.getNiveauEau()>0){
                    g.setColor(Color.BLUE);
                }else{
                    g.setColor(Color.WHITE);
                }
                g.fillRect(c.getX(), c.getY(), 80, 80);
            }
        }
        g.setColor(Color.BLACK);
        g.fillOval(modele.getJoueur(0).getX(),modele.getJoueur(0).getY(), 10, 10);
        g.setColor(Color.GREEN);
        g.fillOval(modele.getJoueur(1).getX(),modele.getJoueur(1).getY(), 10, 10);
    }
}


class VueCommandes extends JPanel implements Observer{
    private Modele modele;

    public VueCommandes(Modele modele) {
        this.modele = modele;
        modele.addObserver(this);

        Controleur ctrl = new Controleur(modele);
        this.setFocusable(true);
        this.addKeyListener(ctrl);

        this.setLayout(null);
        this.setPreferredSize(new Dimension(300, 640));

        JButton boutonFinDeTour = new JButton("Fin de tour");
        boutonFinDeTour.setBounds(100, 110, 100, 40);
        this.add(boutonFinDeTour);
        boutonFinDeTour.addActionListener(e -> {
            modele.inonder();
            requestFocusInWindow();
        });

        JButton boutonAssecher = new JButton("Assécher");
        boutonAssecher.setBounds(100,250, 100, 40);
        this.add(boutonAssecher);
        boutonAssecher.addActionListener(e -> {
            if(modele.getJoueur(modele.getTour()).getActions()<3) {
                int i = (modele.getJoueur(modele.getTour()).getY() - 30) / 100;
                int j = (modele.getJoueur(modele.getTour()).getX() - 30) / 100;
                modele.assecher(i, j);
            }
            requestFocusInWindow();
        });

        JButton boutonHaut = new JButton("↑");
        boutonHaut.setBounds(100, 210, 100, 40);
        this.add(boutonHaut);
        boutonHaut.addActionListener(e -> {
            int i = (modele.getJoueur(modele.getTour()).getY()-30)/100;
            int j = (modele.getJoueur(modele.getTour()).getX()-30)/100;
            if(i-1>=0 && modele.getJoueur(modele.getTour()).getActions()<3){
                modele.assecher(i-1, j);
            }
            requestFocusInWindow();
        });

        JButton boutonBas = new JButton("↓");
        boutonBas.setBounds(100, 290, 100, 40);
        this.add(boutonBas);
        boutonBas.addActionListener(e -> {
            int i = (modele.getJoueur(modele.getTour()).getY()-30)/100;
            int j = (modele.getJoueur(modele.getTour()).getX()-30)/100;
            if(i+1 < modele.TAILLE && modele.getJoueur(modele.getTour()).getActions()<3){
                modele.assecher(i+1, j);
            }
            requestFocusInWindow();
        });

        JButton boutonDroit = new JButton("→");
        boutonDroit.setBounds(200, 250, 100, 40);
        this.add(boutonDroit);
        boutonDroit.addActionListener(e -> {
            int i = (modele.getJoueur(modele.getTour()).getY()-30)/100;
            int j = (modele.getJoueur(modele.getTour()).getX()-30)/100;
            if(j+1<modele.TAILLE && modele.getJoueur(modele.getTour()).getActions()<3){
                modele.assecher(i, j+1);
            }
            requestFocusInWindow();
        });

        JButton boutonGauche = new JButton("←");
        boutonGauche.setBounds(0, 250, 100, 40);
        this.add(boutonGauche);
        boutonGauche.addActionListener(e -> {
            int i = (modele.getJoueur(modele.getTour()).getY()-30)/100;
            int j = (modele.getJoueur(modele.getTour()).getX()-30)/100;
            if(j-1>=0 && modele.getJoueur(modele.getTour()).getActions()<3){
                modele.assecher(i, j-1);
            }
            requestFocusInWindow();
        });
    }

    public void update(){repaint();}

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawString("Tour : joueur n°"+modele.getTour(), 100, 40);
        g.drawString("Nb actions restantes : "+(3-modele.getJoueur(modele.getTour()).getActions()), 80, 60);
    }
}


class Controleur implements KeyListener {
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