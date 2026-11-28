package co.brangcol.compras.model;

import java.time.LocalDate;

public record RecepcionCompra(String codigo, String numero, LocalDate fecha, String bodega, String estado, String motivoAnulacion, String recibidoPor, String detalle) {
}
