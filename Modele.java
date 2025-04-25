import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Random;

public class Modele extends Observable {
    public static final int TAILLE=6;
    private Case[][] plateau;
    private int tour;
    private Joueur[] joueurs;

    public Modele() {
        plateau = new Case[TAILLE][TAILLE];
        joueurs = new Joueur[4];
        joueurs[0] = new Joueur(15, 15);
        joueurs[1] = new Joueur(70, 15);
        joueurs[2] = new Joueur(15, 70);
        joueurs[3] = new Joueur(70, 70);
        tour = 0;
        for(int i=0; i<TAILLE; i++) {
            for(int j=0; j<TAILLE; j++) {
                plateau[i][j] = new Case(15+j*115, 15+i*115);
            }
        }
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
    }

    public Case getCase(int i, int j){return plateau[i][j];}
    public Joueur getJoueur(int i){ return joueurs[i]; }
    public int getTour() { return tour;}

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
        j.setX(j.getX()+dirX);
        j.setY(j.getY()+dirY);
        j.setActions(j.getActions()+1);
        notifyObservers();
    }

    public void recupererArtefact(){
        int i = (joueurs[tour].getY() - 15) / 115;
        int j = (joueurs[tour].getX() - 15) / 115;
        TypeArtefact artefact = plateau[i][j].getArtefact();
        if(artefact!=null && joueurs[tour].echange(artefact)){
            joueurs[tour].addArtefact(artefact);
        }
        notifyObservers();
    }

    public boolean perte(){
        for(int i=0; i<joueurs.length; i++){
            int j = (joueurs[i].getY() - 15) / 115;
            int k = (joueurs[i].getX() - 15) / 115;
            if(plateau[j][k].estSubmergee()){return true;}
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
                        int l = (joueurs[z].getY() - 15) / 115;
                        int m = (joueurs[z].getX() - 15) / 115;
                        if(l!=i || m!=j || joueurs[z].getArtefacts().size()<4){return false;}
                    }
                }
            }
        }
        return true;
    }

    public int getNbJoueurs(){return joueurs.length;}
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
    private int x, y, actions;
    private ArrayList<TypeArtefact> clefs, artefacts;

    public Joueur(int x, int y){
        this.x = x;
        this.y = y;
        actions = 0;
        clefs = new ArrayList<>();
        artefacts = new ArrayList<>();
    }

    public int getX(){return x;}
    public int getY(){return y;}
    public int getActions(){return actions;}
    public ArrayList<TypeArtefact> getClefs(){return clefs;}
    public ArrayList<TypeArtefact> getArtefacts(){return artefacts;}

    public void setX(int x){this.x=x;}
    public void setY(int y){this.y=y;}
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
}