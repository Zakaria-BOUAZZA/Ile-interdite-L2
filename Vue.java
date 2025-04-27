import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class Vue {
    // Attributs
    private JFrame frame;
    private VuePlateau plateau;
    private VueCommandes commandes;
    private VueJoueurs joueurs;

    // Constructeur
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
    // Attribut
    private Modele modele;

    // Constructeur
    public VuePlateau(Modele modele) {
        this.modele = modele;
        this.addMouseListener(new Curseur(modele));
        modele.addObserver(this);
        this.setPreferredSize(new Dimension(720, 750));
    }

    public void update() { repaint(); }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Affiche les cases
        for (int i = 0; i < Modele.TAILLE; i++) {
            for (int j = 0; j < Modele.TAILLE; j++) {
                Case c = modele.getCase(i, j);
                String chr = c.getImage();
                if(c.getArtefact()==TypeArtefact.TERRE) {
                    g.drawImage(new ImageIcon("Images_cases_spéciales/"+chr.charAt(1)+"_Temple_de_terre.png").getImage(), 15+115*c.getY(), 15+115*c.getX(), 110, 110, this);
                }else if(c.getArtefact()==TypeArtefact.AIR) {
                    g.drawImage(new ImageIcon("Images_cases_spéciales/"+chr.charAt(1)+"_Temple_de_l'air.png").getImage(), 15+115*c.getY(), 15+115*c.getX(), 110, 110, this);
                }else if(c.getArtefact()==TypeArtefact.EAU) {
                    g.drawImage(new ImageIcon("Images_cases_spéciales/"+chr.charAt(1)+"_Temple_de_l'eau.png").getImage(), 15+115*c.getY(), 15+115*c.getX(), 110, 110, this);
                }else if(c.getArtefact()==TypeArtefact.FEU) {
                    g.drawImage(new ImageIcon("Images_cases_spéciales/"+chr.charAt(1)+"_Temple_de_feu.png").getImage(), 15+115*c.getY(), 15+115*c.getX(), 110, 110, this);
                }else if(c.getTypeCase()==TypeCase.HELIPORT){
                    g.drawImage(new ImageIcon("Images_cases_spéciales/"+chr.charAt(1)+"_Héliport.png").getImage(), 15+115*c.getY(), 15+115*c.getX(), 110, 110, this);
                }else{
                    g.drawImage(new ImageIcon("Images_cases_basiques/"+chr+".png").getImage(), 15+115*c.getY(), 15+115*c.getX(), 110, 110, this);
                }
            }
        }
        // Affiche les joueurs
        int decX=15, decY=15;
        for(int i=0; i< modele.getNbJoueurs(); i++){
            if(i==1){decY+=55;}
            if(i==2){decY-=55;decX+=55;}
            if(i==3){decY+=55;}
            Joueur j = modele.getJoueur(i);
            if(modele.getTour()==i){
                g.drawImage(new ImageIcon("Images_joueurs/Joueur"+i+"_surbrillant.png").getImage(), 115*j.getCase().getY()+decY, 115*j.getCase().getX()+decX, 55, 55, this);
            }else{
                g.drawImage(new ImageIcon("Images_joueurs/Joueur"+i+".png").getImage(), 115*j.getCase().getY()+decY, 115*j.getCase().getX()+decX, 55, 55, this);
            }
        }
        // Affiche la case séléctionnée
        if(modele.getCurseur()!=null){
            Case c = modele.getCurseur();
            g.setColor(Color.BLACK);
            g.drawRect(15+115*c.getY(), 15+115*c.getX(), 110, 110);
        }
    }
}


class VueCommandes extends JPanel implements Observer{
    // Attribut
    private Modele modele;

    // Constructeur
    public VueCommandes(Modele modele) {
        this.modele = modele;
        modele.addObserver(this);

        Controleur ctrl = new Controleur(modele);
        this.setFocusable(true);
        this.addKeyListener(ctrl);

        this.setLayout(null);
        this.setPreferredSize(new Dimension(300, 750));

        // Bouton fin de tour
        JButton boutonFinDeTour = new JButton("Fin de tour");
        boutonFinDeTour.setBounds(100, 85, 100, 40);
        this.add(boutonFinDeTour);
        boutonFinDeTour.addActionListener(e -> {
            Random rand = new Random();
            int i = rand.nextInt(4);
            if(i==0){modele.chercheCle();}
            if(i==1){modele.inonder();}
            if(i==2){modele.actionSpeciale();}
            modele.finDeTour();
            requestFocusInWindow();
        });

        // Bouton pour récupérer 1 artefact
        JButton recupArtefact = new JButton("Récupérer un artefact");
        recupArtefact.setBounds(60, 160, 175, 40);
        this.add(recupArtefact);
        recupArtefact.addActionListener(e -> {
            modele.recupererArtefact();
            requestFocusInWindow();
        });

        Joueur joueur = modele.getJoueur(modele.getTour());

        // Bouton pour assécher 1 case
        JButton boutonAssecher = new JButton("Assécher");
        boutonAssecher.setBounds(100,275, 100, 40);
        this.add(boutonAssecher);
        boutonAssecher.addActionListener(e -> {
            if(joueur.getActions()<3) {
                Case c = joueur.getCase();
                modele.assecher(c.getX(), c.getY());
            }
            requestFocusInWindow();
        });

        // Bouton pour assécher 1 case
        JButton boutonHaut = new JButton("↑");
        boutonHaut.setBounds(100, 235, 100, 40);
        this.add(boutonHaut);
        boutonHaut.addActionListener(e -> {
            Case c = joueur.getCase();
            if(c.getX()>0 && joueur.getActions()<3){
                modele.assecher(c.getX()-1, c.getY());
            }
            requestFocusInWindow();
        });

        // Bouton pour assécher 1 case
        JButton boutonBas = new JButton("↓");
        boutonBas.setBounds(100, 315, 100, 40);
        this.add(boutonBas);
        boutonBas.addActionListener(e -> {
            Case c = joueur.getCase();
            if(c.getX() < modele.TAILLE-1 && joueur.getActions()<3){
                modele.assecher(c.getX()+1, c.getY());
            }
            requestFocusInWindow();
        });

        // Bouton pour assécher 1 case
        JButton boutonDroit = new JButton("→");
        boutonDroit.setBounds(200, 275, 100, 40);
        this.add(boutonDroit);
        boutonDroit.addActionListener(e -> {
            Case c = joueur.getCase();
            if(c.getY()<modele.TAILLE-1 && joueur.getActions()<3){
                modele.assecher(c.getX(), c.getY()+1);
            }
            requestFocusInWindow();
        });

        // Bouton pour assécher 1 case
        JButton boutonGauche = new JButton("←");
        boutonGauche.setBounds(0, 275, 100, 40);
        this.add(boutonGauche);
        boutonGauche.addActionListener(e -> {
            Case c = joueur.getCase();
            if(c.getY()>0 && joueur.getActions()<3){
                modele.assecher(c.getX(), c.getY()-1);
            }
            requestFocusInWindow();
        });

        // Bouton pour le sac de sable (bonus)
        JButton sacDeSable = new JButton("Sac de sable");
        sacDeSable.setBounds(90, 500, 125, 40);
        this.add(sacDeSable);
        sacDeSable.addActionListener(e -> {
            modele.utiliserSacDeSable();
            requestFocusInWindow();
        });

        // Bouton pour sauver ses amis avec l'hélico (bonus)
        JButton OUI = new JButton("OUI");
        OUI.setBounds(75, 590, 75, 40);
        this.add(OUI);
        OUI.addActionListener(e -> {
            modele.sauvetage(true);
            requestFocusInWindow();
        });

        // Bouton pour ne pas sauver ses amis avec l'hélico (bonus)
        JButton NON = new JButton("NON");
        NON.setBounds(175, 590, 75, 40);
        this.add(NON);
        NON.addActionListener(e -> {
            modele.sauvetage(false);
            requestFocusInWindow();
        });

        // Bouton pour se sauver avec l'hélico (bonus)
        JButton helico = new JButton("Hélicoptère");
        helico.setBounds(100, 650, 100, 40);
        this.add(helico);
        helico.addActionListener(e -> {
            modele.utiliserHelico();
            requestFocusInWindow();
        });
    }

    public void update(){repaint();}

    // Affichage informations du joueurs (actions restantes, ...)
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setFont(new Font("Arial", Font.BOLD, 15));
        g.drawString("Tour : joueur n°"+modele.getTour(), 90, 30);
        g.drawString("Nb actions restantes : "+(3-modele.getJoueur(modele.getTour()).getActions()), 65, 50);

        g.drawString("Actions spéciales restantes :", 45, 425);
        g.drawString(modele.getJoueur(modele.getTour()).getSable() +" sac de sable", 90, 445);
        g.drawString(modele.getJoueur(modele.getTour()).getHelico()+" hélicoptère", 90, 465);
        String choix;
        if(modele.getJoueur(modele.getTour()).sauveur()){ choix = "OUI";
        }else{ choix="NON";}
        g.drawString("Sauver ses amis avec l'hélico ? : "+choix, 20, 575);
    }
}


class VueJoueurs extends JPanel implements Observer{
    // Attribut
    private Modele modele;

    // Constructeur
    public VueJoueurs(Modele modele) {
        this.modele = modele;
        modele.addObserver(this);
        this.setLayout(null);
        this.setPreferredSize(new Dimension(490, 640));
    }

    public void update(){repaint();}

    // Affiche les clés et artefacts du joueur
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
    // Attributs
    private Modele modele;
    private JFrame frame;
    private boolean fin;

    // Constructeur
    public VueFin(Modele modele, JFrame frame) {
        this.modele = modele;
        modele.addObserver(this);
        this.setPreferredSize(new Dimension(1510,2030));
        this.frame=frame;
        fin=false;
    }

    // Réglages pour l'affichage de fin
    public void update(){
        if(!fin && (modele.perte()||modele.victoire())){
            fin = true;
            frame.getContentPane().removeAll();
            frame.add(this);
            frame.revalidate();
            frame.repaint();
        }
    }

    // Affichage de fin (victoire ou défaite)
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