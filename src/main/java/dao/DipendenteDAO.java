package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import common.Pair;
import model.Dipendente;

public class DipendenteDAO {

    /** Inserisce un dipendente e restituisce il codice generato dal database, oppure -1 in caso di errore. */
    public int insertDipendente(String nome, String cognome, String username, String pwd, String ruolo) {
        String query = "INSERT INTO dipendente (Nome, Cognome, Username, Pwd, Ruolo) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, nome);
            ps.setString(2, cognome);
            ps.setString(3, username);
            ps.setString(4, pwd);
            ps.setString(5, ruolo);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    /** Elenco dei dipendenti per i menu a tendina: username e password non vengono letti. */
    public List<Dipendente> getDipendenti() {
        List<Dipendente> dipendenti = new ArrayList<>();
        String query = "SELECT CodDipendente, Nome, Cognome, Ruolo FROM dipendente ORDER BY Cognome, Nome";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                dipendenti.add(new Dipendente(rs.getInt("CodDipendente"), rs.getString("Nome"),
                        rs.getString("Cognome"), null, null, rs.getString("Ruolo")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dipendenti;
    }

    public Pair<Dipendente, Integer> getDipendenteWithMostPrenotazioni() {

        String query = "SELECT d.CodDipendente, d.Nome, d.Cognome, COUNT(p.CodPrenotazione) as NumeroPrenotazioni " +
                        "FROM dipendente d, prenotazione p " +
                        "WHERE d.CodDipendente = p.CodDipendente " +
                        "GROUP BY d.CodDipendente, d.Nome, d.Cognome " +
                        "ORDER BY NumeroPrenotazioni DESC " +
                        "LIMIT 1";

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(query);
                ResultSet rs = ps.executeQuery()) {
    

                    if (rs.next()) {
                        int codDipendente = rs.getInt("CodDipendente");
                        String nome = rs.getString("Nome");
                        String cognome = rs.getString("Cognome");
                        int numeroPrenotazioni = rs.getInt("NumeroPrenotazioni");
                        // Assuming you have a constructor that takes these parameters
                        return new Pair<>(new Dipendente(codDipendente, nome, cognome, null, null, null), numeroPrenotazioni);
                    } else {
                        return null; // No dipendente found
                    }
    
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
    }

    public Pair<Dipendente, Integer> getDipendenteWithMostNoleggi() {

        String query = "SELECT d.CodDipendente, d.Nome, d.Cognome, d.Username, d.Pwd, d.Ruolo, COUNT(n.CodNoleggio) as NumeroNoleggi \n" +
                        "FROM dipendente d, noleggio_attrezzatura n \n" +
                        "WHERE d.CodDipendente = n.CodDipendente \n" +
                        "GROUP BY d.CodDipendente, d.Nome, d.Cognome \n" +
                        "ORDER BY NumeroNoleggi DESC \n" +
                        "LIMIT 1";

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(query);
                ResultSet rs = ps.executeQuery()) {
    

                    if (rs.next()) {
                        int codDipendente = rs.getInt("CodDipendente");
                        String nome = rs.getString("Nome");
                        String cognome = rs.getString("Cognome");
                        String user = rs.getString("Username");
                        String pwd = rs.getString("Pwd");
                        String ruolo = rs.getString("Ruolo");
                        int numeroNoleggi = rs.getInt("NumeroNoleggi");
                        // Assuming you have a constructor that takes these parameters
                        return new Pair<>(new Dipendente(codDipendente, nome, cognome, user, pwd, ruolo), numeroNoleggi);
                    } else {
                        return null; // No dipendente found
                    }
    
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
    }

}
