import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Random;

class ControleurFinDeTour implements ActionListener {
    private Plateau p;

    public ControleurFinDeTour(Plateau p){
        this.p = p;
    }

    public void actionPerformed(ActionEvent e) {
        int count = 0;
        if(p.getCasesSeches() >= 3){
            while(count != 3){
                Random r = new Random();
                int i = r.nextInt(p.taille), j = r.nextInt(p.taille);
                Case c = p.getCase(i, j);
                if(!c.getInonde()){
                    count++;
                    c.inonder();
                    p.setCasesSeches(p.getCasesSeches() - 1);
                }
            }
        }
        p.getJoueurs()[p.getTour()].setActions(0);
        if(p.getTour() == p.getJoueurs().length-1){
            p.setTour(0);
        }else{
            p.setTour(p.getTour()+1);
        }
    }
}