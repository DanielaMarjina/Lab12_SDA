package com.example.lab12;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.sun.javafx.perf.PerformanceTracker.logEvent;


public class OBradFrumos extends Application {
    private Stage mainStage;
    private static TextArea textArea;
    private static Label nrInregistrari = new Label();
    private ImageView image = new ImageView();
    private Text topText = new Text("Studentii care au media cel putin egala cu: ");
    private Text numetxt = new Text("Nume:");
    private Text localitatetxt = new Text("Localitate:");
    private Slider medie;
    private Label sliderValueLabel;
    private final double SLIDER_INITIAL_VALUE = 50;
    private ListaMosului listaMosului;
    private ChoiceBox<String> nume = new ChoiceBox<>();
    private ChoiceBox<String> localitate = new ChoiceBox<>();
    private Button btnCitireFisier;
    private Text cautatxt = new Text("Cauta:");
    private TextField textField = new TextField();
    private String text = "";
    private List<String> listaFiltrata = new ArrayList<>();
    private CheckBox cbMedie = new CheckBox("Se ia în considerare si media");
    private CheckBox cbToate = new CheckBox("Toate");
    private String numeSelectat;
    private String localitateSelectata;
    private double medieSelectata;


    //
// puteti COMPLETA cu campuri si metode
//
    private ChoiceBox<String> getChoiceBox(Map<String, List<Student>> map) {
        ChoiceBox<String> choiceBox = new ChoiceBox<>();
        List<String> listaItemi = new ArrayList<>();
        for (String key : map.keySet())
            listaItemi.add(key);
        choiceBox.setItems(FXCollections.observableList(listaItemi));
        choiceBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                if (map == listaMosului.getMapNume()) {
                    numeSelectat = newVal;
                }
                if (map == listaMosului.getMapLocalitate()) {
                    localitateSelectata = newVal;
                }
                aplicaFiltrare();
            }
        });

        return choiceBox;


        //DE COMPLETAT
//
// O sugestie in Ghid_Explicativ_Formular_generalizabil
// completati listaItemi cu valorile cheilor din map
// este necesar sa scrieti ChangeListene

    }

    ///
    ///


    private ChoiceBox<String> getChoiceBoxNume(Map<String, List<Student>> map) {
        ChoiceBox<String> cbnume = new ChoiceBox<>();
        List<String> stud = new ArrayList<>(listaMosului.getMapNume().keySet());
        textField.textProperty().addListener(((observableValue, s, t1) -> {
            if (t1 != null) {
                text = t1.trim();
                listaFiltrata.clear();
                for (String n : stud) {
                    if (n.toLowerCase().contains(text.toLowerCase())) {
                        listaFiltrata.add(n);
                    }
                }
                cbnume.setItems(FXCollections.observableList(listaFiltrata));
            }

        }));

        cbnume.valueProperty().addListener(((observableValue, s, t1) -> {
            if (t1 != null) {
                List<Student> lista = map.get(t1);
                afisareRezultat(lista);

            }
        }));
        return cbnume;
    }


    // package protected
    static void afisareRezultat(List<Student> lstud) {
        textArea.clear();
        for (Student student : lstud)
            textArea.appendText(student.toString() + "\n");
        nrInregistrari.setText(lstud.size() + " inregistrari");
    }

    // get Slider + Label cu valoarea curenta
    public HBox getSliderControl() {
        // Creează o listă cu toate mediile distincte ale studenților din mapMedie
        List<Double> medii = new ArrayList<>(listaMosului.getMapMedie().keySet());
        medii.sort(Double::compare);
        medieSelectata = medii.get(0);


        // Creează sliderul:
        // min = 0, max = numărul de medii - 1, valoarea inițială = 0 (prima medie)
        Slider slider = new Slider(0, medii.size() - 1, 0);

        // Setează tick major la fiecare 1 unitate (corespondent index-urilor din listă)
        slider.setMajorTickUnit(1);

        // Fă sliderul să "sară" doar pe valorile discrete definite (0, 1, 2, ...)
        slider.setSnapToTicks(true);

        // Increment atunci când folosești tastele să fie 1 index
        slider.setBlockIncrement(1);

        // Creează eticheta care va afișa valoarea curentă a sliderului
        // Inițial afișează prima medie din listă
        sliderValueLabel = new Label(String.format("%.2f", medii.get(0)));

        // Adaugă un listener care se declanșează când sliderul se mută
        slider.valueProperty().addListener((obs, oldVal, newVal) -> {
            int index = (int) Math.round(newVal.doubleValue());
            medieSelectata = medii.get(index);   // ← câmpul clasei
            sliderValueLabel.setText(String.format("%.2f", medieSelectata));
            aplicaFiltrare();
        });


        // Creează un Text local pentru eticheta sliderului
        Text topTextLocal = new Text("Studentii care au media cel putin egala cu: ");

        // Creează un HBox care conține textul, sliderul și eticheta
        HBox controlBox = new HBox(10, topTextLocal, slider, sliderValueLabel);

        // Aliniere la stânga și spațiu între copii (10 pixeli)
        controlBox.setAlignment(Pos.CENTER_LEFT);

        // Returnează HBox-ul complet
        return controlBox;
    }

    private ListaMosului deschideFisier() throws FileNotFoundException {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Deschide fisierul");
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
        File selectedFile = fileChooser.showOpenDialog(mainStage);
        ListaMosului lista;
        if (selectedFile != null) {
            lista = new ListaMosului(selectedFile);
        } else {
            lista = new ListaMosului();
        }
        return lista;
    }

    private void actualizeazaControale() {
        // Resetează ChoiceBox-uri
        nume.setItems(FXCollections.observableArrayList(listaMosului.getMapNume().keySet()));
        numeSelectat = null;
        nume.getSelectionModel().clearSelection();

        localitate.setItems(FXCollections.observableArrayList(listaMosului.getMapLocalitate().keySet()));
        localitateSelectata = null;
        localitate.getSelectionModel().clearSelection();

        // Resetează sliderul la prima medie
        List<Double> medii = new ArrayList<>(listaMosului.getMapMedie().keySet());
        medii.sort(Double::compare);
        if (!medii.isEmpty()) {
            medieSelectata = medii.get(0);
            sliderValueLabel.setText(String.format("%.2f", medieSelectata));
            // Opțional, dacă ai un slider de tip Slider:
            // medie.setValue(0);
        }

        // Golire TextArea și nr. înregistrări
        textArea.clear();
        nrInregistrari.setText("0 inregistrari");
    }


    public ImageView getImage(String numeFis) {
        try {
            ImageView imageView = new ImageView(new Image(new
                    FileInputStream(numeFis)));
            imageView.setFitWidth(280);
            imageView.setPreserveRatio(true);
            return imageView;
        } catch (FileNotFoundException e) {
            logEvent("ATENTIE: Lipsa imagine " + numeFis + ". Se foloseste o imagine vida.");
            ImageView imageView = new ImageView();
            imageView.setFitWidth(280);
            imageView.setFitHeight(50);
            return imageView;
        }
    }

    private void aplicaFiltrare() {
        List<Student> rezultat = new ArrayList<>();

        for (List<Student> lista : listaMosului.getMapNume().values()) {
            for (Student s : lista) {

                boolean okNume = (numeSelectat == null) || s.getNume().equals(numeSelectat);
                boolean okLoc = (localitateSelectata == null) || s.getLocalitate().equals(localitateSelectata);
                boolean okMedie = s.getMedie() >= medieSelectata;

                if (cbToate.isSelected()) {
                    // 🔴 TOATE cele 3 condiții
                    if (okNume && okLoc && okMedie) {
                        rezultat.add(s);
                    }
                } else if (cbMedie.isSelected()) {

                    if (numeSelectat != null && okNume && okMedie) {
                        rezultat.add(s);
                    }

                    if (localitateSelectata != null && okLoc && okMedie) {
                        rezultat.add(s);
                    }
                } else {
                    // 🔹 comportament normal (fără media)
                    if (okNume || okLoc) {
                        rezultat.add(s);
                    }
                }
            }
        }

        afisareRezultat(rezultat);
    }


    public VBox getPanou() {
        ImageView image = getImage("brad.png");
        textArea = new TextArea();
        textArea.setPrefHeight(300);
//        nume = getChoiceBoxNume(listaMosului.getMapNume());
        cbMedie.selectedProperty().addListener((obs,o,n) -> {
            if (n) cbToate.setSelected(false);
            aplicaFiltrare();
        });

        cbToate.selectedProperty().addListener((obs, o, n) -> {
            if (n) cbMedie.setSelected(false);
            aplicaFiltrare();
        });
        btnCitireFisier = new Button("Citire fisier");

        btnCitireFisier.setOnAction(ev -> {
            try {
                ListaMosului listaNoua = deschideFisier();
                if (listaNoua != null) {
                    listaMosului = listaNoua;
                    actualizeazaControale();
                    aplicaFiltrare(); // afișează rezultatele imediat
                }
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
        });


        nume = getChoiceBox(listaMosului.getMapNume());
        localitate = getChoiceBox(listaMosului.getMapLocalitate());
        HBox rand1 = new HBox(10, cautatxt, textField, numetxt, nume, localitatetxt, localitate, btnCitireFisier);
        VBox rand2 = new VBox(10, textArea, nrInregistrari, cbMedie, cbToate);
        HBox rand22 = new HBox(10, rand2, image);
        HBox rand3 = getSliderControl();


// DE COMPLETAT
// 1. Randul 1: Nume, Oras si Buton
// APELARE FUNCTII getControl...
// DE COMPLETAT
// 2. Randul 2 (VBox cu TextArea + Label, apoi Imagine)
// DE COMPLETAT
// 3. Randul 3 (Eticheta, Slider + valoare)
// APELARE FUNCTIE getSliderControl
// DE COMPLETAT
// Panoul principal
        VBox panou = new VBox(10, rand1, rand22, rand3

// DE COMPLETAT
        );
        panou.setPadding(new Insets(10));
        return panou;
    }

    @Override
    public void start(Stage primaryStage) throws FileNotFoundException {
        mainStage = primaryStage;
        listaMosului = deschideFisier();
        Scene scena = new Scene(getPanou(), 600, 475);
        primaryStage.setScene(scena);
        primaryStage.setTitle("O, brad frumos!");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
