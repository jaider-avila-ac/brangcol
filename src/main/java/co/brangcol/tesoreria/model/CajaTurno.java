package co.brangcol.tesoreria.model;

import java.time.OffsetDateTime;

// Caja de punto de venta con su turno abierto (si lo hay) para la pantalla del cajero
public record CajaTurno(String caja, String nombre, String turno, String cajero, OffsetDateTime abiertoEn, boolean esMio) {
}
