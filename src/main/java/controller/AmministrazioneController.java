package controller;

import java.sql.SQLException;

import dao.*;
import model.Stagione;
import service.StagioneService;
import view.AmministrazioneView;

public class AmministrazioneController {

    private final AmministrazioneView view;
    private final ClienteDAO clienteDao;
    private final GruppoDAO gruppoDao;
    private final HotelDAO hotelDao;
    private final DipendenteDAO dipendenteDao;
    private final StagioneDAO stagioneDao;
    private final TariffaZonaDAO tariffaZonaDao;
    private final ZonaDAO zonaDao;
    private final AttrezzaturaDAO attrezzaturaDao;
    private final StagioneService stagioneService;
    private final TariffaNoleggioDAO tariffaNoleggioDao;

    public AmministrazioneController(AmministrazioneView view, ClienteDAO clienteDao) {
        this.view = view;
        this.clienteDao = clienteDao;
        this.gruppoDao = new GruppoDAO();
        this.hotelDao = new HotelDAO();
        this.dipendenteDao = new DipendenteDAO();
        this.stagioneDao = new StagioneDAO();
        this.tariffaZonaDao = new TariffaZonaDAO();
        this.zonaDao = new ZonaDAO();
        this.tariffaNoleggioDao = new TariffaNoleggioDAO();
        this.attrezzaturaDao = new AttrezzaturaDAO();
        this.stagioneService = new StagioneService(stagioneDao, tariffaZonaDao, tariffaNoleggioDao);

        inizializzaListener();
    }

    private void inizializzaListener() {
        view.setOnCreaGruppoCompletoAction(sconto -> {
            int idGruppo = gruppoDao.insertGruppo(sconto);
            view.mostraMessaggioEsito(idGruppo != -1, "Gruppo " + idGruppo + " creato con successo!", "Errore durante la creazione del gruppo.");
        });

        view.setOnAssegnaGruppoClienteAction((cf, idGruppo) -> {
            boolean ok = clienteDao.setGroup(cf, idGruppo);
            view.mostraMessaggioEsito(ok, "Gruppo assegnato al cliente con successo!", "Errore durante l'assegnazione del gruppo.");
        });

        view.setOnSalvaHotelAction((nomeHotel, scontoHotel) -> {
            int codHotel = hotelDao.insertHotel(nomeHotel, scontoHotel);
            view.mostraMessaggioEsito(codHotel != -1, "Hotel convenzionato aggiunto con successo! Codice: " + codHotel, "Errore durante il salvataggio dell'hotel.");
        });

        view.setOnSalvaDipendenteCompletoAction((nome, cognome, user, pwd, ruolo) -> {
            int codDip = dipendenteDao.insertDipendente(nome, cognome, user, pwd, ruolo);
            view.mostraMessaggioEsito(codDip != -1, "Dipendente registrato con successo! Codice: " + codDip,
                    "Dipendente non registrato: controlla che lo username non sia già usato.");
        });

        view.setOnRichiediZone(zonaDao::getZone);
        view.setOnRichiediAttrezzature(attrezzaturaDao::getAttrezzature);

        // Restituisce true solo se la stagione è stata salvata: in caso contrario il form resta aperto
        view.setOnSalvaStagioneAction((codStagione, inizio, fine, tariffePerZona, tariffePerAttrezzatura) -> {
            if (codStagione.isEmpty() || codStagione.length() > 10
                    || inizio == null || fine == null || inizio.isAfter(fine)) {
                view.mostraMessaggioEsito(false, "", "Inserisci un codice (massimo 10 caratteri) e un intervallo di date valido.");
                return false;
            }
            try {
                Stagione sovrapposta = stagioneDao.trovaStagioneSovrapposta(inizio, fine);
                if (sovrapposta != null) {
                    view.mostraMessaggioEsito(false, "", "Il periodo si sovrappone alla stagione " + sovrapposta.getCodStagione()
                            + " (dal " + sovrapposta.getDataInizio() + " al " + sovrapposta.getDataFine() + ").");
                    return false;
                }
            } catch (SQLException e) {
                e.printStackTrace();
                view.mostraMessaggioEsito(false, "", "Impossibile verificare le stagioni esistenti: stagione non salvata.");
                return false;
            }
            boolean ok = stagioneService.creaStagioneConTariffe(codStagione, inizio, fine,
                    tariffePerZona, tariffePerAttrezzatura);
            view.mostraMessaggioEsito(ok, "Stagione e tariffe registrate con successo!",
                    "Stagione non salvata: controlla che il codice non sia già usato.");
            return ok;
        });
    }
}
