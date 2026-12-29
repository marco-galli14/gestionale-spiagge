package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import model.Stagione;

public class StagioneDAO {

    /**
     * Cerca una stagione che abbia almeno un giorno in comune con l'intervallo indicato (estremi inclusi).
     *
     * @return la prima stagione sovrapposta, oppure null se il periodo è libero.
     */
    public Stagione trovaStagioneSovrapposta(LocalDate dataInizio, LocalDate dataFine) throws SQLException {
        String query = "SELECT CodStagione, DataInizio, DataFine FROM stagione " +
                       "WHERE DataInizio <= ? AND DataFine >= ? ORDER BY DataInizio LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setDate(1, java.sql.Date.valueOf(dataFine));
            pstmt.setDate(2, java.sql.Date.valueOf(dataInizio));

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next()
                        ? new Stagione(rs.getString("CodStagione"), rs.getDate("DataInizio").toLocalDate(),
                                rs.getDate("DataFine").toLocalDate())
                        : null;
            }
        }
    }

    /** Inserisce la stagione usando una connessione esistente. */
    public boolean inserisciStagione(Connection conn, String codStagione, LocalDate dataInizio, LocalDate dataFine)
            throws SQLException {
        String query = "INSERT INTO STAGIONE (CodStagione, DataInizio, DataFine) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, codStagione);
            pstmt.setDate(2, java.sql.Date.valueOf(dataInizio));
            pstmt.setDate(3, java.sql.Date.valueOf(dataFine));

            return pstmt.executeUpdate() > 0;
        }
    }
}
