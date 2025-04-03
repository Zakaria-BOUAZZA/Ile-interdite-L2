public class Plateau {
    public static final int taille = 6;
    private Case[][] plateau;
    private int casesSeches, tour;
    private Joueur[] joueurs;

    public Plateau(){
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
    public int getTour(){ return tour; }
    public Case getCase(int i, int j) { return plateau[i][j]; }
    public int getCasesSeches(){ return casesSeches;}
    public Joueur[] getJoueurs(){ return joueurs; }

    // Setters
    public void setCasesSeches(int n){ casesSeches = n; }
    public void setTour(int n){ tour = n; }
}


class Case {
    //Attributs
    private int x, y;
    private boolean inonde;

    // Constructeur
    public Case(int x, int y){
        this.x = x;
        this.y = y;
        inonde = false;
    }

    // Getters
    public int getX(){ return x; }
    public int getY(){ return y; }
    public boolean getInonde(){
        return inonde;
    }

    // Setters
    public void inonder(){
        inonde = true;
    }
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