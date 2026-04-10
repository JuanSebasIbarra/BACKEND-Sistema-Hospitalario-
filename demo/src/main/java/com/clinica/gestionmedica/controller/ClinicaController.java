package com.clinica.gestionmedica.controller;

import com.clinica.gestionmedica.dto.AppointmentResponse;
import com.clinica.gestionmedica.dto.CreatePatientRequest;
import com.clinica.gestionmedica.dto.CreatePrescriptionRequest;
import com.clinica.gestionmedica.dto.FullMedicalHistoryResponse;
import com.clinica.gestionmedica.dto.LabOrderResponse;
import com.clinica.gestionmedica.dto.LoginRequest;
import com.clinica.gestionmedica.dto.LoginResponse;
import com.clinica.gestionmedica.dto.MedicationInput;
import com.clinica.gestionmedica.dto.RegisterRequest;
import com.clinica.gestionmedica.dto.RegisterResponse;
import com.clinica.gestionmedica.dto.RequestLabExamsRequest;
import com.clinica.gestionmedica.dto.ScheduleAppointmentRequest;
import com.clinica.gestionmedica.facade.ClinicaFacade;
import com.clinica.gestionmedica.model.Doctor;
import com.clinica.gestionmedica.model.MedicationItem;
import com.clinica.gestionmedica.model.Patient;
import com.clinica.gestionmedica.model.Prescription;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/clinica")
public class ClinicaController {

    private final ClinicaFacade clinicaFacade;

    public ClinicaController(ClinicaFacade clinicaFacade) {
        this.clinicaFacade = clinicaFacade;
    }

    @PostMapping("/register")
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        return clinicaFacade.register(
                request.getUsername(),
                request.getEmail(),
                request.getFullName(),
                request.getDocument(),
                request.getAge(),
                request.getPassword(),
                request.getAllergies()
        );
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return clinicaFacade.login(request.getDocument(), request.getPassword());
    }

    @PostMapping("/paciente")
    public Patient registerPatient(@Valid @RequestBody CreatePatientRequest request) {
        return clinicaFacade.registerPatient(
                request.getFullName(),
                request.getDocument(),
                request.getAge(),
                request.getPassword(),
                request.getAllergies()
        );
    }

    @PostMapping("/cita")
    public AppointmentResponse scheduleAppointment(@Valid @RequestBody ScheduleAppointmentRequest request) {
        return clinicaFacade.agendarCita(request.getPatientId(), request.getSpecialty(), request.getDate());
    }

    @GetMapping("/historia/{pacienteId}")
    public FullMedicalHistoryResponse getFullMedicalHistory(@PathVariable Long pacienteId) {
        return clinicaFacade.verHistoriaCompleta(pacienteId);
    }

    @PostMapping("/prescripcion")
    public Prescription createPrescription(@Valid @RequestBody CreatePrescriptionRequest request) {
        List<MedicationItem> medications = request.getMedications().stream()
                .map(this::toMedicationItem)
                .toList();
        return clinicaFacade.generarPrescripcion(request.getPatientId(), medications);
    }

    @PostMapping("/laboratorio")
    public LabOrderResponse requestLaboratory(@Valid @RequestBody RequestLabExamsRequest request) {
        return clinicaFacade.solicitarExamenes(request.getPatientId(), request.getExams());
    }

    @GetMapping("/medicos")
    public List<Doctor> getDoctorsBySpecialty(@RequestParam String especialidad) {
        return clinicaFacade.getDoctorsBySpecialty(especialidad);
    }

    private MedicationItem toMedicationItem(MedicationInput input) {
        return new MedicationItem(input.getName(), input.getDosage(), input.getDurationDays());
    }
}
