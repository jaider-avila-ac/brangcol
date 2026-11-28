package co.brangcol.cartera.model;

import java.util.List;

public record Recibo(ReciboEncabezado encabezado, List<MedioRecibo> medios, List<AplicacionRecibo> facturas) {
}
