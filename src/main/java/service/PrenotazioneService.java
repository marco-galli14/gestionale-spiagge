package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import dao.AllestimentoDAO;
import dao.DatabaseConnection;
import dao.PrenotazioneDAO;
import dao.PrenotazioneGiornalieraDAO;

/**
 * Operazioni sulle prenotazioni che coinvolgono più tabelle e devono essere atomiche.
 * I DAO eseguono le singole query; qui si decide quali eseguire insieme in un'unica transazione.
 */
public class PrenotazioneService {

    private final PrenotazioneDAO prenotazioneDao;
    private final PrenotazioneGiornalieraDAO prenotazioneGiornalieraDao;
    private final AllestimentoDAO allestimentoDao;

    public PrenotazioneService(PrenotazioneDAO prenotazioneDao,
                               PrenotazioneGiornalieraDAO prenotazioneGiornalieraDao,
                               AllestimentoDAO allestimentoDao) {
        this.prenotazioneDao = prenotazioneDao;
        this.prenotazioneGiornalieraDao = prenotazioneGiornalieraDao;
        this.allestimentoDao = allestimentoDao;
    }

    /**
     * Crea una prenotazione completa in un'unica transazione: la prenotazione, una prenotazione
     * giornaliera per ogni ombrellone e ogni giorno dell'intervallo, gli allestimenti richiesti,
     * il pacchetto sconto e il prezzo totale. Se un qualsiasi passo fallisce, viene fatto il
     * rollback e sul database non resta nulla.
     *
     * @return il codice della prenotazione creata, oppure -1 in caso di errore.
     */
    public int creaPrenotazioneCompleta(LocalDate dataInizio, LocalDate dataFine, int codDipendente, String cf,
                                        List<Integer> ombrelloni, int lettini, int sdraio, int sedie) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // inizio transazione
            try {
                int codPren = prenotazioneDao.addPrenotazione(conn, dataInizio, dataFine, codDipendente, cf);
                if (codPren == -1) {
                    conn.rollback();
                    return -1;
                }
                prenotazioneDao.updatePacchettoSconto(conn, codPren);

                for (int numOmb : ombrelloni) {
                    LocalDate giorno = dataInizio;
                    while (!giorno.isAfter(dataFine)) {
                        boolean ok = prenotazioneGiornalieraDao.addPrenotazioneGiornaliera(conn, codPren, numOmb, giorno)
                                && aggiungiSeduta(conn, "LET", codPren, numOmb, giorno, lettini)
                                && aggiungiSeduta(conn, "SDR", codPren, numOmb, giorno, sdraio)
                                && aggiungiSeduta(conn, "SED", codPren, numOmb, giorno, sedie);
                        if (!ok) {
                            conn.rollback();
                            return -1;
                        }
                        giorno = giorno.plusDays(1);
                    }
                }

                // Stessa connessione: la query vede le righe inserite sopra, non ancora confermate.
                prenotazioneDao.updateCostoTotale(conn, codPren);

                conn.commit(); // fine transazione: tutte le modifiche diventano definitive
                return codPren;
            } catch (SQLException e) {
                conn.rollback(); // annulla tutto quello che è stato fatto nella transazione
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * Sostituisce un ombrellone della prenotazione con un altro in tutti i giorni dell'intervallo,
     * poi ricalcola prezzo e stato del pagamento. È un'unica transazione: se in un giorno il nuovo
     * ombrellone è occupato, non viene modificato nessun giorno. Gli allestimenti seguono il nuovo
     * ombrellone grazie a ON UPDATE CASCADE.
     *
     * @return il numero di giorni modificati (0 se l'ombrellone non è nella prenotazione in quelle
     *         date), oppure -1 in caso di errore.
     */
    public int sostituisciOmbrellone(int codPren, int vecchioOmb, int nuovoOmb, LocalDate dataInizio, LocalDate dataFine) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int giorniModificati = 0;
                for (LocalDate giorno = dataInizio; !giorno.isAfter(dataFine); giorno = giorno.plusDays(1)) {
                    if (prenotazioneGiornalieraDao.updateOmbrellone(conn, nuovoOmb, codPren, vecchioOmb, giorno)) {
                        giorniModificati++;
                    }
                }
                if (giorniModificati > 0) {
                    prenotazioneDao.updateCostoTotale(conn, codPren);
                    prenotazioneDao.updateStatoPagamento(conn, codPren);
                }
                conn.commit();
                return giorniModificati;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * Sostituisce l'allestimento di un ombrellone in un singolo giorno, poi ricalcola prezzo e stato
     * del pagamento. È un'unica transazione: in caso di errore resta l'allestimento precedente.
     *
     * @return true se la modifica è stata salvata, false se non è cambiato nulla per un errore.
     */
    public boolean modificaAllestimento(int codPren, int numOmb, LocalDate giorno, int lettini, int sdraio, int sedie) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (String codSeduta : List.of("LET", "SDR", "SED")) {
                    allestimentoDao.deleteAllestimento(conn, codSeduta, codPren, numOmb, giorno);
                }
                boolean ok = aggiungiSeduta(conn, "LET", codPren, numOmb, giorno, lettini)
                        && aggiungiSeduta(conn, "SDR", codPren, numOmb, giorno, sdraio)
                        && aggiungiSeduta(conn, "SED", codPren, numOmb, giorno, sedie)
                        && prenotazioneDao.updateCostoTotale(conn, codPren)
                        && prenotazioneDao.updateStatoPagamento(conn, codPren);
                if (!ok) {
                    conn.rollback();
                    return false;
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Inserisce un allestimento solo se la quantità è positiva; altrimenti non fa nulla. */
    private boolean aggiungiSeduta(Connection conn, String codSeduta, int codPren, int numOmb,
                                   LocalDate giorno, int quantita) throws SQLException {
        return quantita <= 0 || allestimentoDao.addAllestimento(conn, codSeduta, codPren, numOmb, giorno, quantita);
    }
}
