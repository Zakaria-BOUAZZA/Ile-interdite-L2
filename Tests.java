import org.junit.Test;
import static org.junit.Assert.*;

public class Tests {
    @Test
    public void testsFinDeTour(){
        Modele modele = new Modele();
        modele.finDeTour();
        assertEquals(1, modele.getTour());
    }

    @Test
    public void testsChercheCle(){
        Modele modele = new Modele();
        modele.chercheCle();
        assertEquals(1, modele.getJoueur(modele.getTour()).getClefs().size());
    }

    @Test
    public void testsAssecher(){
        Modele modele = new Modele();
        modele.getCase(0,0).inonde();
        assertTrue(modele.getCase(0,0).estInondee());
        modele.assecher(0,0);
        assertFalse(modele.getCase(0,0).estInondee());
    }

    @Test
    public void testsMvmtJoueur(){
        Modele modele = new Modele();
        modele.mvmtJoueur(3,1);
        assertEquals(modele.getCase(3,1), modele.getJoueur(0).getCase());
    }

    @Test
    public void testsPerte(){
        Modele modele = new Modele();
        modele.getCase(0,0).inonde();
        assertFalse(modele.perte());
        modele.getCase(0,0).submerge();
        assertTrue(modele.perte());
    }

    @Test
    public void testsActionSpéciale(){
        Modele modele = new Modele();
        Joueur j = modele.getJoueur(modele.getTour());
        modele.actionSpeciale();
        assertTrue(j.getSable()==1 || j.getHelico()==1);
    }

    @Test
    public void testsSauvetage(){
        Modele modele = new Modele();
        Joueur j = modele.getJoueur(modele.getTour());
        modele.sauvetage(true);
        assertTrue(j.sauveur());
    }
}
