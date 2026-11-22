package co.brangcol.contabilidad.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.contabilidad.dto.CuentaContableResponse;
import co.brangcol.contabilidad.mapper.CuentaContableMapper;
import co.brangcol.contabilidad.service.CuentaContableService;

@RestController
@RequestMapping("/api/v1/contabilidad/cuentas")
public class CuentaContableController {

	private final CuentaContableService cuentaContableService;

	private final CuentaContableMapper cuentaContableMapper;

	public CuentaContableController(CuentaContableService cuentaContableService,
			CuentaContableMapper cuentaContableMapper) {
		this.cuentaContableService = cuentaContableService;
		this.cuentaContableMapper = cuentaContableMapper;
	}

	@GetMapping
	public List<CuentaContableResponse> buscar(@RequestParam(defaultValue = "") String texto) {
		return cuentaContableMapper.aRespuestas(cuentaContableService.buscar(texto));
	}

}
