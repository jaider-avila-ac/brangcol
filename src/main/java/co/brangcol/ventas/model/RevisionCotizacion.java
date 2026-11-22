package co.brangcol.ventas.model;

import java.time.OffsetDateTime;

public record RevisionCotizacion(int revision, OffsetDateTime creadaEn, String datos) {
}
