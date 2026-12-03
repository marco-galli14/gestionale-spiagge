package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import common.StoricoPrenotazioneCampo;

public class PrenotazioneCampoDAO {

    public boolean inserisciPrenotazioneCampo(LocalDate dataPrenotazione, LocalTime oraInizio, LocalTime oraFine, String codCampo, String cf, int codDipendente) {
        String query = "INSERT INTO prenotazione_campo (DataPrenotazione, OraInizio, OraFine, CodCampo, CF, CodDipendente) " +
                       "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setDate(1, java.sql.Date.valueOf(dataPrenotazione));
            pstmt.setTime(2, java.sql.Time.valueOf(oraInizio));
            pstmt.setTime(3, java.sql.Time.valueOf(oraFine));
            pstmt.setString(4, codCampo);
            pstmt.setString(5, cf);
            pstmt.setInt(6, codDipendente);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<StoricoPrenotazioneCampo> getStoricoPrenotazioneCampo() {
        List<StoricoPrenotazioneCampo> storicoPrenotazioneCampo = new ArrayList<>();

        String query = "SELECT c.CF, c.Nome, c.Cognome, p.CodPrenotazioneCampo, p.DataPrenotazione, p.OraInizio, p.OraFine, cp.NomeCampo " +
                        "FROM cliente c, prenotazione_campo p, campo cp " +
                        "WHERE c.CF = p.CF AND p.CodCampo = cp.CodCampo";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(query);
            ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String cf = rs.getString("CF");
                String nome = rs.getString("Nome");
                String cognome = rs.getString("Cognome");
                int codPrenotazioneCampo = rs.getInt("CodPrenotazioneCampo");
                LocalDate dataPrenotazione = rs.getDate("DataPrenotazione").toLocalDate();
                LocalTime oraInizio = rs.getTime("OraInizio").toLocalTime();
                LocalTime oraFine = rs.getTime("OraFine").toLocalTime();
                String nomeCampo = rs.getString("NomeCampo");

                storicoPrenotazioneCampo.add(new StoricoPrenotazioneCampo(cf,nome,cognome,codPrenotazioneCampo,dataPrenotazione,
                                                                            oraInizio,oraFine,nomeCampo));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return storicoPrenotazioneCampo;
    }

    public boolean eliminaPrenotazioneCampo(int codPrenotazione) {
        String query = "DELETE FROM prenotazione_campo WHERE CodPrenotazioneCampo = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, codPrenotazione);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}