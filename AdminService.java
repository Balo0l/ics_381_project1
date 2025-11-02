package org.example.horse_race_database_system;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminService {

    /** Insert a Race + all RaceResults atomically. Returns the new raceId. */
    public String addRaceWithResults(AddRaceController.RaceDTO race,
                                     List<AddRaceController.RaceResultDTO> results) throws Exception {

        String insertRace = """
            INSERT INTO Race (raceId, raceName, trackName, raceDate, raceTime)
            VALUES (?, ?, ?, ?, ?)
            """;

        String insertResult = """
            INSERT INTO RaceResults (raceId, horseId, results, prize)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection c = Db.getConnection()) {
            c.setAutoCommit(false);
            String raceId = nextRaceId(c); // gets next raceId

            try (PreparedStatement pr = c.prepareStatement(insertRace)) {
                pr.setString(1, raceId);
                pr.setString(2, race.raceName());
                pr.setString(3, race.trackName());
                pr.setDate(4, Date.valueOf(race.raceDate()));
                pr.setTime(5, Time.valueOf(race.raceTime() + ":00")); // "HH:mm" -> "HH:mm:00"
                pr.executeUpdate();
            }

            try (PreparedStatement prr = c.prepareStatement(insertResult)) {
                for (var rr : results) {
                    prr.setString(1, raceId);
                    prr.setString(2, rr.horseId());
                    prr.setString(3, String.valueOf(rr.position())); // your column 'results' is VARCHAR
                    prr.setBigDecimal(4, rr.prize());
                    prr.addBatch();
                }
                prr.executeBatch();
            }

            c.commit();
            return raceId;
        }
    }

    /** Track names for ComboBox. */
    public List<String> listTrackNames() throws SQLException {
        String sql = "SELECT trackName FROM Track ORDER BY trackName";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<String> list = new ArrayList<>();
            while (rs.next()) list.add(rs.getString(1));
            return list;
        }
    }

    /** Horses for results table’s ComboBox (id + name). */
    public List<AddRaceController.HorseOption> listHorses() throws SQLException {
        String sql = "SELECT horseId, horseName FROM Horse ORDER BY horseName";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<AddRaceController.HorseOption> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new AddRaceController.HorseOption(
                        rs.getString("horseId"),
                        rs.getString("horseName")));
            }
            return list;
        }
    }



    private String nextRaceId(Connection c) throws SQLException {
        String sql = """
        SELECT COALESCE(MAX(CAST(SUBSTRING(raceId, 5) AS UNSIGNED)), 0) + 1
        FROM Race WHERE raceId LIKE 'race%';
    """;
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return "race" + rs.getInt(1);
        }
    }



}
