package co.brangcol.ventas.model;

import java.util.List;

public record NuevaCotizacion(String cliente, String vendedor, Integer vigencia, Boolean mostrarTotal, String condiciones, String observaciones, List<NuevaLinea> lineas, String autorizacion) {
}
