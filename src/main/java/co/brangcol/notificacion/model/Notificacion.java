package co.brangcol.notificacion.model;

import java.time.OffsetDateTime;

public record Notificacion(String codigo, String tipo, String titulo, String mensaje, String enlace, boolean leida, OffsetDateTime creadaEn) {
}
