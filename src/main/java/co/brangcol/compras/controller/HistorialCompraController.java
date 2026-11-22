package co.brangcol.compras.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.compras.dto.CompraProductoResponse;
import co.brangcol.compras.mapper.HistorialCompraMapper;
import co.brangcol.compras.service.HistorialCompraService;

@RestController
public class HistorialCompraController {

	private final HistorialCompraService historialService;

	private final HistorialCompraMapper historialMapper;

	public HistorialCompraController(HistorialCompraService historialService, HistorialCompraMapper historialMapper) {
		this.historialService = historialService;
		this.historialMapper = historialMapper;
	}

	@GetMapping("/api/v1/productos/{codigo}/compras")
	public List<CompraProductoResponse> deProducto(@PathVariable String codigo) {
		return historialMapper.aRespuestas(historialService.deProducto(codigo));
	}

}
