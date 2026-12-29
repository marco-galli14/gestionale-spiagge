package controller;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import dao.AllestimentoDAO;
import dao.OmbrelloneDAO;
import dao.PrenotazioneDAO;
import dao.PrenotazioneGiornalieraDAO;
import model.Ombrellone;
import service.PrenotazioneService;
import view.OmbrelloniView;

public class PrenotazioneSpiaggiaController {

    private final OmbrelloniView view;
    private final PrenotazioneDAO prenotazioneDao;
    private final OmbrelloneDAO ombrelloneDao;
    private final PrenotazioneGiornalieraDAO prenotazioneGiornalieraDao;
    private final AllestimentoDAO allestimentoDao;
    private final PrenotazioneService prenotazioneService;
    private final Runnable onAggiornaMappa;

    public PrenotazioneSpiaggiaController(OmbrelloniView view, Runnable onAggiornaMappa) {
        this.view = view;
        this.onAggiornaMappa = onAggiornaMappa;
        this.prenotazioneDao = new PrenotazioneDAO();
        this.ombrelloneDao = new OmbrelloneDAO();
        this.prenotazioneGiornalieraDao = new PrenotazioneGiornalieraDAO();
        this.allestimentoDao = new AllestimentoDAO();
        this.prenotazioneService = new PrenotazioneService(prenotazioneDao, prenotazioneGiornalieraDao, allestimentoDao);

        inizializzaListener();
    }

    /** Restituisce gli ombrelloni richiesti che non sono liberi per tutto l'intervallo. */
    private List<Integer> ombrelloniNonDisponibili(List<Integer> richiesti, LocalDate dataInizio, LocalDate dataFine) {
        List<Integer> liberi = ombrelloneDao.getOmbrelloniDisponibili(dataInizio, dataFine).stream()
                .map(Ombrellone::getNumero)
                .toList();
        return richiesti.stream().filter(n -> !liberi.contains(n)).toList();
    }

    private void inizializzaListener() {
        view.setOnRichiediStoricoPrenotazioniList(prenotazioneDao::getStoricoPrenotazioni);
        view.setOnRichiediPrenotazioniEliminabili(prenotazioneDao::getPrenotazioniEliminabili);

        view.setOnRichiediOmbrelloniDisponibili((dataInizio, dataFine) -> {
            List<Ombrellone> disponibili = ombrelloneDao.getOmbrelloniDisponibili(dataInizio, dataFine);
            return disponibili.stream().map(Ombrellone::getNumero).collect(Collectors.toList());
        });

        view.setOnCreaPrenotazioneAction((dataInizio, dataFine, codDip, cf, ombrelloni, lettini, sdraio, sedie) -> {
            if (dataInizio == null || dataFine == null || dataInizio.isAfter(dataFine)) {
                view.mostraMessaggioEsito(false, "", "Seleziona un intervallo di date valido.");
                return;
            }
            if (ombrelloni.isEmpty()) {
                view.mostraMessaggioEsito(false, "", "Seleziona almeno un ombrellone.");
                return;
            }
            List<Integer> occupati = ombrelloniNonDisponibili(ombrelloni, dataInizio, dataFine);
            if (!occupati.isEmpty()) {
                view.mostraMessaggioEsito(false, "", "Ombrelloni non disponibili nel periodo scelto: " + occupati);
                return;
            }

            int codPren = prenotazioneService.creaPrenotazioneCompleta(dataInizio, dataFine, codDip, cf,
                    ombrelloni, lettini, sdraio, sedie);
            if (codPren != -1) {
                view.mostraMessaggioEsito(true, "Prenotazione " + codPren + " creata con successo!", "");
                onAggiornaMappa.run();
            } else {
                view.mostraMessaggioEsito(false, "", "Impossibile creare la prenotazione: nessun dato è stato salvato.");
            }
        });

        view.setOnEliminaPrenotazioneSpiaggiaAction(codPren -> {
            boolean ok = prenotazioneDao.eliminaPrenotazione(codPren);
            view.mostraMessaggioEsito(ok, "Prenotazione eliminata con successo.", "Impossibile eliminare la prenotazione: controlla che non ci siano pagamenti registrati.");
            onAggiornaMappa.run();
        });

        view.setOnModificaAllestimentoGiornaliero((codPren, numOmb, data, lettini, sdraio, sedie) -> {
            boolean presente = prenotazioneGiornalieraDao.getPrenotazioniGiornaliere(codPren).stream()
                    .anyMatch(g -> g.getNumero() == numOmb && g.getDataRiferimento().equals(data));
            if (!presente) {
                view.mostraMessaggioEsito(false, "", "La prenotazione " + codPren + " non comprende l'ombrellone "
                        + numOmb + " nella data scelta.");
                return;
            }

            boolean ok = prenotazioneService.modificaAllestimento(codPren, numOmb, data, lettini, sdraio, sedie);
            view.mostraMessaggioEsito(ok, "Allestimento aggiornato e prezzo ricalcolato con successo!",
                    "Modifica non riuscita: l'allestimento precedente non è stato cambiato.");
            if (ok) {
                onAggiornaMappa.run();
            }
        });

        view.setOnRichiediAllestimentiGiorno((codPren, numOmb, data) -> allestimentoDao.getAllestimenti(codPren, numOmb, data));

        view.setOnRichiediStoricoPrenotazioni(() -> view.mostraStoricoPrenotazioni(prenotazioneDao.getStoricoPrenotazioni()));

        view.setOnRichiediPrenotazioniGiornaliere(codPren ->
            view.mostraPrenotazioniGiornaliere(prenotazioneGiornalieraDao.getPrenotazioniGiornaliere(codPren))
        );

        view.setOnRichiediGiorniPrenotazione(prenotazioneGiornalieraDao::getPrenotazioniGiornaliere);

        view.setOnModificaOmbrelloneAction((codPren, vecchioOmb, nuovoOmb, dataInizio, dataFine) -> {
            int giorniModificati = prenotazioneService.sostituisciOmbrellone(codPren, vecchioOmb, nuovoOmb, dataInizio, dataFine);
            if (giorniModificati > 0) {
                view.mostraMessaggioEsito(true, "Ombrellone " + vecchioOmb + " sostituito con il " + nuovoOmb
                        + ". Giorni modificati: " + giorniModificati + ".", "");
                onAggiornaMappa.run();
            } else if (giorniModificati == 0) {
                view.mostraMessaggioEsito(false, "", "L'ombrellone " + vecchioOmb + " non fa parte della prenotazione in quelle date.");
            } else {
                view.mostraMessaggioEsito(false, "", "Modifica non riuscita: nessun giorno è stato cambiato.");
            }
        });
    }
}