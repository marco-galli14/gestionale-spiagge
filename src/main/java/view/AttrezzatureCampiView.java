package view;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import common.StoricoNoleggio;
import common.StoricoPrenotazioneCampo;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Cliente;
import view.MainView.*;

public class AttrezzatureCampiView extends BaseView {

    private Parent schermataMenuAttrezzature;
    private Parent schermataMenuCampi;
    private List<StoricoNoleggio> listaStoricoNoleggiAttuali = new ArrayList<>();

    private OnSalvaClienteListener onSalvaClienteAction;
    private Supplier<List<Cliente>> onRichiediListaClienti;
    private OnCreaNoleggioListener onCreaNoleggioAction;
    private Consumer<Integer> onEliminaNoleggioAction;
    private Supplier<List<StoricoNoleggio>> onRichiediNoleggiEliminabili;
    private OnCreaPrenotazioneCampoListener onCreaPrenotazioneCampoAction;
    private Supplier<List<StoricoPrenotazioneCampo>> onRichiediStoricoPrenotazioniCampo;
    private Consumer<Integer> onEliminaPrenotazioneCampoAction;

    public AttrezzatureCampiView(Stage stage, Runnable onTornaAllaMappa) {
        super(stage, onTornaAllaMappa);
    }

    public void setOnSalvaClienteAction(OnSalvaClienteListener l) { this.onSalvaClienteAction = l; }
    public void setOnRichiediListaClienti(Supplier<List<Cliente>> l) { this.onRichiediListaClienti = l; }
    public void setOnCreaNoleggioAction(OnCreaNoleggioListener l) { this.onCreaNoleggioAction = l; }
    public void setOnEliminaNoleggioAction(Consumer<Integer> l) { this.onEliminaNoleggioAction = l; }
    public void setOnRichiediNoleggiEliminabili(Supplier<List<StoricoNoleggio>> l) { this.onRichiediNoleggiEliminabili = l; }
    public void setOnCreaPrenotazioneCampoAction(OnCreaPrenotazioneCampoListener l) { this.onCreaPrenotazioneCampoAction = l; }
    public void setOnEliminaPrenotazioneCampoAction(Consumer<Integer> l) { this.onEliminaPrenotazioneCampoAction = l; }
    public void setOnRichiediStoricoPrenotazioniCampo(Supplier<List<StoricoPrenotazioneCampo>> l) {
        this.onRichiediStoricoPrenotazioniCampo = l;
    }

    public void impostaTabellaNoleggi(List<StoricoNoleggio> storico) {
        this.listaStoricoNoleggiAttuali = storico;
    }

    public void mostraMenuAttrezzature() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(40)); layout.setAlignment(Pos.CENTER); layout.setStyle("-fx-background-color: #f8f9fa;");
        Label titolo = new Label("GESTIONE ATTREZZATURE");
        titolo.setFont(new Font("System Bold", 28));

        Button btnAggiungi = creaPulsanteSezione("Aggiungi Noleggio", 50);
        Button btnStorico = creaPulsanteSezione("Storico Noleggi", 50);
        Button btnElimina = creaPulsanteSezione("Elimina Noleggio", 50);
        Button btnIndietro = creaPulsanteIndietro("⬅ Torna alla Mappa", onTornaAllaMappa);

        btnAggiungi.setOnAction(e -> mostraFormAggiungiNoleggio());
        btnStorico.setOnAction(e -> mostraStoricoNoleggi());
        btnElimina.setOnAction(e -> mostraFormEliminaNoleggio());

        layout.getChildren().addAll(titolo, btnAggiungi, btnStorico, btnElimina, btnIndietro);
        this.schermataMenuAttrezzature = layout;
        stage.getScene().setRoot(schermataMenuAttrezzature);
    }

    public void mostraMenuCampi() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(40)); layout.setAlignment(Pos.CENTER); layout.setStyle("-fx-background-color: #f8f9fa;");
        Label titolo = new Label("GESTIONE CAMPI SPORTIVI");
        titolo.setFont(new Font("System Bold", 28));

        Button btnInserisci = creaPulsanteSezione("Inserisci Prenotazione Campo", 50);
        Button btnStorico = creaPulsanteSezione("Storico Prenotazioni Campi", 50);
        Button btnElimina = creaPulsanteSezione("Elimina Prenotazione Campo", 50);
        Button btnIndietro = creaPulsanteIndietro("⬅ Torna alla Mappa", onTornaAllaMappa);
        

        btnInserisci.setOnAction(e -> mostraFormAggiungiPrenotazioneCampo());
        btnElimina.setOnAction(e -> mostraFormEliminaPrenotazioneCampo());
        btnStorico.setOnAction(e -> {
            List<StoricoPrenotazioneCampo> storico = onRichiediStoricoPrenotazioniCampo != null
                    ? onRichiediStoricoPrenotazioniCampo.get()
                    : List.of();
            mostraStoricoPrenotazioniCampo(storico);
        });

        layout.getChildren().addAll(titolo, btnInserisci, btnStorico, btnElimina, btnIndietro);
        this.schermataMenuCampi = layout;
        stage.getScene().setRoot(schermataMenuCampi);
    }

    private void mostraFormAggiungiNoleggio() {
        GridPane grid = new GridPane(); grid.setVgap(12); grid.setHgap(15); grid.setAlignment(Pos.CENTER);
        DatePicker datePicker = new DatePicker(LocalDate.now());
        TextField txtOra = new TextField("10:00");
        TextField txtDurata = new TextField();
        TextField txtCf = new TextField();

        Button btnCercaCf = new Button("🔍 Cerca");
        btnCercaCf.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-weight: bold;");
        btnCercaCf.setOnAction(e -> mostraSelezionatoreCliente(txtCf, onRichiediListaClienti));

        Button btnNuovoCliente = new Button("➕ Nuovo");
        btnNuovoCliente.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        btnNuovoCliente.setOnAction(e -> mostraFormNuovoClienteRapido(txtCf, onSalvaClienteAction));

        HBox boxCf = new HBox(8, txtCf, btnCercaCf, btnNuovoCliente);
        boxCf.setAlignment(Pos.CENTER_LEFT);

        ComboBox<Voce> cmbDipendente = creaComboDipendenti();
        ComboBox<String> cmbAttrezzatura = new ComboBox<>();
        cmbAttrezzatura.getItems().addAll("PED", "CAN", "SUP");
        cmbAttrezzatura.setValue("PED");

        grid.add(new Label("Data Noleggio:"), 0, 0); grid.add(datePicker, 1, 0);
        grid.add(new Label("Ora Inizio (HH:mm):"), 0, 1); grid.add(txtOra, 1, 1);
        grid.add(new Label("Durata (Ore):"), 0, 2); grid.add(txtDurata, 1, 2);
        grid.add(new Label("CF Cliente:"), 0, 3); grid.add(boxCf, 1, 3);
        grid.add(new Label("Dipendente:"), 0, 4); grid.add(cmbDipendente, 1, 4);
        grid.add(new Label("Attrezzatura:"), 0, 5); grid.add(cmbAttrezzatura, 1, 5);

        Button btnSalva = new Button("Salva Noleggio");
        btnSalva.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSalva.setOnAction(e -> {
            if (cmbDipendente.getValue() == null) {
                mostraMessaggioEsito(false, "", "Seleziona il dipendente.");
                return;
            }
            try {
                int durata = Integer.parseInt(txtDurata.getText().trim());
                if (durata <= 0) {
                    mostraMessaggioEsito(false, "", "La durata deve essere di almeno un'ora.");
                    return;
                }
                if (onCreaNoleggioAction != null) {
                    onCreaNoleggioAction.onCrea(datePicker.getValue(), LocalTime.parse(txtOra.getText()), durata,
                            txtCf.getText(), cmbDipendente.getValue().codice(), cmbAttrezzatura.getValue());
                    onTornaAllaMappa.run();
                }
            } catch (Exception ex) {
                mostraMessaggioEsito(false, "", "Formato dati non valido.");
            }
        });

        Button btnAnnulla = creaPulsanteIndietro("Indietro", () -> stage.getScene().setRoot(schermataMenuAttrezzature));
        HBox boxAzioni = new HBox(15, btnSalva, btnAnnulla);
        boxAzioni.setAlignment(Pos.CENTER);

        VBox layout = new VBox(25, new Label("INSERISCI NUOVO NOLEGGIO"), grid, boxAzioni);
        layout.setAlignment(Pos.CENTER); layout.setPadding(new Insets(30));
        stage.getScene().setRoot(layout);
    }

    private void mostraFormEliminaNoleggio() {
        VBox layout = new VBox(15); layout.setAlignment(Pos.CENTER);
        TextField txtCod = new TextField(); txtCod.setMaxWidth(200);
        txtCod.setEditable(false);
        txtCod.setPromptText("Seleziona dalla lista");
        Button btnCerca = new Button("🔍 Cerca Noleggio");
        btnCerca.setOnAction(e -> mostraSelezionatoreNoleggio(txtCod));

        Button btnElimina = new Button("Elimina Definitivamente");
        btnElimina.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnElimina.setOnAction(e -> {
            try {
                if (onEliminaNoleggioAction != null) {
                    onEliminaNoleggioAction.accept(Integer.parseInt(txtCod.getText()));
                    onTornaAllaMappa.run();
                }
            } catch (NumberFormatException ex) {
                mostraMessaggioEsito(false, "", "Seleziona prima un noleggio dalla lista.");
            }
        });

        Button btnIndietro = new Button("Annulla");
        btnIndietro.setOnAction(e -> stage.getScene().setRoot(schermataMenuAttrezzature));

        HBox boxAzioni = new HBox(10, btnElimina, btnIndietro);
        boxAzioni.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(new Label("Noleggio da eliminare:"), txtCod, btnCerca, boxAzioni);
        stage.getScene().setRoot(layout);
    }

    @SuppressWarnings("unchecked")
    private void mostraSelezionatoreNoleggio(TextField targetField) {
        if (onRichiediNoleggiEliminabili == null) {
            mostraMessaggioEsito(false, "", "Impossibile recuperare la lista dei noleggi.");
            return;
        }
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Seleziona Noleggio");

        TableView<StoricoNoleggio> tabella = new TableView<>();
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        TableColumn<StoricoNoleggio, Integer> colCod = new TableColumn<>("Codice");
        colCod.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().codNoleggio()));
        TableColumn<StoricoNoleggio, String> colNome = new TableColumn<>("Nome e Cognome");
        colNome.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().nome() + " " + cell.getValue().cognome()));
        TableColumn<StoricoNoleggio, String> colAttrezzatura = new TableColumn<>("Attrezzatura");
        colAttrezzatura.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().codAttrezzatura()));
        TableColumn<StoricoNoleggio, LocalDate> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().dataNoleggio()));
        TableColumn<StoricoNoleggio, Integer> colCosto = new TableColumn<>("Costo (€)");
        colCosto.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().costoTotale()));
        tabella.getColumns().addAll(colCod, colNome, colAttrezzatura, colData, colCosto);
        tabella.setItems(FXCollections.observableArrayList(onRichiediNoleggiEliminabili.get()));

        tabella.setRowFactory(tv -> {
            TableRow<StoricoNoleggio> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    targetField.setText(String.valueOf(row.getItem().codNoleggio()));
                    popup.close();
                }
            });
            return row;
        });

        VBox layout = new VBox(10, new Label("Fai doppio clic sul noleggio da eliminare.\nQuelli già pagati non sono eliminabili."), tabella);
        layout.setPadding(new Insets(15));
        popup.setScene(new Scene(layout, 600, 400));
        popup.showAndWait();
    }

    @SuppressWarnings("unchecked")
    private void mostraStoricoNoleggi() {
        TableView<StoricoNoleggio> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<StoricoNoleggio, String> colCf = new TableColumn<>("CF");
        colCf.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().cf()));
        TableColumn<StoricoNoleggio, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().nome()));
        TableColumn<StoricoNoleggio, String> colCognome = new TableColumn<>("Cognome");
        colCognome.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().cognome()));
        TableColumn<StoricoNoleggio, String> colCodAttrezzatura = new TableColumn<>("Codice Attrezzatura");
        colCodAttrezzatura.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().codAttrezzatura()));
        TableColumn<StoricoNoleggio, Integer> colCod = new TableColumn<>("Cod Noleggio");
        colCod.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().codNoleggio()));
        TableColumn<StoricoNoleggio, LocalDate> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().dataNoleggio()));
        TableColumn<StoricoNoleggio, LocalTime> colOra = new TableColumn<>("Ora Inizio");
        colOra.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().oraInizio()));
        TableColumn<StoricoNoleggio, Integer> colDurata = new TableColumn<>("Durata (h)");
        colDurata.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().durataOre()));
        TableColumn<StoricoNoleggio, Integer> colCosto = new TableColumn<>("Costo Tot (€)");
        colCosto.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().costoTotale()));

        table.getColumns().addAll(colCf, colNome, colCognome, colCod, colData, colCodAttrezzatura, colOra, colDurata, colCosto);
        List<StoricoNoleggio> listaPulita = listaStoricoNoleggiAttuali.stream().filter(n -> n != null).toList();
        table.setItems(FXCollections.observableArrayList(listaPulita));

        Button btnIndietro = new Button("Indietro");
        btnIndietro.setOnAction(e -> stage.getScene().setRoot(schermataMenuAttrezzature));

        VBox layout = new VBox(15, new Label("STORICO COMPLETO NOLEGGI"), table, btnIndietro);
        layout.setAlignment(Pos.CENTER); layout.setPadding(new Insets(20));
        stage.getScene().setRoot(layout);
    }

    private void mostraFormAggiungiPrenotazioneCampo() {
        GridPane grid = new GridPane(); grid.setVgap(12); grid.setHgap(15); grid.setAlignment(Pos.CENTER);
        DatePicker datePicker = new DatePicker(LocalDate.now());
        ComboBox<String> cmbCampo = new ComboBox<>();
        cmbCampo.getItems().addAll("Beach Volley", "Beach Tennis", "Calcetto", "Bocce Sabbia", "Bocce Cemento");
        cmbCampo.setValue("Beach Volley");

        TextField txtOraInizio = new TextField("10:00");
        TextField txtOraFine = new TextField("11:00");
        TextField txtCf = new TextField();

        Button btnCercaCf = new Button("🔍 Cerca");
        btnCercaCf.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-weight: bold;");
        btnCercaCf.setOnAction(e -> mostraSelezionatoreCliente(txtCf, onRichiediListaClienti));

        Button btnNuovoCliente = new Button("➕ Nuovo");
        btnNuovoCliente.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        btnNuovoCliente.setOnAction(e -> mostraFormNuovoClienteRapido(txtCf, onSalvaClienteAction));

        HBox boxCf = new HBox(8, txtCf, btnCercaCf, btnNuovoCliente);
        boxCf.setAlignment(Pos.CENTER_LEFT);
        ComboBox<Voce> cmbDipendente = creaComboDipendenti();

        grid.add(new Label("Data Prenotazione:"), 0, 0); grid.add(datePicker, 1, 0);
        grid.add(new Label("Seleziona Campo:"), 0, 1); grid.add(cmbCampo, 1, 1);
        grid.add(new Label("Ora Inizio (HH:mm):"), 0, 2); grid.add(txtOraInizio, 1, 2);
        grid.add(new Label("Ora Fine (HH:mm):"), 0, 3); grid.add(txtOraFine, 1, 3);
        grid.add(new Label("CF Cliente:"), 0, 4); grid.add(boxCf, 1, 4);
        grid.add(new Label("Dipendente:"), 0, 5); grid.add(cmbDipendente, 1, 5);

        Button btnSalva = new Button("Salva Prenotazione Campo");
        btnSalva.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSalva.setOnAction(e -> {
            if (cmbDipendente.getValue() == null) {
                mostraMessaggioEsito(false, "", "Seleziona il dipendente.");
                return;
            }
            try {
                String codCampoDb = switch (cmbCampo.getValue()) {
                    case "Beach Volley" -> "C1";
                    case "Beach Tennis" -> "C2";
                    case "Calcetto" -> "C3";
                    case "Bocce Sabbia" -> "C4";
                    case "Bocce Cemento" -> "C5";
                    default -> "C1";
                };
                if (onCreaPrenotazioneCampoAction != null) {
                    onCreaPrenotazioneCampoAction.onCrea(datePicker.getValue(), LocalTime.parse(txtOraInizio.getText()),
                            LocalTime.parse(txtOraFine.getText()), codCampoDb, txtCf.getText(), cmbDipendente.getValue().codice());
                    onTornaAllaMappa.run();
                }
            } catch (Exception ex) {
                mostraMessaggioEsito(false, "", "Formato dati non valido.");
            }
        });

        Button btnAnnulla = creaPulsanteIndietro("Indietro", () -> stage.getScene().setRoot(schermataMenuCampi));
        HBox boxAzioni = new HBox(15, btnSalva, btnAnnulla);
        boxAzioni.setAlignment(Pos.CENTER);

        VBox layout = new VBox(25, new Label("INSERISCI PRENOTAZIONE CAMPO"), grid, boxAzioni);
        layout.setAlignment(Pos.CENTER); layout.setPadding(new Insets(30));
        stage.getScene().setRoot(layout);
    }

    private void mostraFormEliminaPrenotazioneCampo() {
        VBox layout = new VBox(15); layout.setAlignment(Pos.CENTER);
        TextField txtCod = new TextField(); txtCod.setMaxWidth(200);
        txtCod.setEditable(false);
        txtCod.setPromptText("Seleziona dalla lista");
        Button btnCerca = new Button("🔍 Cerca Prenotazione Campo");
        btnCerca.setOnAction(e -> mostraSelezionatorePrenotazioneCampo(txtCod));

        Button btnElimina = new Button("Elimina Definitivamente");
        btnElimina.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnElimina.setOnAction(e -> {
            try {
                if (onEliminaPrenotazioneCampoAction != null) {
                    onEliminaPrenotazioneCampoAction.accept(Integer.parseInt(txtCod.getText()));
                    onTornaAllaMappa.run();
                }
            } catch (NumberFormatException ex) {
                mostraMessaggioEsito(false, "", "Seleziona prima una prenotazione dalla lista.");
            }
        });

        Button btnIndietro = new Button("Annulla");
        btnIndietro.setOnAction(e -> stage.getScene().setRoot(schermataMenuCampi));

        HBox boxAzioni = new HBox(10, btnElimina, btnIndietro);
        boxAzioni.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(new Label("Prenotazione campo da eliminare:"), txtCod, btnCerca, boxAzioni);
        stage.getScene().setRoot(layout);
    }

    @SuppressWarnings("unchecked")
    private void mostraSelezionatorePrenotazioneCampo(TextField targetField) {
        if (onRichiediStoricoPrenotazioniCampo == null) {
            mostraMessaggioEsito(false, "", "Impossibile recuperare la lista delle prenotazioni dei campi.");
            return;
        }
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Seleziona Prenotazione Campo");

        TableView<StoricoPrenotazioneCampo> tabella = new TableView<>();
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        TableColumn<StoricoPrenotazioneCampo, Integer> colCod = new TableColumn<>("Codice");
        colCod.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().codPrenotazioneCampo()));
        TableColumn<StoricoPrenotazioneCampo, String> colNome = new TableColumn<>("Nome e Cognome");
        colNome.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().nome() + " " + cell.getValue().cognome()));
        TableColumn<StoricoPrenotazioneCampo, String> colCampo = new TableColumn<>("Campo");
        colCampo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().nomeCampo()));
        TableColumn<StoricoPrenotazioneCampo, LocalDate> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().dataPrenotazione()));
        TableColumn<StoricoPrenotazioneCampo, String> colOrario = new TableColumn<>("Orario");
        colOrario.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().oraInizio() + " - " + cell.getValue().oraFine()));
        tabella.getColumns().addAll(colCod, colNome, colCampo, colData, colOrario);
        tabella.setItems(FXCollections.observableArrayList(onRichiediStoricoPrenotazioniCampo.get()));

        tabella.setRowFactory(tv -> {
            TableRow<StoricoPrenotazioneCampo> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    targetField.setText(String.valueOf(row.getItem().codPrenotazioneCampo()));
                    popup.close();
                }
            });
            return row;
        });

        VBox layout = new VBox(10, new Label("Fai doppio clic sulla prenotazione da eliminare:"), tabella);
        layout.setPadding(new Insets(15));
        popup.setScene(new Scene(layout, 600, 400));
        popup.showAndWait();
    }

    @SuppressWarnings("unchecked")
    private void mostraStoricoPrenotazioniCampo(List<StoricoPrenotazioneCampo> storico) {
        TableView<StoricoPrenotazioneCampo> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<StoricoPrenotazioneCampo, String> colCf = new TableColumn<>("CF");
        colCf.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().cf()));

        TableColumn<StoricoPrenotazioneCampo, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().nome()));

        TableColumn<StoricoPrenotazioneCampo, String> colCognome = new TableColumn<>("Cognome");
        colCognome.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().cognome()));

        TableColumn<StoricoPrenotazioneCampo, Integer> colCod = new TableColumn<>("Cod. Pren.");
        colCod.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().codPrenotazioneCampo()));

        TableColumn<StoricoPrenotazioneCampo, LocalDate> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().dataPrenotazione()));

        TableColumn<StoricoPrenotazioneCampo, LocalTime> colOraInizio = new TableColumn<>("Ora Inizio");
        colOraInizio.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().oraInizio()));

        TableColumn<StoricoPrenotazioneCampo, LocalTime> colOraFine = new TableColumn<>("Ora Fine");
        colOraFine.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().oraFine()));

        TableColumn<StoricoPrenotazioneCampo, String> colCampo = new TableColumn<>("Campo");
        colCampo.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().nomeCampo()));

        table.getColumns().addAll(colCf, colNome, colCognome, colCod, colData, colOraInizio, colOraFine, colCampo);
        List<StoricoPrenotazioneCampo> listaPulita = storico != null
                ? storico.stream().filter(p -> p != null).toList()
                : List.of();
        table.setItems(FXCollections.observableArrayList(listaPulita));

        Button btnIndietro = new Button("Indietro");
        btnIndietro.setOnAction(e -> stage.getScene().setRoot(schermataMenuCampi));

        VBox layout = new VBox(15, new Label("STORICO PRENOTAZIONI CAMPI"), table, btnIndietro);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        stage.getScene().setRoot(layout);
    }

}