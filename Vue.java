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
        new VueFin(modele, frame);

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
        this.setPreferredSize(new Dimension(720, 750));
    }

    public void update() { repaint(); }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (int i = 0; i < Modele.TAILLE; i++) {
            for (int j = 0; j < Modele.TAILLE; j++) {
                Case c = modele.getCase(i, j);
                String chr = c.getImage();
                if(c.getArtefact()==TypeArtefact.TERRE) {
                    g.drawImage(new ImageIcon("Images_cases_spéciales/"+chr.charAt(1)+"_Temple_de_terre.png").getImage(), c.getX(), c.getY(), 110, 110, this);
                }else if(c.getArtefact()==TypeArtefact.AIR) {
                    g.drawImage(new ImageIcon("Images_cases_spéciales/"+chr.charAt(1)+"_Temple_de_l'air.png").getImage(), c.getX(), c.getY(), 110, 110, this);
                }else if(c.getArtefact()==TypeArtefact.EAU) {
                    g.drawImage(new ImageIcon("Images_cases_spéciales/"+chr.charAt(1)+"_Temple_de_l'eau.png").getImage(), c.getX(), c.getY(), 110, 110, this);
                }else if(c.getArtefact()==TypeArtefact.FEU) {
                    g.drawImage(new ImageIcon("Images_cases_spéciales/"+chr.charAt(1)+"_Temple_de_feu.png").getImage(), c.getX(), c.getY(), 110, 110, this);
                }else if(c.getTypeCase()==TypeCase.HELIPORT){
                    g.drawImage(new ImageIcon("Images_cases_spéciales/"+chr.charAt(1)+"_Héliport.png").getImage(), c.getX(), c.getY(), 110, 110, this);
                }else{
                    g.drawImage(new ImageIcon("Images_cases_basiques/"+chr+".png").getImage(), c.getX(), c.getY(), 110, 110, this);
                }
            }
        }
        for(int i=0; i< modele.getNbJoueurs(); i++){
            Joueur j = modele.getJoueur(i);
            if(modele.getTour()==i){
                g.drawImage(new ImageIcon("Images_joueurs/Joueur"+i+"_surbrillant.png").getImage(), j.getX(), j.getY(), 55, 55, this);
            }else{
                g.drawImage(new ImageIcon("Images_joueurs/Joueur"+i+".png").getImage(), j.getX(), j.getY(), 55, 55, this);
            }
        }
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

        Joueur joueur = modele.getJoueur(modele.getTour());

        JButton boutonAssecher = new JButton("Assécher");
        boutonAssecher.setBounds(100,350, 100, 40);
        this.add(boutonAssecher);
        boutonAssecher.addActionListener(e -> {
            if(modele.getJoueur(modele.getTour()).getActions()<3) {
                int i = (joueur.getY() - 15) / 115;
                int j = (joueur.getX() - 15) / 115;
                modele.assecher(i, j);
            }
            requestFocusInWindow();
        });

        JButton boutonHaut = new JButton("↑");
        boutonHaut.setBounds(100, 310, 100, 40);
        this.add(boutonHaut);
        boutonHaut.addActionListener(e -> {
            int i = (joueur.getY()-15)/115;
            int j = (joueur.getX()-15)/115;
            if(i-1>=0 && joueur.getActions()<3){
                modele.assecher(i-1, j);
            }
            requestFocusInWindow();
        });

        JButton boutonBas = new JButton("↓");
        boutonBas.setBounds(100, 390, 100, 40);
        this.add(boutonBas);
        boutonBas.addActionListener(e -> {
            int i = (joueur.getY()-15)/115;
            int j = (joueur.getX()-15)/115;
            if(i+1 < modele.TAILLE && joueur.getActions()<3){
                modele.assecher(i+1, j);
            }
            requestFocusInWindow();
        });

        JButton boutonDroit = new JButton("→");
        boutonDroit.setBounds(200, 350, 100, 40);
        this.add(boutonDroit);
        boutonDroit.addActionListener(e -> {
            int i = (joueur.getY()-15)/115;
            int j = (joueur.getX()-15)/115;
            if(j+1<modele.TAILLE && joueur.getActions()<3){
                modele.assecher(i, j+1);
            }
            requestFocusInWindow();
        });

        JButton boutonGauche = new JButton("←");
        boutonGauche.setBounds(0, 350, 100, 40);
        this.add(boutonGauche);
        boutonGauche.addActionListener(e -> {
            int i = (joueur.getY()-15)/115;
            int j = (joueur.getX()-15)/115;
            if(j-1>=0 && joueur.getActions()<3){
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
                g.drawImage(new ImageIcon("Images_clefs/Clef_de_feu.png").getImage(), x, y, 110, 110, this);
            }else if(modele.getJoueur(modele.getTour()).getClefs().get(i) == TypeArtefact.AIR){
                g.drawImage(new ImageIcon("Images_clefs/Clef_de_l'air.png").getImage(), x, y, 110, 110, this);
            }else if(modele.getJoueur(modele.getTour()).getClefs().get(i) == TypeArtefact.TERRE){
                g.drawImage(new ImageIcon("Images_clefs/Clef_de_terre.png").getImage(), x, y, 110, 110, this);
            }else{
                g.drawImage(new ImageIcon("Images_clefs/Clef_de_l'eau.png").getImage(), x, y, 110, 110, this);
            }
            if(x==370){
                x=25; y+=115;
            }else{
                x+=115;
            }
        }

        g.drawString("Artefacts du joueur en surbrillance :", 25, 340);
        x=25;
        y=350;
        for(int i=0; i<modele.getJoueur(modele.getTour()).getArtefacts().size(); i++) {
            if(modele.getJoueur(modele.getTour()).getArtefacts().get(i) == TypeArtefact.FEU){
                g.drawImage(new ImageIcon("Images_artefacts/Artefact_de_feu.png").getImage(), x, y, 110, 110, this);
            }else if(modele.getJoueur(modele.getTour()).getArtefacts().get(i) == TypeArtefact.AIR){
                g.drawImage(new ImageIcon("Images_artefacts/Artefact_de_l'air.png").getImage(), x, y, 110, 110, this);
            }else if(modele.getJoueur(modele.getTour()).getArtefacts().get(i) == TypeArtefact.TERRE){
                g.drawImage(new ImageIcon("Images_artefacts/Artefact_de_terre.png").getImage(), x, y, 110, 110, this);
            }else{
                g.drawImage(new ImageIcon("Images_artefacts/Artefact_de_l'eau.png").getImage(), x, y, 110, 110, this);
            }
            if(x==370){
                x=25; y+=115;
            }else{
                x+=115;
            }
        }
    }
}


class VueFin extends JPanel implements Observer{
    private Modele modele;
    private JFrame frame;
    private boolean fin;

    public VueFin(Modele modele, JFrame frame) {
        this.modele = modele;
        modele.addObserver(this);
        this.setPreferredSize(new Dimension(1510,2030));
        this.frame=frame;
        fin=false;
    }

    public void update(){
        if(!fin && (modele.perte()||modele.victoire())){
            fin = true;
            frame.getContentPane().removeAll();
            frame.add(this);
            frame.revalidate();
            frame.repaint();
        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if(modele.perte()) {
            g.drawImage(new ImageIcon("Partie_perdue.png").getImage(), 0, 0, 1510, 750, this);
        }
        if(modele.victoire()){
            g.drawImage(new ImageIcon("Partie_gagnée.png").getImage(), 0, 0, 1510, 750, this);
        }
    }
}