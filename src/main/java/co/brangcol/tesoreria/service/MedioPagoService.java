package co.brangcol.tesoreria.service;

import java.util.List;

import co.brangcol.tesoreria.model.DatosMedioPago;
import co.brangcol.tesoreria.model.MedioPago;

public interface MedioPagoService {

	List<MedioPago> listar();

	List<MedioPago> crear(DatosMedioPago datos);

	List<MedioPago> actualizar(String codigo, DatosMedioPago datos);

}
