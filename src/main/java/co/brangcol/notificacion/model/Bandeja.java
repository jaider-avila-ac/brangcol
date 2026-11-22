package co.brangcol.notificacion.model;

import java.util.List;

public record Bandeja(long noLeidas, List<Notificacion> notificaciones) {
}
