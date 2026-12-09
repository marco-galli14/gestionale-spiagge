package controller;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import common.StoricoPrenotazioneCampo;
import dao.DatabaseConnection;
import dao.NoleggioAttrezzaturaDAO;
import dao.PrenotazioneCampoDAO;
import dao.PrenotazioneDAO;
import view.AttrezzatureCampiView;

public class AttrezzatureCampiController {

    private final AttrezzatureCampiView view;
    private final NoleggioAttrezzaturaDAO noleggioDao;
    private final PrenotazioneCampoDAO campoDao;
    private final PrenotazioneDAO prenotazioneDao;
    private final Runnable onAggiornaMappa;

    private static final Map<String, String> NOMI_CAMPI_BY_CODICE = Map.of(
        "C1", "Beach Volley",
        "C2", "Beach Tennis",
        "C3", "Calcetto",
        "C4", "Bocce Sabbia",
        "C5", "Bocce Cemento"
    );

    public AttrezzatureCampiController(AttrezzatureCampiView view, NoleggioAttrezzaturaDAO noleggioDao, Runnable onAggiornaMappa) {
        this.view = view;
        this.noleggioDao = noleggioDao;
        this.campoDao = new PrenotazioneCampoDAO();
        this.prenotazioneDao = new PrenotazioneDAO();
        this.onAggiornaMappa = onAggiornaMappa;

        inizializzaListener();
    }

    private void inizializzaListener() {
        view.setOnCreaNoleggioAction((data, oraInizio, durata, cf, codDip, codAttrezzatura) -> {
            int codNol = noleggioDao.inserisciNoleggioAttrezzatura(data, oraInizio, durata, cf, codDip, codAttrezzatura);
            if (codNol != -1) {
                noleggioDao.aggiornaCostoTotaleNoleggio(codNol);

                Integer codPrenAttiva = trovaCodPrenotazioneAttiva(cf, data);
                if (codPrenAttiva != null) {
                    prenotazioneDao.updateCostoTotale(codPrenAttiva);
                    prenotazioneDao.updateStatoPagamento(codPrenAttiva);
                }

                view.mostraMessaggioEsito(true, "Noleggio salvato con successo!", "");
                onAggiornaMappa.run();
            } else {
                view.mostraMessaggioEsito(false, "", "Errore durante il salvataggio del noleggio.");
            }
        });

        view.setOnEliminaNoleggioAction(codNoleggio -> {
            Integer codPrenCollegata = trovaCodPrenotazioneDaNoleggio(codNoleggio);
            boolean ok = noleggioDao.eliminaNoleggioAttrezzatura(codNoleggio);
            if (ok && codPrenCollegata != null) {
                prenotazioneDao.updateCostoTotale(codPrenCollegata);
                prenotazioneDao.updateStatoPagamento(codPrenCollegata);
            }
            view.mostraMessaggioEsito(ok, "Noleggio eliminato con successo.", "Errore durante l'eliminazione del noleggio.");
            onAggiornaMappa.run();
        });

        view.setOnCreaPrenotazioneCampoAction((data, oraInizio, oraFine, codCampo, cf, codDip) -> {
            if (data == null || oraInizio == null || oraFine == null || !oraInizio.isBefore(oraFine)) {
                view.mostraMessaggioEsito(false, "", "Intervallo orario non valido: l'ora di inizio deve precedere l'ora di fine.");
                return;
            }

            if (isCampoOccupato(data, oraInizio, oraFine, codCampo)) {
                view.mostraMessaggioEsito(false, "", "Campo già prenotato in quella data e fascia oraria.");
                return;
            }

            boolean ok = campoDao.inserisciPrenotazioneCampo(data, oraInizio, oraFine, codCampo, cf, codDip);
            view.mostraMessaggioEsito(ok, "Prenotazione campo salvata con successo!", "Errore durante il salvataggio della prenotazione campo.");
            onAggiornaMappa.run();
        });

        view.setOnEliminaPrenotazioneCampoAction(codCampi -> {
            boolean ok = campoDao.eliminaPrenotazioneCampo(codCampi);
            view.mostraMessaggioEsito(ok, "Prenotazione campo eliminata.", "Errore durante l'eliminazione.");
            onAggiornaMappa.run();
        });

        view.setOnRichiediStoricoPrenotazioniCampo(campoDao::getStoricoPrenotazioneCampo);
    }

    private Integer trovaCodPrenotazioneAttiva(String cf, LocalDate data) {
        String query = "SELECT CodPrenotazione FROM Prenotazione " +
                       "WHERE CF = ? AND ? BETWEEN DataInizio AND DataFine LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, cf);
            pstmt.setDate(2, Date.valueOf(data));
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("CodPrenotazione");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private Integer trovaCodPrenotazioneDaNoleggio(int codNoleggio) {
        String query = "SELECT CodPrenotazione FROM noleggio_attrezzatura WHERE CodNoleggio = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, codNoleggio);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int val = rs.getInt("CodPrenotazione");
                    return rs.wasNull() ? null : val;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private boolean isCampoOccupato(LocalDate data, LocalTime oraInizio, LocalTime oraFine, String codCampo) {
        if (codCampo == null) {
            return true;
        }

        String nomeCampoTarget = NOMI_CAMPI_BY_CODICE.getOrDefault(codCampo.trim().toUpperCase(), codCampo.trim());
        List<StoricoPrenotazioneCampo> storico = campoDao.getStoricoPrenotazioneCampo();

        for (StoricoPrenotazioneCampo p : storico) {
            if (p.dataPrenotazione() != null && p.oraInizio() != null && p.oraFine() != null && p.nomeCampo() != null) {
                boolean stessoCampo = p.nomeCampo().trim().equalsIgnoreCase(nomeCampoTarget);
                boolean stessaData = data.equals(p.dataPrenotazione());
                boolean sovrapposto = p.oraInizio().isBefore(oraFine) && p.oraFine().isAfter(oraInizio);

                if (stessoCampo && stessaData && sovrapposto) {
                    return true;
                }
            }
        }
        return false;
    }
}