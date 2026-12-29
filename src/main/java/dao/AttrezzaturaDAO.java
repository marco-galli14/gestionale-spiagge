package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Attrezzatura;

public class AttrezzaturaDAO {

    /** Tutte le attrezzature noleggiabili, in ordine di codice. */
    public List<Attrezzatura> getAttrezzature() {
        List<Attrezzatura> attrezzature = new ArrayList<>();
        String query = "SELECT CodAttrezzatura, Tipo FROM attrezzatura ORDER BY CodAttrezzatura";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                attrezzature.add(new Attrezzatura(rs.getString("CodAttrezzatura"), rs.getString("Tipo")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return attrezzature;
    }
}
