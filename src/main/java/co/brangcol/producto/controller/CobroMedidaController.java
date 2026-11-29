package co.brangcol.producto.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.producto.dto.CalculoMedidaRequest;
import co.brangcol.producto.mapper.MedidaProductoMapper;
import co.brangcol.producto.service.CalculadoraMedidaService;
import tools.jackson.databind.JsonNode;

// Calculadora de precios por medida
@RestController
@RequestMapping("/api/v1/productos/medida")
public class CobroMedidaController {

	private final CalculadoraMedidaService calculadoraService;

	private final MedidaProductoMapper medidaMapper;

	public CobroMedidaController(CalculadoraMedidaService calculadoraService, MedidaProductoMapper medidaMapper) {
		this.calculadoraService = calculadoraService;
		this.medidaMapper = medidaMapper;
	}

	@PostMapping("/calcular")
	public JsonNode calcular(@RequestBody CalculoMedidaRequest request) {
		return calculadoraService.calcular(medidaMapper.aCalculo(request));
	}

}
