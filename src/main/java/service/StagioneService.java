package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;

import dao.DatabaseConnection;
import dao.StagioneDAO;
import dao.TariffaNoleggioDAO;
import dao.TariffaZonaDAO;

/** Operazioni sulle stagioni che coinvolgono più tabelle e devono essere atomiche. */
public class StagioneService {

    private final StagioneDAO stagioneDao;
    private final TariffaZonaDAO tariffaZonaDao;
    private final TariffaNoleggioDAO tariffaNoleggioDao;

    public StagioneService(StagioneDAO stagioneDao, TariffaZonaDAO tariffaZonaDao,
                           TariffaNoleggioDAO tariffaNoleggioDao) {
        this.stagioneDao = stagioneDao;
        this.tariffaZonaDao = tariffaZonaDao;
        this.tariffaNoleggioDao = tariffaNoleggioDao;
    }

    /**
     * Crea la stagione, la tariffa giornaliera di ogni zona e la tariffa oraria di ogni attrezzatura
     * in un'unica transazione: se un inserimento fallisce non viene salvato nulla, quindi non restano stagioni senza prezzi.
     *
     * @param tariffePerZona tariffa giornaliera per codice zona.
     * @param tariffePerAttrezzatura tariffa oraria per codice attrezzatura.
     * @return true se stagione e tariffe sono state salvate.
     */
    public boolean creaStagioneConTariffe(String codStagione, LocalDate dataInizio, LocalDate dataFine,
                                          Map<Integer, Integer> tariffePerZona,
                                          Map<String, Integer> tariffePerAttrezzatura) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                boolean ok = stagioneDao.inserisciStagione(conn, codStagione, dataInizio, dataFine);
                for (Map.Entry<Integer, Integer> tariffa : tariffePerZona.entrySet()) {
                    ok = ok && tariffaZonaDao.inserisciTariffaZona(conn, codStagione, tariffa.getKey(), tariffa.getValue());
                }
                for (Map.Entry<String, Integer> tariffa : tariffePerAttrezzatura.entrySet()) {
                    ok = ok && tariffaNoleggioDao.inserisciTariffaNoleggio(conn, codStagione, tariffa.getKey(), tariffa.getValue());
                }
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
}
