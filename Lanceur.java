import java.util.ArrayList;

public class Lanceur{
    public static void main(String[] args) {
        Plateau p = new Plateau();
        Vue v = new Vue(p);
        while(true){
            v.maj();
        }
    }
}