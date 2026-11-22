package co.brangcol.compras.service;

import java.util.List;

import co.brangcol.compras.model.CuentaProveedor;
import co.brangcol.compras.model.DeudaProveedor;

public interface CuentaPorPagarService {

	List<DeudaProveedor> deudas();

	CuentaProveedor deProveedor(String proveedor);

}
