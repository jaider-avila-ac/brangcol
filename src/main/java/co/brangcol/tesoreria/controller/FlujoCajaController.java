package co.brangcol.tesoreria.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.tesoreria.dto.FlujoCajaResponse;
import co.brangcol.tesoreria.mapper.MovimientoDineroMapper;
import co.brangcol.tesoreria.service.FlujoCajaService;

@RestController
@RequestMapping("/api/v1/tesoreria/flujo")
public class FlujoCajaController {

	private final FlujoCajaService flujoCajaService;

	private final MovimientoDineroMapper movimientoDineroMapper;

	public FlujoCajaController(FlujoCajaService flujoCajaService, MovimientoDineroMapper movimientoDineroMapper) {
		this.flujoCajaService = flujoCajaService;
		this.movimientoDineroMapper = movimientoDineroMapper;
	}

	@GetMapping
	public FlujoCajaResponse flujo(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
		return movimientoDineroMapper.aFlujo(flujoCajaService.calcular(desde, hasta));
	}

}
