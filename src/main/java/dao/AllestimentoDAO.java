package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Allestimento;

public class AllestimentoDAO {

    /** Inserisce un allestimento usando una connessione esistente. */
    public boolean addAllestimento(Connection conn, String codSeduta, int codPrenotazione, int numero,
                                   LocalDate dataRiferimento, int quantita) throws SQLException {
        String sql = "INSERT INTO allestimento (CodSeduta, CodPrenotazione, Numero, DataRiferimento, Quantita) " +
                        "VALUES (?, ?, ?, ?, ?);";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codSeduta);
            stmt.setInt(2, codPrenotazione);
            stmt.setInt(3, numero);
            stmt.setDate(4, Date.valueOf(dataRiferimento));
            stmt.setInt(5, quantita);

            return stmt.executeUpdate() > 0;
        }
    }

    /** Elimina un allestimento usando una connessione esistente. */
    public boolean deleteAllestimento(Connection conn, String codSeduta, int codPrenotazione, int numero,
                                      LocalDate dataRiferimento) throws SQLException {
        String sql = "DELETE FROM allestimento " +
                        "WHERE CodSeduta = ? " +
                        "AND CodPrenotazione = ? " +
                        "AND Numero = ? " +
                        "AND DataRiferimento = ?;";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codSeduta);
            stmt.setInt(2, codPrenotazione);
            stmt.setInt(3, numero);
            stmt.setDate(4, Date.valueOf(dataRiferimento));

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Ritorna una lista con tutti gli allestimenti di una certa Prenotazione Giornaliera.
     * 
     * @param codPrenotazione
     * @param numero
     * @param dataRiferimento
     * @return
     */
    public List<Allestimento> getAllestimenti(int codPrenotazione, int numero, LocalDate dataRiferimento) {
        List<Allestimento> allestimenti = new ArrayList<>();

        String sql = "SELECT * " +
                        "FROM allestimento " +
                        "WHERE CodPrenotazione = ? " +
                        "AND Numero = ? " +
                        "AND DataRiferimento = ?;";
        
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, codPrenotazione);
            pstmt.setInt(2, numero);
            pstmt.setDate(3, Date.valueOf(dataRiferimento));

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String codSeduta = rs.getString("CodSeduta");
                    int codP = rs.getInt("CodPrenotazione");
                    int n = rs.getInt("Numero");
                    LocalDate dRif = rs.getDate("DataRiferimento").toLocalDate();
                    int q = rs.getInt("Quantita");

                    Allestimento al = new Allestimento(codSeduta, codP, n, dRif, q);
                    allestimenti.add(al);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return allestimenti;
    }
}
