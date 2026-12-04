package co.brangcol.ventas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.ventas.dto.MaterialPendienteResponse;
import co.brangcol.ventas.dto.MaterialVentaResponse;
import co.brangcol.ventas.dto.SinMaterialRequest;
import co.brangcol.ventas.mapper.MaterialVentaMapper;
import co.brangcol.ventas.service.MaterialVentaService;

// Si el material de cada linea de venta ya se desconto, lo que falta anotar y las lineas que no usaron material
@RestController
public class MaterialVentaController {

	private final MaterialVentaService service;

	private final MaterialVentaMapper mapper;

	public MaterialVentaController(MaterialVentaService service, MaterialVentaMapper mapper) {
		this.service = service;
		this.mapper = mapper;
	}

	@GetMapping("/api/v1/ventas/{codigo}/material")
	public List<MaterialVentaResponse> deVenta(@PathVariable String codigo) {
		return service.deVenta(codigo).stream().map(mapper::aRespuesta).toList();
	}

	@GetMapping("/api/v1/ventas/material-pendiente")
	public List<MaterialPendienteResponse> pendientes() {
		return service.pendientes().stream().map(mapper::aRespuesta).toList();
	}

	@PostMapping("/api/v1/ventas/{codigo}/lineas/{orden}/sin-material")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void sinMaterial(@PathVariable String codigo, @PathVariable int orden, @RequestBody SinMaterialRequest request) {
		service.marcarSinMaterial(codigo, orden, request.siempre());
	}

}
