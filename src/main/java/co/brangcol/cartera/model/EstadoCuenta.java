package co.brangcol.cartera.model;

import java.util.List;

public record EstadoCuenta(ClienteCartera cliente, ResumenCartera resumen, List<FacturaCartera> facturas, List<ReciboResumen> recibos) {
}
