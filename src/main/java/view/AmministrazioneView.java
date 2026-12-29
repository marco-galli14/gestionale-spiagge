package view;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import model.Attrezzatura;
import model.Cliente;
import model.Zona;
import view.MainView.*;

public class AmministrazioneView extends BaseView {

    private Parent schermataMenuAltro;

    private OnSalvaClienteListener onSalvaClienteAction;
    private Supplier<List<Cliente>> onRichiediListaClienti;
    private Consumer<Integer> onCreaGruppoCompletoAction;
    private BiConsumer<String, Integer> onAssegnaGruppoClienteAction;
    private OnSalvaHotelListener onSalvaHotelAction;
    private OnSalvaDipendenteCompletoListener onSalvaDipendenteCompletoAction;
    private OnSalvaStagioneListener onSalvaStagioneAction;
    private Supplier<List<Zona>> onRichiediZone;
    private Supplier<List<Attrezzatura>> onRichiediAttrezzature;

    public AmministrazioneView(Stage stage, Runnable onTornaAllaMappa) {
        super(stage, onTornaAllaMappa);
    }

    public void setOnSalvaClienteAction(OnSalvaClienteListener l) { this.onSalvaClienteAction = l; }
    public void setOnRichiediListaClienti(Supplier<List<Cliente>> l) { this.onRichiediListaClienti = l; }
    public void setOnCreaGruppoCompletoAction(Consumer<Integer> l) { this.onCreaGruppoCompletoAction = l; }
    public void setOnAssegnaGruppoClienteAction(BiConsumer<String, Integer> l) { this.onAssegnaGruppoClienteAction = l; }
    public void setOnSalvaHotelAction(OnSalvaHotelListener l) { this.onSalvaHotelAction = l; }
    public void setOnSalvaDipendenteCompletoAction(OnSalvaDipendenteCompletoListener l) { this.onSalvaDipendenteCompletoAction = l; }
    public void setOnRichiediZone(Supplier<List<Zona>> l) { this.onRichiediZone = l; }
    public void setOnRichiediAttrezzature(Supplier<List<Attrezzatura>> l) { this.onRichiediAttrezzature = l; }
    public void setOnSalvaStagioneAction(OnSalvaStagioneListener l) { this.onSalvaStagioneAction = l; }

    public void mostraMenu() {
        Label titolo = new Label("MENU CONFIGURAZIONE E AMMINISTRAZIONE");
        titolo.setFont(new Font("System Bold", 22));

        Button btnCliente = creaPulsanteSezione("Registra Nuovo Cliente", 40);
        Button btnGruppo = creaPulsanteSezione("Crea Nuovo Gruppo", 40);
        Button btnAssegnaGruppo = creaPulsanteSezione("Assegna Gruppo a Cliente", 40);
        Button btnHotel = creaPulsanteSezione("Aggiungi Hotel Convenzionato", 40);
        Button btnDipendente = creaPulsanteSezione("Aggiungi Dipendente", 40);
        Button btnStagione = creaPulsanteSezione("Nuova Stagione e Tariffe", 40);
        Button btnIndietro = creaPulsanteIndietro("⬅ Torna alla Mappa", onTornaAllaMappa);

        btnCliente.setOnAction(e -> mostraFormNuovoClienteRapido(null, onSalvaClienteAction));
        btnGruppo.setOnAction(e -> mostraFormCreaGruppo());
        btnAssegnaGruppo.setOnAction(e -> mostraFormAssegnaGruppo());
        btnHotel.setOnAction(e -> mostraFormNuovoHotel());
        btnDipendente.setOnAction(e -> mostraFormNuovoDipendente());
        btnStagione.setOnAction(e -> mostraFormNuovaStagione());

        VBox contentBox = new VBox(10, titolo, btnCliente, btnGruppo, btnAssegnaGruppo, btnHotel, btnDipendente, btnStagione, btnIndietro);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(30));

        ScrollPane scroll = new ScrollPane(contentBox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        this.schermataMenuAltro = scroll;
        stage.getScene().setRoot(schermataMenuAltro);
    }

    private void mostraFormCreaGruppo() {
        Dialog<ButtonType> dialog = new Dialog<>(); dialog.setTitle("Crea Nuovo Gruppo");
        GridPane grid = new GridPane(); grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));
        TextField txtSconto = new TextField();
        grid.add(new Label("Sconto Gruppo (%):"), 0, 0); grid.add(txtSconto, 1, 0);
        dialog.getDialogPane().setContent(grid); dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK && onCreaGruppoCompletoAction != null) {
                try {
                    onCreaGruppoCompletoAction.accept(Integer.parseInt(txtSconto.getText().trim()));
                } catch (Exception ex) {
                    mostraMessaggioEsito(false, "", "Lo sconto deve essere un numero intero.");
                }
            }
        });
    }

    private void mostraFormAssegnaGruppo() {
        Dialog<ButtonType> dialog = new Dialog<>(); dialog.setTitle("Assegna o Rimuovi Gruppo a Cliente");
        GridPane grid = new GridPane(); grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));

        TextField txtCf = new TextField(); txtCf.setPromptText("Inserisci o cerca CF");
        Button btnCercaCf = new Button("🔍 Cerca");
        btnCercaCf.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-weight: bold;");
        btnCercaCf.setOnAction(e -> mostraSelezionatoreCliente(txtCf, onRichiediListaClienti));
        HBox boxCf = new HBox(8, txtCf, btnCercaCf);

        ComboBox<Voce> cmbGruppo = creaComboGruppi("Nessuno (rimuovi dal gruppo)");
        cmbGruppo.setPromptText("Seleziona gruppo");
        grid.add(new Label("CF Cliente:"), 0, 0); grid.add(boxCf, 1, 0);
        grid.add(new Label("Gruppo:"), 0, 1); grid.add(cmbGruppo, 1, 1);

        dialog.getDialogPane().setContent(grid); dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK && onAssegnaGruppoClienteAction != null) {
                if (cmbGruppo.getValue() == null) {
                    mostraMessaggioEsito(false, "", "Seleziona un gruppo, oppure \"Nessuno\" per rimuovere il cliente dal gruppo.");
                    return;
                }
                onAssegnaGruppoClienteAction.accept(txtCf.getText().trim(), cmbGruppo.getValue().codice());
            }
        });
    }

    private void mostraFormNuovoHotel() {
        Dialog<ButtonType> dialog = new Dialog<>(); dialog.setTitle("Nuovo Hotel Convenzionato");
        GridPane grid = new GridPane(); grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));
        TextField txtNome = new TextField(), txtSconto = new TextField();
        grid.add(new Label("Nome Hotel:"), 0, 0); grid.add(txtNome, 1, 0);
        grid.add(new Label("Sconto Hotel (%):"), 0, 1); grid.add(txtSconto, 1, 1);
        dialog.getDialogPane().setContent(grid); dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK && onSalvaHotelAction != null) {
                if (txtNome.getText().trim().isEmpty()) {
                    mostraMessaggioEsito(false, "", "Il nome dell'hotel è obbligatorio.");
                    return;
                }
                try {
                    onSalvaHotelAction.onSalva(txtNome.getText().trim(), Integer.parseInt(txtSconto.getText().trim()));
                } catch (Exception ex) {
                    mostraMessaggioEsito(false, "", "Lo sconto deve essere un numero intero.");
                }
            }
        });
    }

    private void mostraFormNuovoDipendente() {
        Dialog<ButtonType> dialog = new Dialog<>(); dialog.setTitle("Registra Dipendente");
        GridPane grid = new GridPane(); grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));
        TextField txtNome = new TextField(), txtCognome = new TextField(), txtUser = new TextField();
        PasswordField txtPwd = new PasswordField(); TextField txtRuolo = new TextField();

        grid.add(new Label("Nome:"), 0, 0); grid.add(txtNome, 1, 0);
        grid.add(new Label("Cognome:"), 0, 1); grid.add(txtCognome, 1, 1);
        grid.add(new Label("Username:"), 0, 2); grid.add(txtUser, 1, 2);
        grid.add(new Label("Password:"), 0, 3); grid.add(txtPwd, 1, 3);
        grid.add(new Label("Ruolo:"), 0, 4); grid.add(txtRuolo, 1, 4);

        dialog.getDialogPane().setContent(grid); dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK && onSalvaDipendenteCompletoAction != null) {
                if (txtNome.getText().trim().isEmpty() || txtCognome.getText().trim().isEmpty() || txtUser.getText().trim().isEmpty()
                        || txtPwd.getText().trim().isEmpty() || txtRuolo.getText().trim().isEmpty()) {
                    mostraMessaggioEsito(false, "", "Tutti i campi del dipendente sono obbligatori.");
                    return;
                }
                onSalvaDipendenteCompletoAction.onSalva(txtNome.getText().trim(), txtCognome.getText().trim(),
                        txtUser.getText().trim(), txtPwd.getText().trim(), txtRuolo.getText().trim());
            }
        });
    }

    /** Crea una stagione insieme alle tariffe: il prezzo è obbligatorio per ogni zona e attrezzatura. */
    private void mostraFormNuovaStagione() {
        List<Zona> zone = onRichiediZone != null ? onRichiediZone.get() : List.of();
        List<Attrezzatura> attrezzature = onRichiediAttrezzature != null ? onRichiediAttrezzature.get() : List.of();
        if (zone.isEmpty() || attrezzature.isEmpty()) {
            mostraMessaggioEsito(false, "", "Impossibile recuperare zone e attrezzature: la stagione non può essere creata senza tariffe.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>(); dialog.setTitle("Nuova Stagione e Tariffe");
        GridPane grid = new GridPane(); grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));
        TextField txtCod = new TextField(); DatePicker dpInizio = new DatePicker(LocalDate.now()), dpFine = new DatePicker(LocalDate.now().plusMonths(3));
        grid.add(new Label("Cod. Stagione (es. Alta26):"), 0, 0); grid.add(txtCod, 1, 0);
        grid.add(new Label("Data Inizio:"), 0, 1); grid.add(dpInizio, 1, 1);
        grid.add(new Label("Data Fine:"), 0, 2); grid.add(dpFine, 1, 2);
        grid.add(new Label("Ombrelloni: tariffa giornaliera (€), obbligatoria"), 0, 3, 2, 1);

        Map<Integer, TextField> campiZone = new LinkedHashMap<>();
        int riga = 4;
        for (Zona zona : zone) {
            campiZone.put(zona.getCodZona(), aggiungiCampoTariffa(grid, riga++, "Zona " + zona.getCodZona() + " - " + zona.getNomeZona()));
        }

        grid.add(new Label("Noleggi: tariffa oraria (€), obbligatoria"), 0, riga++, 2, 1);
        Map<String, TextField> campiAttrezzature = new LinkedHashMap<>();
        for (Attrezzatura a : attrezzature) {
            campiAttrezzature.put(a.getCodAttrezzatura(), aggiungiCampoTariffa(grid, riga++, a.getCodAttrezzatura() + " - " + a.getTipo()));
        }

        dialog.getDialogPane().setContent(grid); dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Se i dati non sono validi o il salvataggio fallisce, il form resta aperto con i valori inseriti
        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(ActionEvent.ACTION, e -> {
            Map<Integer, Integer> tariffeZone = leggiTariffe(campiZone);
            Map<String, Integer> tariffeNoleggi = tariffeZone != null ? leggiTariffe(campiAttrezzature) : null;
            if (tariffeNoleggi == null || onSalvaStagioneAction == null
                    || !onSalvaStagioneAction.onSalva(txtCod.getText().trim(), dpInizio.getValue(), dpFine.getValue(), tariffeZone, tariffeNoleggi)) {
                e.consume();
            }
        });
        dialog.showAndWait();
    }

    /** Aggiunge al form una riga "nome: [prezzo]"; il nome resta associato al campo per i messaggi di errore. */
    private TextField aggiungiCampoTariffa(GridPane grid, int riga, String nome) {
        TextField campo = new TextField();
        campo.setUserData(nome);
        grid.add(new Label(nome + ":"), 0, riga);
        grid.add(campo, 1, riga);
        return campo;
    }

    /** Legge i prezzi per codice; se uno manca o non è valido avvisa l'utente e restituisce null. */
    private <K> Map<K, Integer> leggiTariffe(Map<K, TextField> campi) {
        Map<K, Integer> tariffe = new LinkedHashMap<>();
        for (Map.Entry<K, TextField> campo : campi.entrySet()) {
            String testo = campo.getValue().getText().trim();
            if (!testo.matches("\\d{1,4}") || Integer.parseInt(testo) == 0) {
                mostraMessaggioEsito(false, "", "Inserisci un prezzo intero tra 1 e 9999 per \"" + campo.getValue().getUserData() + "\".");
                return null;
            }
            tariffe.put(campo.getKey(), Integer.parseInt(testo));
        }
        return tariffe;
    }
}
