package org.example.horse_race_database_system;

import java.sql.SQLException;
import java.util.List;

public class GuestService {

    private final ReportingDao reportingDao = new ReportingDao();

    public List<HorseWithTrainerDTO> listHorsesByOwner(String ownerLastName) throws SQLException {
        return reportingDao.listHorsesByOwnerLastName(ownerLastName);
    }

    public List<WinningTrainerDTO> listWinningTrainers() throws SQLException {
        return reportingDao.listWinningTrainers();
    }

    public List<TrainerWinningsDTO> listTrainerWinnings() throws SQLException {
        return reportingDao.listTrainerWinnings();
    }

    public List<TrackStatsDTO> listTrackStats() throws SQLException {
        return reportingDao.listTrackStats();
    }
}


