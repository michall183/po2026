package lab.src.samochod;

public class SkrzyniaBiegow {
    public int aktualnyBieg = 0;
    public int iloscBiegow = 6;

    void zwiekszBieg(){
        if(aktualnyBieg< iloscBiegow){
            aktualnyBieg += 1;
        }
    }
    void zmiejszBieg(){
        if(aktualnyBieg > 0){
            aktualnyBieg -= 1;
        }
    }

}
