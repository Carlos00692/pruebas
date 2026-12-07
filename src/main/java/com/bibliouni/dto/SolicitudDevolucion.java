package com.bibliouni.dto;

import java.time.LocalDate;

/** Cuerpo opcional de PUT /api/prestamos/{id}/devolucion. Sin fecha se usa la de hoy. */
public record SolicitudDevolucion(LocalDate fechaDevolucion) {
}
