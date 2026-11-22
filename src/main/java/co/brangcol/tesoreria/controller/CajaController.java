package co.brangcol.tesoreria.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.tesoreria.dto.CajaRequest;
import co.brangcol.tesoreria.dto.CajaResponse;
import co.brangcol.tesoreria.mapper.CajaMapper;
import co.brangcol.tesoreria.service.CajaService;

@RestController
@RequestMapping("/api/v1/tesoreria/cajas")
public class CajaController {

	private final CajaService cajaService;

	private final CajaMapper cajaMapper;

	public CajaController(CajaService cajaService, CajaMapper cajaMapper) {
		this.cajaService = cajaService;
		this.cajaMapper = cajaMapper;
	}

	@GetMapping
	public List<CajaResponse> listar() {
		return cajaMapper.aRespuestas(cajaService.listar());
	}

	@PostMapping
	public List<CajaResponse> crear(@RequestBody CajaRequest request) {
		return cajaMapper.aRespuestas(cajaService.crear(cajaMapper.aDatos(request)));
	}

	@PutMapping("/{codigo}")
	public List<CajaResponse> actualizar(@PathVariable String codigo, @RequestBody CajaRequest request) {
		return cajaMapper.aRespuestas(cajaService.actualizar(codigo, cajaMapper.aDatos(request)));
	}

}
