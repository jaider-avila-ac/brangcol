package co.brangcol.ventas.service;

import java.time.LocalDate;
import java.util.List;

import co.brangcol.cartera.model.NuevoMedio;
import co.brangcol.ventas.model.CuentaAbierta;
import co.brangcol.ventas.model.CuentaResumen;
import co.brangcol.ventas.model.NuevaLinea;

public interface CuentaAbiertaService {

	List<CuentaResumen> listar(String estado, String texto);

	CuentaAbierta obtener(String codigo);

	CuentaAbierta abrir(String cliente, String observaciones);

	CuentaAbierta agregarTrabajos(String codigo, List<NuevaLinea> lineas, String autorizacion);

	CuentaAbierta quitarTrabajo(String codigo, int orden);

	CuentaAbierta abonar(String codigo, LocalDate fecha, String observacion, List<NuevoMedio> medios);

	CuentaAbierta facturar(String codigo, LocalDate vencimiento);

	CuentaAbierta anular(String codigo, String motivo);

}
