package com.example.lab12;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class EXFormularGeneralizabil extends Application {
    // Controalele care trebuie accesate de handler-ul butonului
    private TextField tedit;
    private ChoiceBox<String> grupa;
    private ToggleGroup semigrupa;
    private TextArea cvTextArea;
    private CheckBox cercStud;
    private ListView<String> pasiuni;
    private Slider prezenta;
    private Label sliderValueLabel; // Punctul 2: Eticheta pentru valoarea slider-ului
    // Variabile pentru persistenta fisierului (Punctul 4)
    private Stage mainStage;
    private File saveFile = null;
    private boolean appendMode = false;
    // Valori initiale
    private final String TEDIT_INITIAL_VALUE = "Obiect TextField";
    private final double SLIDER_INITIAL_VALUE = 50;
    private final String CV_INITIAL_VALUE = "Realizari profesionale:\n";
    // --- FUNCTIA DE INREGISTRARE A EVENIMENTELOR DIN UI ---
    private final TextArea eventTextArea = new
            TextArea("Evenimente:\n");

    public void logEvent(String message) {

// Adauga mesajul si un rand nou
        eventTextArea.appendText(message + "\n");
// Scroll la final
        eventTextArea.setScrollTop(Double.MAX_VALUE);
    }

    // --- FUNCTII UTILITARE GENERALE ---
// Functie helper pentru crearea randurilor Label+Control grafic
    public HBox createLabeledControl(String labelText, Node control) {
        Label label = new Label(labelText);
        HBox hbox = new HBox(10, label, control);
        hbox.setAlignment(Pos.CENTER_LEFT);
        return hbox;
    }

    // --- FUNCTII DE CREARE SI CONFIGURARE A CONTROALELOR ---
    public TextField getTextField(String initialValue) {
        TextField tf = new TextField(initialValue);
        tf.textProperty().addListener((obs, oldValue, newValue) -> {
            logEvent("Numele (TextField) - Noua valoare: " + newValue);
        });
        return tf;
    }

    public TextArea getTextArea(String textInitial) {
        TextArea ta = new TextArea(textInitial);
        ta.setPrefHeight(100);
        ta.setPrefWidth(280);
        ta.textProperty().addListener((obs, oldValue, newValue) -> {
            logEvent("Scurt CV (TextArea) - Text modificat (Lungime: "
                    + newValue.length() + ")");
        });
        return ta;
    }

    public ChoiceBox<String> getChoiceBox(List<String> lista_itemi) {
        ChoiceBox<String> choiceBox = new ChoiceBox<>();
        choiceBox.setItems(FXCollections.observableArrayList(lista_itemi));
        choiceBox.valueProperty().addListener((obs, oldValue, newValue) -> {
            logEvent("Grupa (ChoiceBox) - Noua valoare: " + newValue);
        });
        return choiceBox;
    }

    // get Slider + Label cu valoarea curenta
    public HBox getSliderControl(double min, double max, double initial,
                                 double majorTickUnit, double latime) {
        Slider slider = new Slider(min, max, initial);
        slider.setShowTickMarks(true);
        slider.setShowTickLabels(true);
        slider.setMajorTickUnit(majorTickUnit);
        slider.setBlockIncrement(10f);
        slider.setPrefWidth(latime);
        this.prezenta = slider; // Salveaza referinta
        sliderValueLabel = new Label(String.format("%.1f", initial)); // Eticheta initiala

// Listener care actualizeaza eticheta si log-ul
        slider.valueProperty().addListener((obs, oldValue, newValue) -> {
            sliderValueLabel.setText(String.format("%.1f",
                    newValue.doubleValue()));
            logEvent(String.format("Frecventa (Slider) - Noua valoare: %.1f %%", newValue.doubleValue()));
        });
// Returneaza HBox-ul care contine Slider-ul si Eticheta valorii
        HBox controlBox = new HBox(10, slider, sliderValueLabel);
        controlBox.setAlignment(Pos.CENTER_LEFT);
        return controlBox;
    }

    public CheckBox getCheckBox(String label) {
        CheckBox cb = new CheckBox(label);
        cercStud = cb; //pt. a putea fi citita la inreg. datelor din formular
        cb.selectedProperty().addListener((obs, oldValue, newValue) -> {
            logEvent("Cerc Stud. (CheckBox) - Noua valoare: " + newValue);
        });
        return cb;
    }

    public ListView<String> getListView(boolean multiple, String... siruri) {
        ObservableList<String> itemi =
                FXCollections.observableArrayList(siruri);
        itemi.add("Java");
        ListView<String> listView = new ListView<>(itemi);
        this.pasiuni = listView; // Salveaza referinta
        listView.setEditable(false);
        listView.setPrefHeight(80);
        if (multiple) {
            listView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        } else {
            listView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        }
        listView.getSelectionModel().selectedItemProperty().addListener((obs,
                                                                         oldValue, newValue) -> {
            if (multiple) {
                logEvent("Pasiuni (ListView) - Selectii curente: " +
                        listView.getSelectionModel().getSelectedItems());
            } else {
                logEvent("Pasiuni (ListView) - Noua valoare: " + newValue);
            }
        });
        return listView;
    }

    public HBox getGrupRadioButoane(String... siruri) {
        semigrupa = new ToggleGroup();
        HBox hbox = new HBox(10);
        semigrupa.selectedToggleProperty().addListener((obs, oldValue,

                                                        newValue) -> {
            String selected = (newValue != null) ? ((RadioButton)
                    newValue).getText() : "Neselectat";
            logEvent("Semigrupa (ToggleGroup) - Noua valoare: " + selected);
        });
        for (String text : siruri) {
            RadioButton rb = new RadioButton(text);
            rb.setToggleGroup(semigrupa);
            hbox.getChildren().add(rb);
        }
        return hbox;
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

    // --- FUNCTIA DE DIALOG PENTRU FISIER ---
    public File deschideFisier(boolean citire) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Alege fisier text pentru salvare");
        fileChooser.getExtensionFilters().addAll(
                new ExtensionFilter("Text Files", "*.txt"),
                new ExtensionFilter("All Files", "*.*"));
        File selectedFile = citire ? fileChooser.showOpenDialog(mainStage)
                : fileChooser.showSaveDialog(mainStage);
        return selectedFile;
    }
// --- HANDLE-RII BUTOANELOR INREGISTRARE si RESET---

    /**
     * Scriere in fisier cu dialog si gestionarea modului append/overwrite.
     */
    private void handleInregistrareDate(ActionEvent event) {
// 1. Daca nu s-a ales inca un fisier (prima actionare)
        if (saveFile == null) {
            File selectedFile = deschideFisier(false);
            if (selectedFile == null) {
                logEvent("Salvare anulata de utilizator.");
                return;
            }
            saveFile = selectedFile;
// Daca fisierul exista, intreaba de overwrite/append
            if (saveFile.exists() && saveFile.length() > 0) {

                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Fisier existent");
                alert.setHeaderText("Fisierul " + saveFile.getName() + " exista deja.");
                alert.setContentText("Doriti sa suprascrieti (Overwrite) sau sa adaugati (Append)?");
                ButtonType buttonOverwrite = new ButtonType("Overwrite");
                ButtonType buttonAppend = new ButtonType("Append");
                ButtonType buttonCancel = new ButtonType("Anuleaza",
                        ButtonBar.ButtonData.CANCEL_CLOSE);
                alert.getButtonTypes().setAll(buttonOverwrite, buttonAppend,
                        buttonCancel);
                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent()) {
                    if (result.get() == buttonAppend) {
                        appendMode = true;
                        logEvent("Mod de salvare setat pe: Append.");
                    } else if (result.get() == buttonOverwrite) {
                        appendMode = false;
                        logEvent("Mod de salvare setat pe: Overwrite.");
                    } else {
                        saveFile = null; // Anuleaza toata operatiunea
                        return;
                    }
                }
            } else {
                appendMode = false; // Fisier nou sau gol, default eoverwrite (sau prima scriere)
            }
        }
// 2. Colectarea datelor (fara eventTextArea)
        String data = colecteazaDateFormular();
// 3. Scrierea in fisier
        try (PrintWriter out = new PrintWriter(new FileWriter(saveFile,
                appendMode))) {
            out.print(data);
            logEvent("Datele au fost salvate cu succes in fisierul: " +
                    saveFile.getName());
            appendMode = true; // Seteaza pe Append pentru urmatoareleactiuni
        } catch (IOException e) {
            logEvent("EROARE LA SCRIEREA IN FISIER: " + e.getMessage());
        }
    }

    // Metoda helper pentru colectarea datelor de inregistrat
    private String colecteazaDateFormular() {
        StringBuilder sb = new StringBuilder();
        String timestamp =
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        sb.append("\n========================================\n");
        sb.append("Inregistrare Formular (").append(timestamp).append(")\n");
        sb.append("----------------------------------------\n");

        sb.append("Nume: ").append(tedit.getText()).append("\n");
        sb.append("Grupa: ").append(grupa.getValue() != null ?
                grupa.getValue() : "Nespecificata").append("\n");
        RadioButton radioButonSelectat = (RadioButton)
                semigrupa.getSelectedToggle();
        String semigrupaVal = (radioButonSelectat != null) ?
                radioButonSelectat.getText() : "Neselectata";
        sb.append("Semigrupa: ").append(semigrupaVal).append("\n");
        sb.append("Cerc Studentesc: ").append(cercStud.isSelected() ? "DA" :
                "NU").append("\n");
        sb.append("Frecventa: ").append(String.format("%.1f %%",
                prezenta.getValue())).append("\n");
        sb.append("Pasiuni: ").append(pasiuni.getSelectionModel().getSelectedItems()).append("\n");
        sb.append("Scurt CV:\n").append(cvTextArea.getText()).append("\n");
        sb.append("========================================\n");
        return sb.toString();
    }

    // HANDLE pentru Resetare formular
    private void handleResetDate(ActionEvent event) {
        tedit.setText(TEDIT_INITIAL_VALUE);
        grupa.getSelectionModel().clearSelection();
        if (semigrupa.getSelectedToggle() != null) {
            semigrupa.getSelectedToggle().setSelected(false);
        }
        cvTextArea.setText(CV_INITIAL_VALUE);
        cercStud.setSelected(false);
        pasiuni.getSelectionModel().clearSelection();
        prezenta.setValue(SLIDER_INITIAL_VALUE);
        logEvent("\n*** Formularul a fost resetat la valorile initiale. * * * ");
    }

    // --- CONSTRUCTIA PANOU RADACINA ---
    public VBox creeazaPanouGrafic() {
        ImageView logo = getImage("usv.png");
        tedit = getTextField(TEDIT_INITIAL_VALUE);
        tedit.setPrefWidth(280);
        HBox randNume = createLabeledControl("Numele si prenumele dv. :",
                tedit);
        grupa = getChoiceBox(Arrays.asList("3131", "3132", "3133", "3134"));
        HBox randGrupaSemigrupa = new HBox(
                15,
                createLabeledControl("Grupa:", grupa),
                createLabeledControl("Semigrupa:",
                        getGrupRadioButoane("a", "b"))
        );
        Label labelCV = new Label("Scurt CV:");

        cvTextArea = getTextArea(CV_INITIAL_VALUE);
        getCheckBox("Inscris cerc studentesc"); // Folosim getCheckBox pentrua salva referinta
        HBox randCercStud = new HBox(10, cercStud);
        randCercStud.setAlignment(Pos.CENTER_LEFT);
// Eticheta Pasiuni pe acelasi rand cu ListView
        HBox randPasiuni = createLabeledControl("Pasiuni:", getListView(true,
                "Muzica", "Sport", "Filatelie", "Turism"));
// Eticheta "Frecventa" + HBox cu Slider si Eticheta valoare crt.
        HBox sliderControl = getSliderControl(0, 100,
                SLIDER_INITIAL_VALUE, 25, 250);
        HBox randFrecventa = createLabeledControl("Frecventa (%):",
                sliderControl);
        Button btnInreg = new Button("Inregistrare formular (in fisier)");
        btnInreg.setOnAction(this::handleInregistrareDate);
        Button btnReset = new Button("Initializare formular date");
        btnReset.setOnAction(this::handleResetDate);
        HBox randButon = new HBox(10, btnInreg, btnReset);
        randButon.setAlignment(Pos.CENTER);
        Separator separator = new Separator();
        separator.setPrefHeight(15);
// --- Constructia VBox final ---
        VBox mainPanel = new VBox(
                10,
                logo,
                randNume,
                randGrupaSemigrupa,
                labelCV,
                cvTextArea,
                randCercStud,
                randPasiuni,
                randFrecventa,
                randButon,
                separator,
                eventTextArea
        );
        mainPanel.setPadding(new Insets(10));
        mainPanel.setPrefWidth(450);
        eventTextArea.setPrefHeight(150);
        return mainPanel;
    }

    @Override
    public void start(Stage primaryStage) {
        this.mainStage = primaryStage; // Salveaza referinta la Stage
        VBox root = creeazaPanouGrafic();
        Scene scene = new Scene(root);
        primaryStage.setTitle("Formular Generalizat cu Salvare in Fisier");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
