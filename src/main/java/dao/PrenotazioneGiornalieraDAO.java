package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.PrenotazioneGiornaliera;

public class PrenotazioneGiornalieraDAO {

    public boolean addPrenotazioneGiornaliera(int codPrenotazione, int numero, LocalDate dataRiferimento) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return addPrenotazioneGiornaliera(conn, codPrenotazione, numero, dataRiferimento);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Come {@link #addPrenotazioneGiornaliera(int, int, LocalDate)}, ma usa una connessione esistente. */
    public boolean addPrenotazioneGiornaliera(Connection conn, int codPrenotazione, int numero,
                                              LocalDate dataRiferimento) throws SQLException {
        String sql = "INSERT INTO prenotazione_giornaliera (CodPrenotazione, Numero, DataRiferimento) " +
                        "VALUES (?, ?, ?);";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, codPrenotazione);
            stmt.setInt(2, numero);
            stmt.setDate(3, Date.valueOf(dataRiferimento));

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Sostituisce un ombrellone con un altro in un singolo giorno della prenotazione, usando una
     * connessione esistente. Gli altri ombrelloni della stessa prenotazione non vengono toccati.
     *
     * @return false se in quel giorno la prenotazione non comprende l'ombrellone da sostituire.
     */
    public boolean updateOmbrellone(Connection conn, int nuovoNumero, int codPrenotazione, int vecchioNumero,
                                    LocalDate dataRiferimento) throws SQLException {
        String sql = "UPDATE prenotazione_giornaliera " +
                        "SET Numero = ? " +
                        "WHERE CodPrenotazione = ? " +
                        "AND Numero = ? " +
                        "AND DataRiferimento = ?;";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, nuovoNumero);
            stmt.setInt(2, codPrenotazione);
            stmt.setInt(3, vecchioNumero);
            stmt.setDate(4, Date.valueOf(dataRiferimento));

            return stmt.executeUpdate() > 0;
        }
    }

    public List<PrenotazioneGiornaliera> getPrenotazioniGiornaliere(int codPrenotazione) {
        List<PrenotazioneGiornaliera> prenGiorn = new ArrayList<>();

        String sql = "SELECT * \n" +
                        "FROM prenotazione_giornaliera \n" +
                        "WHERE CodPrenotazione = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, codPrenotazione);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int codP = rs.getInt("CodPrenotazione");
                    int numero = rs.getInt("Numero");
                    LocalDate dataRiferimento = rs.getDate("DataRiferimento").toLocalDate();

                    PrenotazioneGiornaliera preno = new PrenotazioneGiornaliera(codP, numero, dataRiferimento);
                    prenGiorn.add(preno);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return prenGiorn;
    }

}
