package agh.po.symulator;

import java.util.ArrayList;
import java.util.List;

public class Samochod extends Thread {
    private Silnik silnik;
    private SkrzyniaBiegow skrzynia;
    private Sprzeglo sprzeglo;
    private Pozycja pozycja;
    private boolean stanWlaczenia;

    private volatile Pozycja cel;
    private final List<SamochodListener> listeners = new ArrayList<>();

    public Samochod(Silnik silnik, SkrzyniaBiegow skrzynia, Sprzeglo sprzeglo, Pozycja pozycja) {
        this.silnik = silnik;
        this.skrzynia = skrzynia;
        this.sprzeglo = sprzeglo;
        this.pozycja = pozycja;
        this.stanWlaczenia = false;

        setDaemon(true);
        start();
    }

    // --- Wzorzec Obserwator ---
    public void addListener(SamochodListener l) {
        if (!listeners.contains(l)) {
            listeners.add(l);
        }
    }

    public void removeListener(SamochodListener l) {
        listeners.remove(l);
    }

    private void notifyListeners() {
        for (SamochodListener l : new ArrayList<>(listeners)) {
            l.update();
        }
    }

    // --- Ruch w wątku ---
    public void jedzDo(Pozycja nowyCel) {
        this.cel = nowyCel;
    }

    @Override
    public void run() {
        double dt = 0.1;
        while (true) {
            Pozycja docelowa = cel;
            double v = getPredkosc();
            if (docelowa != null && !pozycja.rowna(docelowa) && v > 0) {
                pozycja.przemiesc(dt, v, docelowa);
                notifyListeners();
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    // --- Metody sterujące (powiadamiają słuchaczy) ---
    public void wlacz() {
        if (!stanWlaczenia) {
            this.silnik.uruchom();
            this.stanWlaczenia = true;
            notifyListeners();
        }
    }

    public void wylacz() {
        if (stanWlaczenia) {
            this.silnik.zatrzymaj();
            this.skrzynia.setAktualnyBieg(0);
            this.stanWlaczenia = false;
            notifyListeners();
        }
    }

    public void zwiekszBieg() throws Exception {
        if (!sprzeglo.isWcisniete()) {
            throw new Exception("Nie można zmienić biegu bez wciśniętego sprzęgła!");
        }
        skrzynia.zwiekszBieg();
        notifyListeners();
    }

    public void zmniejszBieg() throws Exception {
        if (!sprzeglo.isWcisniete()) {
            throw new Exception("Nie można zmienić biegu bez wciśniętego sprzęgła!");
        }
        skrzynia.zmniejszBieg();
        notifyListeners();
    }

    public void zwiekszObroty() {
        silnik.zwiekszObroty();
        notifyListeners();
    }

    public void zmniejszObroty() {
        silnik.zmniejszObroty();
        notifyListeners();
    }

    public void wcisnijSprzeglo() {
        sprzeglo.wcisnij();
        notifyListeners();
    }

    public void zwolnijSprzeglo() {
        sprzeglo.zwolnij();
        notifyListeners();
    }

    public double getPredkosc() {
        if (!stanWlaczenia || sprzeglo.isWcisniete() || skrzynia.getAktualnyBieg() == 0) {
            return 0;
        }
        return (silnik.getObroty() / 100.0) * skrzynia.getAktualnyBieg() * 2.0;
    }

    public Silnik getSilnik() { return silnik; }
    public SkrzyniaBiegow getSkrzynia() { return skrzynia; }
    public Sprzeglo getSprzeglo() { return sprzeglo; }
    public Pozycja getPozycja() { return pozycja; }
    public boolean isStanWlaczenia() { return stanWlaczenia; }

    @Override
    public String toString() {
        return "Samochód (" + silnik.getProducent() + " " + silnik.getModel() + ")";
    }
}