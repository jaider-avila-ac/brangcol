package co.brangcol.reporte.service;

import java.time.LocalDate;
import java.util.List;

import co.brangcol.reporte.model.DefinicionReporte;
import co.brangcol.reporte.model.Tabla;

public interface ReporteService {

	List<DefinicionReporte> disponibles();

	Tabla generar(String nombre, LocalDate desde, LocalDate hasta);

	byte[] excel(String nombre, LocalDate desde, LocalDate hasta);

}
