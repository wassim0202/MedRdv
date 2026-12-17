package com.medirvd;

import java.util.List;

public interface RendezVousDao {
    RendezVous getById(int id);
    List<RendezVous> getByPatientId(int patientId);
    RendezVous getNextForPatient(int patientId);
    boolean isSlotAvailable(int patient, int doctor, long start, int editing);
    int insertRendezVous(int patient, int doctor, long start, String reason);
    int updateRendezVous(int id, int patient, int doctor, long start, String reason);
    boolean cancelRendezVous(int id, int patientId);
}
