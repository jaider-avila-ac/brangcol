package co.brangcol.ventas.model;

import java.util.List;

public record CuentaAbierta(CuentaEncabezado encabezado, List<TrabajoCuenta> trabajos, List<AbonoCuenta> abonos) {
}
