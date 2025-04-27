import java.util.ArrayList;
import java.util.Random;

public class Modele extends Observable {
    // Attributs
    public static final int TAILLE=6;
    private Case[][] plateau;
    private int tour;
    private Joueur[] joueurs;
    private Case curseur;

    // Constructeur
    public Modele() {
        // Création du plateau
        plateau = new Case[TAILLE][TAILLE];
        for(int i=0; i<TAILLE; i++) {
            for(int j=0; j<TAILLE; j++) {
                plateau[i][j] = new Case(i, j);
            }
        }
        // Création des joueurs
        tour = 0;
        joueurs = new Joueur[4];
        joueurs[0] = new Joueur(plateau[0][0]);
        joueurs[1] = new Joueur(plateau[0][0]);
        joueurs[2] = new Joueur(plateau[0][0]);
        joueurs[3] = new Joueur(plateau[0][0]);
        // Temples
        int count=0;
        Random rand = new Random();
        while(count<4){
            int i = rand.nextInt(TAILLE), j = rand.nextInt(TAILLE);
            plateau[i][j].setArtefact(TypeArtefact.values()[count]);
            plateau[i][j].setTypeCase(TypeCase.TEMPLE);
            count++;
        }
        // Héliport
        count=0;
        while(count<1){
            int i = rand.nextInt(TAILLE), j = rand.nextInt(TAILLE);
            if(plateau[i][j].getTypeCase()!=TypeCase.TEMPLE) {
                plateau[i][j].setTypeCase(TypeCase.HELIPORT);
                count++;
            }
        }
        curseur = null;
    }

    // Guetters
    public Case getCase(int i, int j){return plateau[i][j];}
    public Joueur getJoueur(int i){ return joueurs[i]; }
    public int getNbJoueurs(){return joueurs.length;}
    public int getTour() { return tour;}
    public Case getCurseur(){return curseur;}

    // Passe au joueur suivant
    public void finDeTour(){
        joueurs[tour].setActions(0);
        if(tour==joueurs.length-1){
            tour = 0;
        }else {
            tour++;
        }
        curseur = null;
        notifyObservers();
    }

    // Comportement n°1 d'une fin de tour
    public void inonder() {
        int count = 0;
        while (count < 3) {
            Random r = new Random();
            int i = r.nextInt(TAILLE);
            int j = r.nextInt(TAILLE);
            count++;
            if(plateau[i][j].estInondee() || plateau[i][j].estSubmergee()) {
                plateau[i][j].submerge();
                plateau[i][j].setImage(2);
            }else{
                plateau[i][j].inonde();
                plateau[i][j].setImage(1);
            }
        }
        notifyObservers();
    }

    // Comportement n°2 d'une fin de tour
    public void chercheCle(){
        joueurs[tour].pioche();
        notifyObservers();
    }

    // Asséche une case pour les boutons assécher
    public void assecher(int dirX, int dirY){
        int x = joueurs[tour].getCase().getX();
        int y = joueurs[tour].getCase().getY();
        if(joueurs[tour].getActions()<3 && x+dirX>=0 && x+dirX<TAILLE && y+dirY>=0 && y+dirY<TAILLE && plateau[x+dirX][y+dirY].estInondee()){
            plateau[x+dirX][y+dirY].asseche();
            plateau[x+dirX][y+dirY].setImage(0);
            joueurs[tour].setActions(joueurs[tour].getActions()+1);
        }
        curseur = null;
        notifyObservers();
    }

    // Le joueur se déplace sur une autre case
    public void mvmtJoueur(int dirX, int dirY){
        Joueur j = joueurs[tour];
        j.setCase(plateau[j.getCase().getX()+dirX][j.getCase().getY()+dirY]);
        j.setActions(j.getActions()+1);
        curseur = null;
        notifyObservers();
    }

    // Joueur récupère 1 artefact
    public void recupererArtefact(){
        TypeArtefact artefact = joueurs[tour].getCase().getArtefact();
        if(artefact!=null && joueurs[tour].echange(artefact)){
            joueurs[tour].addArtefact(artefact);
        }
        curseur = null;
        notifyObservers();
    }

    public boolean perte(){
        for(int i=0; i<joueurs.length; i++){
            if(joueurs[i].getCase().estSubmergee()){return true;}
        }
        for(int i=0; i<TAILLE; i++) {
            for(int j=0; j<TAILLE; j++) {
                if(plateau[i][j].getTypeCase()==TypeCase.HELIPORT && plateau[i][j].estSubmergee()){
                    return true;
                }
            }
        }
        return false;
    }
    public boolean victoire(){
        for(int i=0; i<TAILLE; i++) {
            for(int j=0; j<TAILLE; j++) {
                if(plateau[i][j].getTypeCase()==TypeCase.HELIPORT){
                    for(int z=0; z<joueurs.length; z++){
                        if(joueurs[z].getCase()!=plateau[i][j] || joueurs[z].getArtefacts().size()<4){return false;}
                    }
                }
            }
        }
        return true;
    }

    // Trouver si possible une case séléctionnée (bonus)
    public void curseur(int x, int y){
        int i=-1,j=-1;
        if(x>=15&&x<=125 || x>=130&&x<=240 ||x>=245&&x<=355 ||x>=360&&x<=470 ||x>=475&&x<=585 ||x>=590&&x<=700) {
            j=(x-15)/115;
        }
        if(y>=15&&y<=125 ||y>=130&&y<=240 ||y>=245&&y<=355 ||y>=360&&y<=470 ||y>=475&&y<=585 ||y>=590&&y<=700) {
            i=(y-15)/115;
        }
        if(i!=-1&&j!=-1 && plateau[i][j]!=curseur){
            curseur = plateau[i][j];
        }else{
            curseur=null;
        }
        notifyObservers();
    }

    // Octroie 1 action spéciale quelconque = 3ème comportement d'1 fin de tour (bonus)
    public void actionSpeciale(){
        joueurs[tour].donneActionSpeciale();
        notifyObservers();
    }

    // Le joueur sauve ses amis (bonus)
    public void sauvetage(boolean b){
        joueurs[tour].setSauver(b);
        notifyObservers();
    }

    // Le joueur utilise 1 sac de sable (bonus)
    public void utiliserSacDeSable(){
        if(curseur!=null && !curseur.estSubmergee() && joueurs[tour].getSable()>0){
            curseur.asseche();
            curseur.setImage(0);
            joueurs[tour].consommeSacDeSable();
        }
        curseur = null;
        notifyObservers();
    }

    // Le joueur utilise 1 hélico (bonus)
    public void utiliserHelico(){
        Case depart = joueurs[tour].getCase();
        if(curseur!=null && !curseur.estSubmergee() && joueurs[tour].getHelico()>0){
            for(int i=0; i<joueurs.length; i++){
                if(depart==joueurs[i].getCase() && (joueurs[tour].sauveur() || tour==i)) {
                    joueurs[i].setCase(curseur);
                }
            }
            joueurs[tour].consommeHelico();
        }
        curseur = null;
        notifyObservers();
    }
}


enum TypeArtefact{AIR, EAU, TERRE, FEU}
enum TypeCase{TEMPLE, BASIQUE, HELIPORT}


class Case {
    // Attributs
    protected boolean inondee, submergee;
    private final int x, y;
    private TypeArtefact artefact;
    private TypeCase typeCase;
    private String image;

    // Constructeur
    public Case(int x, int y) {
        this.inondee = false;
        this.submergee = false;
        this.x = x;
        this.y = y;
        artefact = null;
        typeCase = TypeCase.BASIQUE;
        Random rand = new Random();
        image = rand.nextInt(6)+"0";
    }

    // Guetters
    public int getX(){return x;}
    public int getY(){return y;}
    public boolean estInondee(){return inondee;}
    public boolean estSubmergee() {return submergee;}
    public TypeArtefact getArtefact(){return artefact;}
    public String getImage(){return image;}
    public TypeCase getTypeCase(){return typeCase;}

    // Setters
    public void setArtefact(TypeArtefact a){artefact=a;}
    public void setTypeCase(TypeCase c){typeCase = c;}
    public void setImage(int n){image = ""+image.charAt(0)+n;}
    public void asseche(){inondee = false;}
    public void inonde(){inondee = true;}

    // Submerge la case
    public void submerge(){
        submergee = true;
        inondee = false;
    }
}


class Joueur{
    // Attributs
    private int actions, sable, helico;
    private ArrayList<TypeArtefact> clefs, artefacts;
    private Case c;
    private boolean sauver;

    // Constructeur
    public Joueur(Case c){
        actions = 0;
        clefs = new ArrayList<>();
        artefacts = new ArrayList<>();
        this.c = c;
        sable=0;
        helico=0;
        sauver=false;
    }

    // Guetters
    public Case getCase(){return c;}
    public int getActions(){return actions;}
    public ArrayList<TypeArtefact> getClefs(){return clefs;}
    public ArrayList<TypeArtefact> getArtefacts(){return artefacts;}
    public boolean sauveur(){return sauver;}
    public int getSable(){return sable;}
    public int getHelico(){return helico;}

    // Setters
    public void setActions(int actions){this.actions=actions;}
    public void setCase(Case c){this.c = c;}

    // Ajoute 1 clé de type aléatoire
    public void pioche(){
        Random rand = new Random();
        int i = rand.nextInt(4);
        clefs.add(TypeArtefact.values()[i]);
    }

    // Ajoute 1 artefact aux possessions du joueur
    public void addArtefact(TypeArtefact a){artefacts.add(a);}

    // Echange 1 clé avec un artefact correspondant
    public boolean echange(TypeArtefact a){
        for(int i=0; i<clefs.size(); i++){
            if(clefs.get(i)==a && actions<3){
                clefs.remove(i);
                actions++;
                return true;
            }
        }
        return false;
    }

    // Ajoute 1 action spéciale (bonus)
    public void donneActionSpeciale(){
        Random rand = new Random();
        if(rand.nextBoolean()){
            sable++;
        }else{
            helico++;
        }
    }

    // Consommation d'1 action spéciale (bonus)
    public void consommeHelico(){helico--;}
    public void consommeSacDeSable(){sable--;}

    // Le joueur veut sauver ses amis avec l'hélico (bonus)
    public void setSauver(boolean b){ sauver=b;}
}