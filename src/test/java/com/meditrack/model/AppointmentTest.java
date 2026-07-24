package com.meditrack.model;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertThrows;

public class AppointmentTest {

    @Test
    public void getters_datosDelConstructor_devuelvenLosMismosValores() {
        // Arrange
        List<String> emails = List.of("ana@example.com");

        Appointment appointment = new Appointment(
                "A1",
                "Ana Torres",
                "Cardiología",
                80.0,
                emails
        );

        // Act
        String id = appointment.getId();
        String patientName = appointment.getPatientName();
        String specialty = appointment.getSpecialty();
        Double costUsd = appointment.getCostUsd();
        List<String> notifyEmails = appointment.getNotifyEmails();

        // Assert
        assertEquals("A1", id);
        assertEquals("Ana Torres", patientName);
        assertEquals("Cardiología", specialty);
        assertEquals(Double.valueOf(80.0), costUsd);
        assertEquals(emails, notifyEmails);
    }

    @Test
    public void constructor_listaOriginalModificada_mantieneLaCopiaInterna() {
        // Arrange
        List<String> originalEmails = new ArrayList<>();
        originalEmails.add("ana@example.com");

        Appointment appointment = new Appointment(
                "A1",
                "Ana Torres",
                "Cardiología",
                80.0,
                originalEmails
        );

        // Act
        originalEmails.add("otro@example.com");
        List<String> firstResult = appointment.getNotifyEmails();
        List<String> secondResult = appointment.getNotifyEmails();

        // Assert
        assertEquals(1, firstResult.size());
        assertNotSame(originalEmails, firstResult);
        assertNotSame(firstResult, secondResult);
    }

    @Test
    public void getNotifyEmails_intentoDeModificarLista_lanzaExcepcion() {
        // Arrange
        Appointment appointment = new Appointment(
                "A1",
                "Ana Torres",
                "Cardiología",
                80.0,
                List.of("ana@example.com")
        );

        // Act
        List<String> notifyEmails = appointment.getNotifyEmails();

        // Assert
        assertThrows(
                UnsupportedOperationException.class,
                () -> notifyEmails.add("otro@example.com")
        );
    }
}