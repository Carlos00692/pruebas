package com.bibliouni.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** Cuerpo de POST /api/prestamos. Si no se envía la fecha, se usa la de hoy. */
public record SolicitudPrestamo(
        @NotNull(message = "usuarioId es obligatorio") Long usuarioId,
        @NotNull(message = "materialId es obligatorio") Long materialId,
        LocalDate fechaPrestamo) {
}
