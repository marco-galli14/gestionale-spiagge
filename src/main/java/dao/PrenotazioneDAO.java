package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import common.Pair;
import common.StoricoPrenotazione;
import model.Prenotazione;

public class PrenotazioneDAO {

    public int addPrenotazione(LocalDate dataInizio, LocalDate dataFine,
                                int codDipendente, String cf) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return addPrenotazione(conn, dataInizio, dataFine, codDipendente, cf);
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * Come {@link #addPrenotazione(LocalDate, LocalDate, int, String)}, ma usa una connessione
     * esistente (per eseguire l'insert dentro una transazione).
     */
    public int addPrenotazione(Connection conn, LocalDate dataInizio, LocalDate dataFine,
                               int codDipendente, String cf) throws SQLException {
        String sql = "INSERT INTO prenotazione (DataInizio, DataFine, PrezzoTotale, " +
                     "StatoPagamento, CodDipendente, CF, CodPacchetto, ID_gruppo) " +
                     "VALUES (?, ?, 0, 0, ?, ?, NULL, " +
                     "(SELECT c.ID_gruppo FROM cliente c WHERE c.CF = ?));";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setDate(1, Date.valueOf(dataInizio));
            stmt.setDate(2, Date.valueOf(dataFine));
            stmt.setInt(3, codDipendente);
            stmt.setString(4, cf);
            stmt.setString(5, cf);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
            return -1;
        }
    }

    public boolean updatePacchettoSconto(int codPrenotazione) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return updatePacchettoSconto(conn, codPrenotazione);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Come {@link #updatePacchettoSconto(int)}, ma usa una connessione esistente. */
    public boolean updatePacchettoSconto(Connection conn, int codPrenotazione) throws SQLException {
        String sql = "UPDATE prenotazione p " +
                     "SET p.CodPacchetto = (" +
                         "CASE " +
                             "WHEN (DATEDIFF(p.DataFine, p.DataInizio) + 1) BETWEEN 3 AND 6 THEN 'PACK1' " +
                             "WHEN (DATEDIFF(p.DataFine, p.DataInizio) + 1) BETWEEN 7 AND 29 THEN 'PACK2' " +
                             "WHEN (DATEDIFF(p.DataFine, p.DataInizio) + 1) BETWEEN 30 AND 89 THEN 'PACK3' " +
                             "WHEN (DATEDIFF(p.DataFine, p.DataInizio) + 1) BETWEEN 90 AND 120 THEN 'PACK4' " +
                             "ELSE NULL " +
                         "END) " +
                     "WHERE p.CodPrenotazione = ?;";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, codPrenotazione);
            return stmt.executeUpdate() > 0;
        }
    }

    /** Ricalcola il prezzo della prenotazione. I noleggi sono esclusi: hanno un conto separato. */
    public boolean updateCostoTotale(int codPrenotazione) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return updateCostoTotale(conn, codPrenotazione);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Come {@link #updateCostoTotale(int)}, ma usa una connessione esistente: dentro una
     * transazione la query vede anche le righe appena inserite e non ancora confermate.
     */
    public boolean updateCostoTotale(Connection conn, int codPrenotazione) throws SQLException {
        String sql = "UPDATE prenotazione p \n" +
                     "LEFT JOIN pacchetto_sconto ps ON p.CodPacchetto = ps.CodPacchetto \n" +
                     "SET p.PrezzoTotale = ROUND(( \n" +
                         "( \n" +
                             "COALESCE(( \n" +
                                 "SELECT SUM(tz.TariffaGiornaliera) \n" +
                                 "FROM prenotazione_giornaliera pg \n" +
                                 "JOIN ombrellone o ON pg.Numero = o.Numero \n" +
                                 "JOIN tariffa_zona tz ON o.CodZona = tz.CodZona \n" +
                                 "JOIN stagione st ON tz.CodStagione = st.CodStagione \n" +
                                 "WHERE pg.CodPrenotazione = p.CodPrenotazione \n" +
                                 "AND pg.DataRiferimento BETWEEN st.DataInizio AND st.DataFine \n" +
                             "), 0) + \n" +
                             "COALESCE(( \n" +
                                 "SELECT SUM(a.Quantita * s.Costo) \n" +
                                 "FROM allestimento a \n" +
                                 "JOIN seduta s ON a.CodSeduta = s.CodSeduta \n" +
                                 "WHERE a.CodPrenotazione = p.CodPrenotazione \n" +
                             "), 0) \n" +
                         ") \n" +
                         "* (1 - COALESCE(ps.PercentualeSconto, 0) / 100.0) \n" +
                         "* (1 - COALESCE(( \n" +
                             "SELECT h.ScontoHotel \n" +
                             "FROM cliente c \n" +
                             "JOIN hotel h ON c.CodHotel = h.CodHotel \n" +
                             "WHERE c.CF = p.CF \n" +
                         "), 0) / 100.0) \n" +
                         "* (1 - CASE \n" +
                             "WHEN p.ID_gruppo IS NULL THEN 0 \n" +
                             "WHEN ( \n" +
                                 "SELECT COUNT(DISTINCT pg_g.Numero) \n" +
                                 "FROM prenotazione_giornaliera pg_g \n" +
                                 "WHERE pg_g.CodPrenotazione = p.CodPrenotazione \n" +
                             ") >= ( \n" +
                                 "SELECT COUNT(*) / 2.0 \n" +
                                 "FROM cliente c_grp \n" +
                                 "WHERE c_grp.ID_gruppo = p.ID_gruppo \n" +
                             ") THEN ( \n" +
                                 "SELECT g.ScontoGruppo \n" +
                                 "FROM gruppo g \n" +
                                 "WHERE g.ID_gruppo = p.ID_gruppo \n" +
                             ") \n" +
                             "ELSE 0 \n" +
                         "END / 100.0) \n" +
                     "), 0) \n" +
                     "WHERE p.CodPrenotazione = ? ;";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, codPrenotazione);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateStatoPagamento(int codPrenotazione) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return updateStatoPagamento(conn, codPrenotazione);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Come {@link #updateStatoPagamento(int)}, ma usa una connessione esistente. */
    public boolean updateStatoPagamento(Connection conn, int codPrenotazione) throws SQLException {
        String sql = "UPDATE prenotazione p \n" +
                     "SET p.StatoPagamento = CASE \n" +
                         "WHEN ( \n" +
                             "SELECT COALESCE(SUM(pg.Importo), 0) \n" +
                             "FROM pagamento pg \n" +
                             "WHERE pg.CodPrenotazione = p.CodPrenotazione \n" +
                         ") >= p.PrezzoTotale \n" +
                         "THEN 1 \n" +
                         "ELSE 0 \n" +
                     "END \n" +
                     "WHERE p.CodPrenotazione = ?;";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, codPrenotazione);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean eliminaPrenotazione(int codPrenotazione) {
        String sql = "DELETE FROM prenotazione WHERE CodPrenotazione = ?;";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, codPrenotazione);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Pair<Prenotazione, Integer>> getPrenotazioniNonSaldate() {
        List<Pair<Prenotazione, Integer>> nonSaldate = new ArrayList<>();

        String sql = "SELECT p.*, " +
                     "ROUND(p.PrezzoTotale - COALESCE(( " +
                         "SELECT SUM(pag.Importo) " +
                         "FROM pagamento pag " +
                         "WHERE pag.CodPrenotazione = p.CodPrenotazione " +
                     "), 0)) AS ImportoResiduo " +
                     "FROM prenotazione p " +
                     "WHERE ROUND(p.PrezzoTotale - COALESCE(( " +
                         "SELECT SUM(pag.Importo) " +
                         "FROM pagamento pag " +
                         "WHERE pag.CodPrenotazione = p.CodPrenotazione " +
                     "), 0)) > 0";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                int codP = rs.getInt("CodPrenotazione");
                LocalDate datI = rs.getDate("DataInizio").toLocalDate();
                LocalDate datF = rs.getDate("DataFine").toLocalDate();
                int prezzo = rs.getInt("PrezzoTotale");
                boolean statoPag = rs.getBoolean("StatoPagamento");
                int cd = rs.getInt("CodDipendente");
                String cf = rs.getString("CF");
                String cp = rs.getString("CodPacchetto");
                Integer idGruppo = rs.getObject("ID_gruppo") != null ? rs.getInt("ID_gruppo") : null;

                int importoResiduo = rs.getInt("ImportoResiduo");

                Prenotazione pren = new Prenotazione(codP, datI, datF, prezzo, statoPag, cd, cf, cp, idGruppo);
                nonSaldate.add(new Pair<>(pren, importoResiduo));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return nonSaldate;
    }

    public List<StoricoPrenotazione> getStoricoPrenotazioni() {
        return leggiStorico("");
    }

    /** Le prenotazioni senza alcun pagamento (nemmeno un acconto): solo queste si possono eliminare. */
    public List<StoricoPrenotazione> getPrenotazioniEliminabili() {
        return leggiStorico(" AND NOT EXISTS (SELECT 1 FROM pagamento pg WHERE pg.CodPrenotazione = p.CodPrenotazione)");
    }

    private List<StoricoPrenotazione> leggiStorico(String filtro) {
        List<StoricoPrenotazione> storicoPrenotazioni = new ArrayList<>();
        String query = "SELECT c.CF, c.Nome, c.Cognome, p.CodPrenotazione, p.DataInizio, p.DataFine, p.PrezzoTotale " +
                       "FROM cliente c, prenotazione p " +
                       "WHERE c.CF = p.CF" + filtro;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String cf = rs.getString("CF");
                String nome = rs.getString("Nome");
                String cognome = rs.getString("Cognome");
                int codPrenotazione = rs.getInt("CodPrenotazione");
                LocalDate dataInizio = rs.getDate("DataInizio").toLocalDate();
                LocalDate dataFine = rs.getDate("DataFine").toLocalDate();
                int prezzoTotale = rs.getInt("PrezzoTotale");

                storicoPrenotazioni.add(new StoricoPrenotazione(cf, nome, cognome, codPrenotazione, dataInizio, dataFine, prezzoTotale));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return storicoPrenotazioni;
    }
}