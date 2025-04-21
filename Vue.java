import javax.swing.*;
import java.awt.*;

public class Vue {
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