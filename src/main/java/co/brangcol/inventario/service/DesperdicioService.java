package co.brangcol.inventario.service;

import java.time.LocalDate;
import java.util.List;

import co.brangcol.inventario.model.Desperdicio;
import co.brangcol.inventario.model.NuevoDesperdicio;

public interface DesperdicioService {

	List<Desperdicio> listar(LocalDate desde, LocalDate hasta, String venta);

	Desperdicio registrar(NuevoDesperdicio nuevo);

	Desperdicio anular(String codigo, String motivo);

}
