package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class TariffaZonaDAO {

    /** Inserisce la tariffa giornaliera di una zona usando una connessione esistente. */
    public boolean inserisciTariffaZona(Connection conn, String codStagione, int codZona, int tariffaGiornaliera)
            throws SQLException {
        String query = "INSERT INTO TARIFFA_ZONA (CodStagione, CodZona, TariffaGiornaliera) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, codStagione);
            pstmt.setInt(2, codZona);
            pstmt.setInt(3, tariffaGiornaliera);

            return pstmt.executeUpdate() > 0;
        }
    }
}
