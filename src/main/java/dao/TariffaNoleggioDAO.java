package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class TariffaNoleggioDAO {

    /** Inserisce la tariffa oraria di un'attrezzatura usando una connessione esistente. */
    public boolean inserisciTariffaNoleggio(Connection conn, String codStagione, String codAttrezzatura, int tariffaOraria)
            throws SQLException {
        String query = "INSERT INTO tariffa_noleggio (CodStagione, CodAttrezzatura, TariffaOraria) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, codStagione);
            pstmt.setString(2, codAttrezzatura);
            pstmt.setInt(3, tariffaOraria);

            return pstmt.executeUpdate() > 0;
        }
    }
}
