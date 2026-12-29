package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Hotel;

public class HotelDAO {

    /** Inserisce un hotel e restituisce il codice generato dal database, oppure -1 in caso di errore. */
    public int insertHotel(String nomeHotel, int scontoHotel) {
        String query = "INSERT INTO hotel (NomeHotel, ScontoHotel) VALUES (?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, nomeHotel);
            ps.setInt(2, scontoHotel);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public List<Hotel> getHotel() {
        List<Hotel> hotel = new ArrayList<>();
        String query = "SELECT CodHotel, NomeHotel, ScontoHotel FROM hotel ORDER BY NomeHotel";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hotel.add(new Hotel(rs.getInt("CodHotel"), rs.getString("NomeHotel"), rs.getInt("ScontoHotel")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return hotel;
    }
}
