package co.brangcol.compras.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.compras.dto.CuentaProveedorResponse;
import co.brangcol.compras.dto.DeudaProveedorResponse;
import co.brangcol.compras.mapper.CuentaPorPagarMapper;
import co.brangcol.compras.service.CuentaPorPagarService;

@RestController
@RequestMapping("/api/v1/compras/cuentas-por-pagar")
public class CuentaPorPagarController {

	private final CuentaPorPagarService cuentaService;

	private final CuentaPorPagarMapper cuentaMapper;

	public CuentaPorPagarController(CuentaPorPagarService cuentaService, CuentaPorPagarMapper cuentaMapper) {
		this.cuentaService = cuentaService;
		this.cuentaMapper = cuentaMapper;
	}

	@GetMapping
	public List<DeudaProveedorResponse> deudas() {
		return cuentaMapper.aDeudas(cuentaService.deudas());
	}

	@GetMapping("/{proveedor}")
	public CuentaProveedorResponse deProveedor(@PathVariable String proveedor) {
		return cuentaMapper.aCuenta(cuentaService.deProveedor(proveedor));
	}

}
