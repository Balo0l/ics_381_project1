package org.example.horse_race_database_system;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportingDao {

    public List<HorseWithTrainerDTO> listHorsesByOwnerLastName(String ownerLastName) throws SQLException {
        String sql = """
            SELECT h.horseId, h.horseName,
                   COALESCE(CONCAT(t.fname, ' ', t.lname), '') AS trainerName
            FROM Owner o
            JOIN Owns ow ON ow.ownerId = o.ownerId
            JOIN Horse h ON h.horseId = ow.horseId
            LEFT JOIN Trainer t ON t.stableId = h.stableId
            WHERE o.lname LIKE ?
            ORDER BY h.horseName
        """;
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ownerLastName == null || ownerLastName.isBlank() ? "%" : ownerLastName + "%");
            try (ResultSet rs = ps.executeQuery()) {
                List<HorseWithTrainerDTO> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new HorseWithTrainerDTO(
                            rs.getString("horseId"),
                            rs.getString("horseName"),
                            rs.getString("trainerName")));
                }
                return list;
            }
        }
    }

    public List<WinningTrainerDTO> listWinningTrainers() throws SQLException {
        String sql = """
            SELECT COALESCE(CONCAT(tr.fname, ' ', tr.lname), '') AS trainerName,
                   h.horseName,
                   r.raceName,
                   r.trackName,
                   r.raceDate
            FROM RaceResults rr
            JOIN Horse h ON h.horseId = rr.horseId
            JOIN Race r ON r.raceId = rr.raceId
            LEFT JOIN Trainer tr ON tr.stableId = h.stableId
            WHERE rr.results = '1' OR UPPER(rr.results) = 'FIRST'
            ORDER BY r.raceDate DESC, r.raceName
        """;
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<WinningTrainerDTO> list = new ArrayList<>();
            while (rs.next()) {
                LocalDate d = rs.getDate("raceDate").toLocalDate();
                list.add(new WinningTrainerDTO(
                        rs.getString("trainerName"),
                        rs.getString("horseName"),
                        rs.getString("raceName"),
                        rs.getString("trackName"),
                        d));
            }
            return list;
        }
    }

    public List<TrainerWinningsDTO> listTrainerWinnings() throws SQLException {
        String sql = """
            SELECT COALESCE(CONCAT(tr.fname, ' ', tr.lname), '') AS trainerName,
                   COALESCE(SUM(rr.prize), 0) AS totalPrize
            FROM Trainer tr
            LEFT JOIN Horse h ON h.stableId = tr.stableId
            LEFT JOIN RaceResults rr ON rr.horseId = h.horseId
            GROUP BY tr.trainerId
            ORDER BY totalPrize DESC, trainerName
        """;
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<TrainerWinningsDTO> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new TrainerWinningsDTO(
                        rs.getString("trainerName"),
                        rs.getBigDecimal("totalPrize") == null ? BigDecimal.ZERO : rs.getBigDecimal("totalPrize")));
            }
            return list;
        }
    }

    public List<TrackStatsDTO> listTrackStats() throws SQLException {
        String sql = """
            SELECT t.trackName,
                   COUNT(DISTINCT r.raceId) AS raceCount,
                   COUNT(DISTINCT rr.horseId) AS numHorses
            FROM Track t
            LEFT JOIN Race r ON r.trackName = t.trackName
            LEFT JOIN RaceResults rr ON rr.raceId = r.raceId
            GROUP BY t.trackName
            ORDER BY t.trackName
        """;
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<TrackStatsDTO> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new TrackStatsDTO(
                        rs.getString("trackName"),
                        rs.getInt("raceCount"),
                        rs.getInt("numHorses")));
            }
            return list;
        }
    }
}


