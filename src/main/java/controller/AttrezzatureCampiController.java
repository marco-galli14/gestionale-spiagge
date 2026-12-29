package controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import common.StoricoPrenotazioneCampo;
import dao.NoleggioAttrezzaturaDAO;
import dao.PrenotazioneCampoDAO;
import view.AttrezzatureCampiView;

public class AttrezzatureCampiController {

    private final AttrezzatureCampiView view;
    private final NoleggioAttrezzaturaDAO noleggioDao;
    private final PrenotazioneCampoDAO campoDao;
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
        this.onAggiornaMappa = onAggiornaMappa;

        inizializzaListener();
    }

    private void inizializzaListener() {
        view.setOnCreaNoleggioAction((data, oraInizio, durata, cf, codDip, codAttrezzatura) -> {
            if (!noleggioDao.esisteTariffa(codAttrezzatura, data)) {
                view.mostraMessaggioEsito(false, "", "Nessuna tariffa per " + codAttrezzatura + " in data " + data
                        + ": noleggio non salvato. Controlla che esista una stagione con le tariffe per quella data.");
                return;
            }

            int codNol = noleggioDao.inserisciNoleggioAttrezzatura(data, oraInizio, durata, cf, codDip, codAttrezzatura);
            if (codNol != -1) {
                noleggioDao.aggiornaCostoTotaleNoleggio(codNol);

                view.mostraMessaggioEsito(true, "Noleggio salvato con successo!", "");
                onAggiornaMappa.run();
            } else {
                view.mostraMessaggioEsito(false, "", "Errore durante il salvataggio del noleggio.");
            }
        });

        view.setOnRichiediNoleggiEliminabili(noleggioDao::getNoleggiNonSaldati);

        view.setOnEliminaNoleggioAction(codNoleggio -> {
            boolean ok = noleggioDao.eliminaNoleggioAttrezzatura(codNoleggio);
            view.mostraMessaggioEsito(ok, "Noleggio eliminato con successo.", "Impossibile eliminare il noleggio: controlla che non sia già stato pagato.");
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