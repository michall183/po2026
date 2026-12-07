package agh.po.symulator;

public class Samochod {
    private Silnik silnik;
    private SkrzyniaBiegow skrzyniaBiegow;
    private Sprzenglo sprzenglo;

    public Samochod(Silnik silnik, SkrzyniaBiegow skrzyniaBiegow, Sprzenglo sprzenglo){
        this.silnik = silnik;
        this.skrzyniaBiegow = skrzyniaBiegow;
        this.sprzenglo = sprzenglo;
    }
    public void wlacz(){
        this.silnik.uruchom();
    }

    public void wylacz(){
        this.silnik.zatrzymaj();
    }

}
