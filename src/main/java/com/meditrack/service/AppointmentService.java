package com.meditrack.service;

import com.meditrack.model.Appointment;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Locale;

@Service
public class AppointmentService {

    private static final Appointment DEFAULT_APPOINTMENT = new Appointment(
            "DEFAULT",
            "SIN CITAS VALIDAS",
            "GENERAL",
            1.0,
            List.of("sistema@meditrack.com")
    );

    private final Flux<Appointment> appointmentsSource;

    public AppointmentService() {
        this(Flux.just(
                // Tres citas válidas
                new Appointment(
                        "A1",
                        "Ana Torres",
                        "Cardiología",
                        80.0,
                        List.of("ana@example.com")
                ),
                new Appointment(
                        "A2",
                        "Luis Pérez",
                        "Pediatría",
                        65.0,
                        List.of("luis@example.com")
                ),
                new Appointment(
                        "A3",
                        "María López",
                        "Dermatología",
                        50.0,
                        List.of("maria@example.com", "familia@example.com")
                ),

                // Inválida porque su costo es igual a cero
                new Appointment(
                        "A4",
                        "Carlos Ruiz",
                        "Medicina General",
                        0.0,
                        List.of("carlos@example.com")
                ),

                // Inválida porque no tiene correos para notificar
                new Appointment(
                        "A5",
                        "Sofía Castro",
                        "Neurología",
                        90.0,
                        List.of()
                )
        ));
    }

    /*
     * Este constructor permite proporcionar otro flujo desde las pruebas,
     * por ejemplo un flujo que contenga únicamente citas inválidas
     */
    AppointmentService(Flux<Appointment> appointmentsSource) {
        this.appointmentsSource = appointmentsSource;
    }

    public Flux<Appointment> getValidAppointments() {
        return appointmentsSource
                // filter descarta las citas que incumplen la regla de negocio
                .filter(appointment ->
                        appointment.getCostUsd() > 0
                                && !appointment.getNotifyEmails().isEmpty()
                )

                // map transforma cada cita válida sin modificar el objeto inmutable
                .map(appointment -> new Appointment(
                        appointment.getId(),
                        appointment.getPatientName(),
                        appointment.getSpecialty().toUpperCase(Locale.ROOT),
                        appointment.getCostUsd(),
                        appointment.getNotifyEmails()
                ))

                // defaultIfEmpty emite una cita genérica si ninguna cita supera el filtro
                .defaultIfEmpty(DEFAULT_APPOINTMENT);
    }

    public Mono<Appointment> findById(String id) {
        return getValidAppointments()
                // filter conserva únicamente la cita cuyo identificador coincide
                .filter(appointment -> appointment.getId().equals(id))

                // next obtiene la primera coincidencia como Mono sin bloquear el flujo
                .next()

                // switchIfEmpty convierte la ausencia de la cita en una señal de error
                .switchIfEmpty(Mono.error(
                        new IllegalArgumentException(
                                "No se encontró la cita con id: " + id
                        )
                ));
    }
}