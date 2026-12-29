package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Gruppo;

public class GruppoDAO {

    /** Inserisce un gruppo e restituisce il codice generato dal database, oppure -1 in caso di errore. */
    public int insertGruppo(int scontoGruppo) {
        String query = "INSERT INTO gruppo (ScontoGruppo) VALUES (?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, scontoGruppo);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public List<Gruppo> getGruppi() {
        List<Gruppo> gruppi = new ArrayList<>();
        String query = "SELECT ID_gruppo, ScontoGruppo FROM gruppo ORDER BY ID_gruppo";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                gruppi.add(new Gruppo(rs.getInt("ID_gruppo"), rs.getInt("ScontoGruppo")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return gruppi;
    }
}
