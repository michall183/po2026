package agh.po.symulator;

public enum RodzajSilnika {
    BENZYNOWY("Fiat", "Benzynowy 1.6", 6500),
    DIESEL("VW", "Diesel 2.0 TDI", 4500),
    SPORTOWY("Audi", "V6 TFSI 3.0", 7500);

    private final String producent;
    private final String model;
    private final int maxObroty;

    RodzajSilnika(String producent, String model, int maxObroty) {
        this.producent = producent;
        this.model = model;
        this.maxObroty = maxObroty;
    }

    public Silnik utworz() {
        return new Silnik(producent, model, maxObroty);
    }

    @Override
    public String toString() {
        return producent + " " + model + " (max " + maxObroty + " obr.)";
    }
}