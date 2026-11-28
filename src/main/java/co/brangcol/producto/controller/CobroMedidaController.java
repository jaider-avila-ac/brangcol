package co.brangcol.producto.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.producto.dto.CalculoMedidaRequest;
import co.brangcol.producto.dto.MultiplicadoresDto;
import co.brangcol.producto.mapper.MedidaProductoMapper;
import co.brangcol.producto.service.CalculadoraMedidaService;
import co.brangcol.producto.service.MedidaProductoService;
import tools.jackson.databind.JsonNode;

// Calculadora de precios por medida y multiplicadores de la empresa
@RestController
@RequestMapping("/api/v1/productos/medida")
public class CobroMedidaController {

	private final CalculadoraMedidaService calculadoraService;

	private final MedidaProductoService medidaService;

	private final MedidaProductoMapper medidaMapper;

	public CobroMedidaController(CalculadoraMedidaService calculadoraService, MedidaProductoService medidaService,
			MedidaProductoMapper medidaMapper) {
		this.calculadoraService = calculadoraService;
		this.medidaService = medidaService;
		this.medidaMapper = medidaMapper;
	}

	@PostMapping("/calcular")
	public JsonNode calcular(@RequestBody CalculoMedidaRequest request) {
		return calculadoraService.calcular(medidaMapper.aCalculo(request));
	}

	@GetMapping("/multiplicadores")
	public MultiplicadoresDto multiplicadores() {
		return new MultiplicadoresDto(medidaService.multiplicadores());
	}

	@PutMapping("/multiplicadores")
	public MultiplicadoresDto guardarMultiplicadores(@RequestBody MultiplicadoresDto request) {
		return new MultiplicadoresDto(medidaService.guardarMultiplicadores(request.multiplicadores()));
	}

}
