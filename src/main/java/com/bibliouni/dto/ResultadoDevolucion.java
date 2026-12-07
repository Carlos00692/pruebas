package com.bibliouni.dto;

import com.bibliouni.modelo.Prestamo;

/** Respuesta de la devolución: el préstamo cerrado y la multa en COP. */
public record ResultadoDevolucion(Prestamo prestamo, long multa) {
}
