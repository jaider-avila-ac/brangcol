package co.brangcol.contabilidad.service;

import java.util.List;

import co.brangcol.contabilidad.model.CuentaContable;

public interface CuentaContableService {

	List<CuentaContable> buscar(String texto);

}
