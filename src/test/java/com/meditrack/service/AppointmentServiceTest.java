package com.meditrack.service;

import com.meditrack.model.Appointment;
import org.junit.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.Assert.assertEquals;

public class AppointmentServiceTest {

    @Test
    public void getValidAppointments_cincoCitas_emiteSoloLasTresValidas() {
        // Arrange
        AppointmentService service = new AppointmentService();

        // Act
        Flux<Appointment> flujo = service.getValidAppointments();

        // Assert
        StepVerifier.create(flujo)
                .expectNextCount(3)
                .verifyComplete();
    }

    @Test
    public void getValidAppointments_todasLasCitasInvalidas_emiteCitaGenerica() {
        // Arrange
        Flux<Appointment> citasInvalidas = Flux.just(
                new Appointment(
                        "I1",
                        "Paciente Uno",
                        "Cardiología",
                        0.0,
                        List.of("paciente@example.com")
                ),
                new Appointment(
                        "I2",
                        "Paciente Dos",
                        "Pediatría",
                        50.0,
                        List.of()
                )
        );

        AppointmentService service = new AppointmentService(citasInvalidas);

        // Act
        Flux<Appointment> flujo = service.getValidAppointments();

        // Assert
        StepVerifier.create(flujo)
                .assertNext(appointment ->
                        assertEquals("DEFAULT", appointment.getId())
                )
                .verifyComplete();
    }

    @Test
    public void findById_idInexistente_terminaConError() {
        // Arrange
        AppointmentService service = new AppointmentService();

        // Act
        Mono<Appointment> flujo = service.findById("NO-EXISTE");

        // Assert
        StepVerifier.create(flujo)
                .expectError(IllegalArgumentException.class)
                .verify();
    }

    @Test
    public void getValidAppointments_citasValidas_transformaEspecialidadesAMayusculas() {
        // Arrange
        AppointmentService service = new AppointmentService();

        // Act
        Flux<String> especialidades = service.getValidAppointments()
                .map(Appointment::getSpecialty);

        // Assert
        StepVerifier.create(especialidades)
                .expectNext(
                        "CARDIOLOGÍA",
                        "PEDIATRÍA",
                        "DERMATOLOGÍA"
                )
                .verifyComplete();
    }
}