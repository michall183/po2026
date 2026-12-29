package agh.po.symulatorgui;

import agh.po.symulator.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.IOException;

public class SamochodController implements SamochodListener {

    @FXML private ComboBox<Samochod> carComboBox;
    @FXML private Button addCarButton;
    @FXML private Button deleteCarButton;

    @FXML private TextField modelTextField;
    @FXML private TextField registrationTextField;
    @FXML private TextField weightTextField;
    @FXML private TextField speedTextField;
    @FXML private Button startButton;
    @FXML private Button stopButton;

    @FXML private TextField gearboxNameTextField;
    @FXML private TextField gearboxPriceTextField;
    @FXML private TextField gearboxWeightTextField;
    @FXML private TextField gearTextField;
    @FXML private Button gearUpButton;
    @FXML private Button gearDownButton;

    @FXML private TextField engineNameTextField;
    @FXML private TextField enginePriceTextField;
    @FXML private TextField engineWeightTextField;
    @FXML private TextField rpmTextField;
    @FXML private Button gasUpButton;
    @FXML private Button gasDownButton;

    @FXML private TextField clutchNameTextField;
    @FXML private TextField clutchPriceTextField;
    @FXML private TextField clutchWeightTextField;
    @FXML private TextField clutchStateTextField;
    @FXML private Button pressClutchButton;
    @FXML private Button releaseClutchButton;

    @FXML private Pane mapPane;
    @FXML private ImageView carImageView;
    @FXML private Label carMapLabel;

    private final ObservableList<Samochod> samochody = FXCollections.observableArrayList();
    private Samochod samochod;

    @FXML
    public void initialize() {
        samochody.add(new Samochod(
                new Silnik("Fiat", "1.4 Fire", 6000),
                new SkrzyniaBiegow("Fiat", "C514", 5),
                new Sprzeglo("Valeo", "Standard"),
                new Pozycja(0, 0)
        ));

        samochody.add(new Samochod(
                new Silnik("Audi", "2.0 TFSI", 7000),
                new SkrzyniaBiegow("ZF", "Manualna 6", 6),
                new Sprzeglo("Sachs", "Sport"),
                new Pozycja(80, 50)
        ));

        carComboBox.setItems(samochody);

        carComboBox.setOnAction(event ->
                ustawAktywny(carComboBox.getSelectionModel().getSelectedItem()));

        // Kliknięcie na mapę ustawia cel jazdy dla aktywnego samochodu
        mapPane.setOnMouseClicked(event -> {
            if (samochod != null) {
                Pozycja cel = new Pozycja(event.getX(), event.getY());
                samochod.jedzDo(cel);
            }
        });

        carComboBox.getSelectionModel().selectFirst();
        ustawAktywny(carComboBox.getSelectionModel().getSelectedItem());
    }

    @Override
    public void update() {
        Platform.runLater(this::refresh);
    }

    private void ustawAktywny(Samochod nowy) {
        if (samochod != null) {
            samochod.removeListener(this);
        }
        samochod = nowy;
        if (samochod != null) {
            samochod.addListener(this);
        }
        refresh();
    }

    public void dodajSamochod(Samochod nowy) {
        samochody.add(nowy);
        carComboBox.getSelectionModel().select(nowy);
        ustawAktywny(nowy);
    }

    // --- Akcje przycisków (brak ręcznych wywołań refresh()!) ---

    @FXML
    private void onAddCarButton() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("dodaj-samochod-view.fxml"));
        Stage stage = new Stage();
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("Dodaj nowy samochód");
        DodajSamochodController ctrl = loader.getController();
        ctrl.setMainController(this);
        stage.show();
    }

    @FXML
    private void onDeleteCarButton() {
        if (samochod == null) return;
        samochody.remove(samochod);
        carComboBox.getSelectionModel().selectFirst();
        ustawAktywny(carComboBox.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void onStartButton() {
        if (samochod != null) samochod.wlacz();
    }

    @FXML
    private void onStopButton() {
        if (samochod != null) samochod.wylacz();
    }

    @FXML
    private void onGearUpButton() {
        if (samochod == null) return;
        try {
            samochod.zwiekszBieg();
        } catch (Exception e) {
            pokazBlad(e.getMessage());
        }
    }

    @FXML
    private void onGearDownButton() {
        if (samochod == null) return;
        try {
            samochod.zmniejszBieg();
        } catch (Exception e) {
            pokazBlad(e.getMessage());
        }
    }

    @FXML
    private void onGasUpButton() {
        if (samochod != null) samochod.zwiekszObroty();
    }

    @FXML
    private void onGasDownButton() {
        if (samochod != null) samochod.zmniejszObroty();
    }

    @FXML
    private void onPressClutchButton() {
        if (samochod != null) samochod.wcisnijSprzeglo();
    }

    @FXML
    private void onReleaseClutchButton() {
        if (samochod != null) samochod.zwolnijSprzeglo();
    }

    // --- Odświeżanie widoku ---
    private void refresh() {
        if (samochod == null) {
            wyczyscPola();
            return;
        }

        Silnik silnik = samochod.getSilnik();
        SkrzyniaBiegow skrzynia = samochod.getSkrzynia();
        Sprzeglo sprzeglo = samochod.getSprzeglo();

        modelTextField.setText(silnik.getProducent() + " " + silnik.getModel());
        registrationTextField.setText(samochod.isStanWlaczenia() ? "WŁĄCZONY" : "WYŁĄCZONY");
        weightTextField.setText("-");
        speedTextField.setText(String.format("%.1f", samochod.getPredkosc()));

        ustawPolaKomponentu(skrzynia, gearboxNameTextField, gearboxPriceTextField, gearboxWeightTextField);
        gearTextField.setText(String.valueOf(skrzynia.getAktualnyBieg()));

        ustawPolaKomponentu(silnik, engineNameTextField, enginePriceTextField, engineWeightTextField);
        rpmTextField.setText(String.valueOf(silnik.getObroty()));

        ustawPolaKomponentu(sprzeglo, clutchNameTextField, clutchPriceTextField, clutchWeightTextField);
        clutchStateTextField.setText(sprzeglo.isWcisniete() ? "Wciśnięte" : "Zwolnione");

        if (carMapLabel != null) {
            carMapLabel.setText(silnik.getProducent() + " " + silnik.getModel());
        }
        if (samochod.getPozycja() != null) {
            carImageView.setTranslateX(samochod.getPozycja().getX());
            carImageView.setTranslateY(samochod.getPozycja().getY());
        }
    }

    private void ustawPolaKomponentu(Komponent komponent, TextField nazwa, TextField cena, TextField waga) {
        nazwa.setText(komponent.getProducent() + " " + komponent.getModel());
        cena.setText("-");
        waga.setText("-");
    }

    private void pokazBlad(String wiadomosc) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText(null);
        alert.setContentText(wiadomosc);
        alert.showAndWait();
    }

    private void wyczyscPola() {
        modelTextField.clear();
        registrationTextField.clear();
        weightTextField.clear();
        speedTextField.clear();
        gearboxNameTextField.clear();
        gearboxPriceTextField.clear();
        gearboxWeightTextField.clear();
        gearTextField.clear();
        engineNameTextField.clear();
        enginePriceTextField.clear();
        engineWeightTextField.clear();
        rpmTextField.clear();
        clutchNameTextField.clear();
        clutchPriceTextField.clear();
        clutchWeightTextField.clear();
        clutchStateTextField.clear();
        if (carMapLabel != null) {
            carMapLabel.setText("");
        }
    }
}