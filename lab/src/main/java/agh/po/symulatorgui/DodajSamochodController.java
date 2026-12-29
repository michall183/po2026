package agh.po.symulatorgui;

import agh.po.symulator.*;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class DodajSamochodController {

    @FXML private ComboBox<RodzajSilnika> engineComboBox;
    @FXML private TextField gearsTextField;
    @FXML private TextField gearboxProducerTextField;
    @FXML private TextField gearboxModelTextField;
    @FXML private TextField clutchProducerTextField;
    @FXML private TextField clutchModelTextField;
    @FXML private Button confirmButton;
    @FXML private Button cancelButton;

    private SamochodController mainController;

    @FXML
    public void initialize() {
        engineComboBox.getItems().addAll(RodzajSilnika.values());
        engineComboBox.getSelectionModel().selectFirst();
    }

    public void setMainController(SamochodController mainController) {
        this.mainController = mainController;
    }

    @FXML
    private void onConfirmButton() {
        String prodSkrzyni = gearboxProducerTextField.getText().trim();
        String modSkrzyni = gearboxModelTextField.getText().trim();
        String prodSprzegla = clutchProducerTextField.getText().trim();
        String modSprzegla = clutchModelTextField.getText().trim();

        if (prodSkrzyni.isEmpty() || modSkrzyni.isEmpty() || prodSprzegla.isEmpty() || modSprzegla.isEmpty()) {
            pokazBlad("Wszystkie pola tekstowe muszą być wypełnione.");
            return;
        }

        int iloscBiegow;
        try {
            iloscBiegow = Integer.parseInt(gearsTextField.getText().trim());
            if (iloscBiegow <= 0) {
                pokazBlad("Liczba biegów musi być większa od 0.");
                return;
            }
        } catch (NumberFormatException e) {
            pokazBlad("Liczba biegów musi być liczbą całkowitą.");
            return;
        }

        Silnik silnik = engineComboBox.getValue().utworz();
        SkrzyniaBiegow skrzynia = new SkrzyniaBiegow(prodSkrzyni, modSkrzyni, iloscBiegow);
        Sprzeglo sprzeglo = new Sprzeglo(prodSprzegla, modSprzegla);
        Samochod nowy = new Samochod(silnik, skrzynia, sprzeglo, new Pozycja(0, 0));

        if (mainController != null) {
            mainController.dodajSamochod(nowy);
        }
        zamknijOkno();
    }

    @FXML
    private void onCancelButton() {
        zamknijOkno();
    }

    private void zamknijOkno() {
        ((Stage) confirmButton.getScene().getWindow()).close();
    }

    private void pokazBlad(String wiadomosc) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText(null);
        alert.setContentText(wiadomosc);
        alert.showAndWait();
    }
}