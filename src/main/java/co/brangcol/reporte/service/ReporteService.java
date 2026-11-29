package co.brangcol.reporte.service;

import java.time.LocalDate;
import java.util.List;

import co.brangcol.reporte.model.DefinicionReporte;
import co.brangcol.reporte.model.Tabla;

public interface ReporteService {

	List<DefinicionReporte> disponibles();

	// pagina null: todas las filas (impresion y Excel)
	Tabla generar(String nombre, LocalDate desde, LocalDate hasta, Integer pagina);

	byte[] excel(String nombre, LocalDate desde, LocalDate hasta);

}
