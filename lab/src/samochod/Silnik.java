package lab.src.samochod;

public class Silnik {
    public int maxObroty = 4000;
    public int obroty = 0;

    void uruchom(){
        obroty = 1000;
    }

    void zatrzymaj(){
        obroty = 0;
    }
}
