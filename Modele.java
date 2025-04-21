import java.util.Random;

public class Modele extends Observable {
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