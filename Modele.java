import java.util.ArrayList;
import java.util.Random;

public class Modele extends Observable {
    public static final int TAILLE=6;
    private Case[][] plateau;
    private int tour;
    private Joueur[] joueurs;
    private Case curseur;

    public Modele() {
        plateau = new Case[TAILLE][TAILLE];
        tour = 0;
        for(int i=0; i<TAILLE; i++) {
            for(int j=0; j<TAILLE; j++) {
                plateau[i][j] = new Case(i, j);
            }
        }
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

    public Case getCase(int i, int j){return plateau[i][j];}
    public Joueur getJoueur(int i){ return joueurs[i]; }
    public int getTour() { return tour;}
    public Case getCurseur(){return curseur;}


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
        if(tour==joueurs.length-1){
            tour = 0;
        }else {
            tour++;
        }
        joueurs[tour].setActions(0);
        notifyObservers();
    }

    public void chercheCle(){
        joueurs[tour].pioche();
        if(tour==joueurs.length-1){
            tour = 0;
        }else {
            tour++;
        }
        joueurs[tour].setActions(0);
        notifyObservers();
    }

    public void assecher(int i, int j){
        if(!plateau[i][j].estSubmergee()){
            plateau[i][j].asseche();
            plateau[i][j].setImage(0);
            joueurs[tour].setActions(joueurs[tour].getActions()+1);
        }
        notifyObservers();
    }

    public void mvmtJoueur(int dirX, int dirY){
        Joueur j = joueurs[tour];
        j.setCase(plateau[j.getCase().getX()+dirX][j.getCase().getY()+dirY]);
        j.setActions(j.getActions()+1);
        notifyObservers();
    }

    public void recupererArtefact(){
        TypeArtefact artefact = joueurs[tour].getCase().getArtefact();
        if(artefact!=null && joueurs[tour].echange(artefact)){
            joueurs[tour].addArtefact(artefact);
        }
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

    public int getNbJoueurs(){return joueurs.length;}

    public void curseur(int x, int y){
        int i=-1,j=-1;
        if(x>=15&&x<=125 || x>=130&&x<=240 ||x>=245&&x<=355 ||x>=360&&x<=470 ||x>=475&&x<=585 ||x>=590&&x<=700) {
            j=(x-15)/115;
        }
        if(y>=15&&y<=125 ||y>=130&&y<=240 ||y>=245&&y<=355 ||y>=360&&y<=470 ||y>=475&&y<=585 ||y>=590&&y<=700) {
            i=(y-15)/115;
        }
        if(i!=-1&&j!=-1){curseur = plateau[j][i];}
        notifyObservers();
    }

    public void actionSpeciales(){
        joueurs[tour].donneActionSpeciale();
        if(tour==joueurs.length-1){
            tour = 0;
        }else {
            tour++;
        }
        joueurs[tour].setActions(0);
        notifyObservers();
    }

    public void sauvetage(boolean b){
        joueurs[tour].setSauver(b);
        notifyObservers();
    }

    public void utiliserSacDeSable(){
        if(curseur!=null && !curseur.estSubmergee() && joueurs[tour].getSable()>0){
            curseur.asseche();
            curseur.setImage(0);
            joueurs[tour].consommeSacDeSable();
            curseur = null;
        }
        notifyObservers();
    }

    public void utiliserHelico(){
        for(int i=0; i<joueurs.length; i++){
            if(curseur!=null && !curseur.estSubmergee() && joueurs[tour].getHelico()>0 && joueurs[tour].getCase()==joueurs[i].getCase() &&
                    (joueurs[tour].sauveur() || tour==i)) {
                if(i==0){
                    joueurs[i].setCase(curseur);
                }else if(i==1) {
                    joueurs[i].setCase(curseur);
                }else if(i==2){
                    joueurs[i].setCase(curseur);
                } else {
                    joueurs[i].setCase(curseur);
                }
            }
        }
        joueurs[tour].consommeHelico();
        curseur = null;
        notifyObservers();
    }
}

enum TypeArtefact{AIR, EAU, TERRE, FEU}
enum TypeCase{TEMPLE, BASIQUE, HELIPORT}

class Case {
    protected boolean inondee, submergee;
    private final int x, y;
    private TypeArtefact artefact;
    private TypeCase typeCase;
    private String image;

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

    public int getX(){return x;}
    public int getY(){return y;}
    public boolean estInondee(){return inondee;}
    public boolean estSubmergee() {return submergee;}

    public TypeArtefact getArtefact(){return artefact;}
    public String getImage(){return image;}
    public TypeCase getTypeCase(){return typeCase;}

    public void asseche(){inondee = false;}

    public void submerge(){
        submergee = true;
        inondee = false;
    }

    public void inonde(){inondee = true;}

    public void setArtefact(TypeArtefact a){artefact=a;}
    public void setTypeCase(TypeCase c){typeCase = c;}
    public void setImage(int n){image = ""+image.charAt(0)+n;}
}


class Joueur{
    private int actions, sable, helico;
    private ArrayList<TypeArtefact> clefs, artefacts;
    private Case c;
    private boolean sauver;

    public Joueur(Case c){
        actions = 0;
        clefs = new ArrayList<>();
        artefacts = new ArrayList<>();
        this.c = c;
        sable=0;
        helico=0;
        sauver=false;
    }

    public int getActions(){return actions;}
    public ArrayList<TypeArtefact> getClefs(){return clefs;}
    public ArrayList<TypeArtefact> getArtefacts(){return artefacts;}

    public void setActions(int actions){this.actions=actions;}

    public void pioche(){
        Random rand = new Random();
        if(rand.nextBoolean()){
            int i = rand.nextInt(4);
            clefs.add(TypeArtefact.values()[i]);
        }
    }

    public boolean echange(TypeArtefact a){
        for(int i=0; i<clefs.size(); i++){
            if(clefs.get(i)==a){
                clefs.remove(i);
                actions++;
                return true;
            }
        }
        return false;
    }

    public void addArtefact(TypeArtefact a){artefacts.add(a);}

    public void donneActionSpeciale(){
        Random rand = new Random();
        int i = rand.nextInt(3);
        if(i==0){
            sable++;
        }
        if(i==1){
            helico++;
        }
    }

    public void consommeHelico(){helico--;}
    public void consommeSacDeSable(){sable--;}

    public int getSable(){return sable;}
    public int getHelico(){return helico;}

    public boolean sauveur(){return sauver;}
    public void setSauver(boolean b){ sauver=b;}

    public Case getCase(){return c;}
    public void setCase(Case c){this.c = c;}
}