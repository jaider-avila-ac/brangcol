package co.brangcol.compras.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.compras.model.CuentaProveedor;
import co.brangcol.compras.model.DeudaProveedor;
import co.brangcol.compras.repository.CuentaPorPagarRepository;
import co.brangcol.compras.service.CuentaPorPagarService;
import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.permiso.VerificadorPermisos;

@Service
public class CuentaPorPagarServiceImpl implements CuentaPorPagarService {

	private final CuentaPorPagarRepository cuentaRepository;

	private final VerificadorPermisos permisos;

	public CuentaPorPagarServiceImpl(CuentaPorPagarRepository cuentaRepository, VerificadorPermisos permisos) {
		this.cuentaRepository = cuentaRepository;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public List<DeudaProveedor> deudas() {
		permisos.exigir("compras:compra:consultar");
		return cuentaRepository.deudas();
	}

	@Override
	@Transactional(readOnly = true)
	public CuentaProveedor deProveedor(String proveedor) {
		permisos.exigir("compras:compra:consultar");
		String nombre = cuentaRepository.nombre(proveedor);
		if (nombre == null) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Proveedor no encontrado");
		}
		return new CuentaProveedor(proveedor, nombre, cuentaRepository.saldoFavor(proveedor),
				cuentaRepository.pendientes(proveedor));
	}

}
