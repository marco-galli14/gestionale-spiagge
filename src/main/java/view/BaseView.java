package view;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Cliente;
import model.Dipendente;
import model.Gruppo;
import model.Hotel;
import view.MainView.OnSalvaClienteListener;

public abstract class BaseView {

    protected final Stage stage;
    protected final Runnable onTornaAllaMappa;

    private Supplier<List<Dipendente>> onRichiediListaDipendenti;
    private Supplier<List<Gruppo>> onRichiediListaGruppi;
    private Supplier<List<Hotel>> onRichiediListaHotel;

    /** Voce di un menu a tendina: mostra la descrizione e conserva il codice (null = nessuna scelta). */
    protected record Voce(Integer codice, String descrizione) {
        @Override
        public String toString() {
            return descrizione;
        }
    }

    public BaseView(Stage stage, Runnable onTornaAllaMappa) {
        this.stage = stage;
        this.onTornaAllaMappa = onTornaAllaMappa;
    }

    public void setOnRichiediListaDipendenti(Supplier<List<Dipendente>> l) { this.onRichiediListaDipendenti = l; }
    public void setOnRichiediListaGruppi(Supplier<List<Gruppo>> l) { this.onRichiediListaGruppi = l; }
    public void setOnRichiediListaHotel(Supplier<List<Hotel>> l) { this.onRichiediListaHotel = l; }

    protected ComboBox<Voce> creaComboDipendenti() {
        ComboBox<Voce> combo = creaCombo(onRichiediListaDipendenti,
                d -> new Voce(d.getCodDipendente(), d.getCodDipendente() + " - " + d.getNome() + " " + d.getCognome()));
        combo.setPromptText("Seleziona dipendente");
        return combo;
    }

    /** Elenco dei gruppi, preceduto da una voce senza codice con il testo indicato. */
    protected ComboBox<Voce> creaComboGruppi(String testoNessuno) {
        ComboBox<Voce> combo = creaCombo(onRichiediListaGruppi,
                g -> new Voce(g.getIdGruppo(), "Gruppo " + g.getIdGruppo() + " (sconto " + g.getScontoGruppo() + "%)"));
        combo.getItems().add(0, new Voce(null, testoNessuno));
        return combo;
    }

    private ComboBox<Voce> creaComboHotel() {
        ComboBox<Voce> combo = creaCombo(onRichiediListaHotel,
                h -> new Voce(h.getCodHotel(), h.getNomeHotel() + " (sconto " + h.getScontoHotel() + "%)"));
        combo.getItems().add(0, new Voce(null, "Nessuno"));
        return combo;
    }

    private <T> ComboBox<Voce> creaCombo(Supplier<List<T>> elenco, Function<T, Voce> creaVoce) {
        ComboBox<Voce> combo = new ComboBox<>();
        combo.setPrefWidth(220);
        if (elenco != null) {
            combo.getItems().addAll(elenco.get().stream().map(creaVoce).toList());
        }
        return combo;
    }

    protected Button creaPulsanteSezione(String testo, double altezza) {
        Button btn = new Button(testo);
        btn.setPrefSize(160, altezza);
        btn.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6;");
        return btn;
    }

    protected Button creaPulsanteIndietro(String testo, Runnable azione) {
        Button btn = new Button(testo);
        btn.setPrefSize(180, 38);
        btn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        btn.setOnAction(e -> azione.run());
        return btn;
    }

    public void mostraMessaggioEsito(boolean successo, String msgSuccesso, String msgErrore) {
        Alert alert = new Alert(successo ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
        alert.setTitle(successo ? "Operazione completata" : "Errore");
        alert.setHeaderText(null);
        alert.setContentText(successo ? msgSuccesso : msgErrore);
        alert.showAndWait();
    }

    @SuppressWarnings("unchecked")
    public void mostraSelezionatoreCliente(TextField targetField, Supplier<List<Cliente>> supplierClienti) {
        if (supplierClienti == null) {
            mostraMessaggioEsito(false, "", "Impossibile recuperare la lista dei clienti.");
            return;
        }
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Seleziona Cliente");
        TextField txtFiltro = new TextField();
        txtFiltro.setPromptText("Filtra per Nome, Cognome o CF...");

        TableView<Cliente> tabella = new TableView<>();
        TableColumn<Cliente, String> colCf = new TableColumn<>("CF");
        colCf.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCf()));
        TableColumn<Cliente, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNome()));
        TableColumn<Cliente, String> colCognome = new TableColumn<>("Cognome");
        colCognome.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCognome()));
        tabella.getColumns().addAll(colCf, colNome, colCognome);
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        List<Cliente> clienti = supplierClienti.get();
        ObservableList<Cliente> masterData = FXCollections.observableArrayList(clienti != null ? clienti : new ArrayList<>());
        FilteredList<Cliente> filteredData = new FilteredList<>(masterData, p -> true);

        txtFiltro.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredData.setPredicate(cliente -> {
                if (newVal == null || newVal.isEmpty()) return true;
                String filter = newVal.toLowerCase();
                return (cliente.getCf() != null && cliente.getCf().toLowerCase().contains(filter))
                        || (cliente.getNome() != null && cliente.getNome().toLowerCase().contains(filter))
                        || (cliente.getCognome() != null && cliente.getCognome().toLowerCase().contains(filter));
            });
        });

        tabella.setItems(filteredData);
        tabella.setRowFactory(tv -> {
            TableRow<Cliente> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    targetField.setText(row.getItem().getCf());
                    popup.close();
                }
            });
            return row;
        });

        VBox layout = new VBox(10, new Label("Cerca e fai doppio clic sul cliente per selezionarlo:"), txtFiltro, tabella);
        layout.setPadding(new Insets(15));
        popup.setScene(new Scene(layout, 480, 400));
        popup.showAndWait();
    }

    public void mostraFormNuovoClienteRapido(TextField targetField, OnSalvaClienteListener onSalvaClienteAction) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Registra Nuovo Cliente");
        GridPane grid = new GridPane();
        grid.setVgap(10); grid.setHgap(10); grid.setPadding(new Insets(20));

        TextField txtCf = new TextField(), txtNome = new TextField(), txtCognome = new TextField();
        TextField txtEmail = new TextField(), txtTelefono = new TextField();
        ComboBox<Voce> cmbHotel = creaComboHotel(), cmbGruppo = creaComboGruppi("Nessuno");
        cmbHotel.getSelectionModel().selectFirst();
        cmbGruppo.getSelectionModel().selectFirst();

        grid.add(new Label("Codice Fiscale:"), 0, 0); grid.add(txtCf, 1, 0);
        grid.add(new Label("Nome:"), 0, 1); grid.add(txtNome, 1, 1);
        grid.add(new Label("Cognome:"), 0, 2); grid.add(txtCognome, 1, 2);
        grid.add(new Label("Email:"), 0, 3); grid.add(txtEmail, 1, 3);
        grid.add(new Label("Telefono:"), 0, 4); grid.add(txtTelefono, 1, 4);
        grid.add(new Label("Hotel (opzionale):"), 0, 5); grid.add(cmbHotel, 1, 5);
        grid.add(new Label("Gruppo (opzionale):"), 0, 6); grid.add(cmbGruppo, 1, 6);

        Button btnSalva = new Button("Salva Cliente");
        btnSalva.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSalva.setOnAction(e -> {
            if (txtCf.getText().trim().isEmpty() || txtNome.getText().trim().isEmpty() || txtCognome.getText().trim().isEmpty()
                    || txtEmail.getText().trim().isEmpty() || txtTelefono.getText().trim().isEmpty()) {
                mostraMessaggioEsito(false, "", "CF, Nome, Cognome, Email e Telefono sono obbligatori.");
                return;
            }
            if (onSalvaClienteAction != null) {
                onSalvaClienteAction.onSalva(txtCf.getText().trim(), txtNome.getText().trim(), txtCognome.getText().trim(),
                        txtEmail.getText().trim(), txtTelefono.getText().trim(), cmbHotel.getValue().codice(), cmbGruppo.getValue().codice());
                if (targetField != null) targetField.setText(txtCf.getText().trim());
                popup.close();
            }
        });

        Button btnAnnulla = new Button("Annulla");
        btnAnnulla.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAnnulla.setOnAction(e -> popup.close());

        HBox boxBottoni = new HBox(10, btnSalva, btnAnnulla);
        boxBottoni.setAlignment(Pos.CENTER_RIGHT);
        VBox layout = new VBox(15, new Label("REGISTRAZIONE NUOVO CLIENTE"), grid, boxBottoni);
        layout.setPadding(new Insets(15));
        popup.setScene(new Scene(layout, 420, 400));
        popup.showAndWait();
    }
}