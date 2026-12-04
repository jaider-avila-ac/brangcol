package co.brangcol.ventas.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.permiso.VerificadorPermisos;
import co.brangcol.ventas.model.MaterialPendiente;
import co.brangcol.ventas.model.MaterialVenta;
import co.brangcol.ventas.repository.MaterialVentaRepository;
import co.brangcol.ventas.service.MaterialVentaService;

@Service
public class MaterialVentaServiceImpl implements MaterialVentaService {

	private static final int DIAS_PENDIENTES = 60;

	private final MaterialVentaRepository repository;

	private final VerificadorPermisos permisos;

	public MaterialVentaServiceImpl(MaterialVentaRepository repository, VerificadorPermisos permisos) {
		this.repository = repository;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public List<MaterialVenta> deVenta(String codigo) {
		if (!permisos.tiene("ventas:factura:consultar") && !permisos.tiene("ventas:pos:vender")) {
			throw new NegocioException(HttpStatus.FORBIDDEN, "No tiene permiso para ver ventas");
		}
		return repository.deVenta(codigo);
	}

	@Override
	@Transactional(readOnly = true)
	public List<MaterialPendiente> pendientes() {
		permisos.exigir("inventario:existencia:consultar");
		LocalDate hoy = LocalDate.now();
		return repository.pendientes(hoy.minusDays(DIAS_PENDIENTES), hoy);
	}

	@Override
	@Transactional
	public void marcarSinMaterial(String venta, int orden, boolean siempre) {
		repository.marcarSinMaterial(venta, orden, siempre);
	}

}
