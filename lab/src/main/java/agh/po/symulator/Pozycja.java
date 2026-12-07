package agh.po.symulator;

public class Pozycja {
    public double x = 0;
    public double y = 0;

    void aktualizujPozycje(double deltaX, double deltaY){
        x += deltaX;
        y += deltaY;
    }

    public String getPozycja(){
        return "x:"+ x + "y:" + y;
    }
}
