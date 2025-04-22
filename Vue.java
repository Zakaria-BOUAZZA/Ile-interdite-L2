import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class Vue {
    private JFrame frame;
    private VuePlateau plateau;
    private VueCommandes commandes;
    private VueJoueurs joueurs;

    public Vue(Modele modele) {
        frame = new JFrame();
        frame.setTitle("Ile interdite");

        frame.setLayout(new FlowLayout());

        plateau = new VuePlateau(modele);
        frame.add(plateau);
        commandes = new VueCommandes(modele);
        frame.add(commandes);
        joueurs = new VueJoueurs(modele);
        frame.add(joueurs);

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

        Dimension dim = new Dimension(720, 750);
        this.setPreferredSize(dim);
    }

    public void update() { repaint(); }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (int i = 0; i < Modele.TAILLE; i++) {
            for (int j = 0; j < Modele.TAILLE; j++) {
                Case c = modele.getCase(i, j);
                if(c.estSubmergee()) {
                    g.setColor(Color.RED);
                }else if(c.estInondee()){
                    g.setColor(Color.BLUE);
                }else{
                    g.setColor(Color.WHITE);
                }
                if(c.getArtefact()==TypeArtefact.TERRE) {
                    g.drawImage(new ImageIcon("Temple_de_terre.png").getImage(), c.getX(), c.getY(), 110, 110, this);
                }else if(c.getArtefact()==TypeArtefact.AIR) {
                    g.drawImage(new ImageIcon("Temple_de_l'air.png").getImage(), c.getX(), c.getY(), 110, 110, this);
                }else if(c.getArtefact()==TypeArtefact.EAU) {
                    g.drawImage(new ImageIcon("Temple_de_l'eau.png").getImage(), c.getX(), c.getY(), 110, 110, this);
                }else if(c.getArtefact()==TypeArtefact.FEU) {
                    g.drawImage(new ImageIcon("Temple_de_feu.png").getImage(), c.getX(), c.getY(), 110, 110, this);
                }else if(c.getTypeCase()==TypeCase.HELIPORT){
                    g.drawImage(new ImageIcon("Héliport.png").getImage(), c.getX(), c.getY(), 110, 110, this);
                }else{
                    g.drawImage(new ImageIcon(c.getN()+".png").getImage(), c.getX(), c.getY(), 110, 110, this);
                }
            }
        }
        g.setColor(Color.BLACK);
        g.fillOval(modele.getJoueur(0).getX(),modele.getJoueur(0).getY(), 15, 15);
        g.setColor(Color.GREEN);
        g.fillOval(modele.getJoueur(1).getX(),modele.getJoueur(1).getY(), 15, 15);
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
            Random rand = new Random();
            if(rand.nextBoolean()) {
                modele.chercheCle();
            }else{
                modele.inonder();
            }
            requestFocusInWindow();
        });

        JButton recupArtefact = new JButton("Récupérer un artefact");
        recupArtefact.setBounds(60, 210, 175, 40);
        this.add(recupArtefact);
        recupArtefact.addActionListener(e -> {
            modele.recupererArtefact();
            requestFocusInWindow();
        });

        JButton boutonAssecher = new JButton("Assécher");
        boutonAssecher.setBounds(100,350, 100, 40);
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
        boutonHaut.setBounds(100, 310, 100, 40);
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
        boutonBas.setBounds(100, 390, 100, 40);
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
        boutonDroit.setBounds(200, 350, 100, 40);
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
        boutonGauche.setBounds(0, 350, 100, 40);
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
        g.setFont(new Font("Arial", Font.BOLD, 15));
        g.drawString("Tour : joueur n°"+modele.getTour(), 100, 40);
        g.drawString("Nb actions restantes : "+(3-modele.getJoueur(modele.getTour()).getActions()), 80, 60);
    }
}


class VueJoueurs extends JPanel implements Observer{
    private Modele modele;

    public VueJoueurs(Modele modele) {
        this.modele = modele;
        modele.addObserver(this);
        this.setLayout(null);

        this.setPreferredSize(new Dimension(490, 640));
    }

    public void update(){repaint();}

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setFont(new Font("Arial", Font.BOLD, 15));
        g.drawString("Clefs du joueur en surbrillance :", 25, 40);
        int x=25, y=50;
        for(int i=0; i<modele.getJoueur(modele.getTour()).getClefs().size(); i++) {
            if(modele.getJoueur(modele.getTour()).getClefs().get(i) == TypeArtefact.FEU){
                g.drawImage(new ImageIcon("Clef_de_feu.png").getImage(), x, y, 110, 110, this);
            }else if(modele.getJoueur(modele.getTour()).getClefs().get(i) == TypeArtefact.AIR){
                g.drawImage(new ImageIcon("Clef_de_l'air.png").getImage(), x, y, 110, 110, this);
            }else if(modele.getJoueur(modele.getTour()).getClefs().get(i) == TypeArtefact.TERRE){
                g.drawImage(new ImageIcon("Clef_de_terre.png").getImage(), x, y, 110, 110, this);
            }else{
                g.drawImage(new ImageIcon("Clef_de_l'eau.png").getImage(), x, y, 110, 110, this);
            }
            if(x==370){
                x=25; y+=115;
            }else{
                x+=115;
            }
        }

        g.drawString("Artefacts du joueur en surbrillance :", 25, 240);
        for(int i=0; i<modele.getJoueur(modele.getTour()).getArtefacts().size(); i++) {
            g.setColor(Color.WHITE);
            g.fillRect(25+100*i, 250, 80, 80);
            g.setColor(Color.BLACK);
            //g.drawString(modele.getJoueur(modele.getTour()).getArtefacts().get(i), 30+100*i, 290);
        }
    }
}