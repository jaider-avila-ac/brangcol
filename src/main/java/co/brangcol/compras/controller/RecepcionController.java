package co.brangcol.compras.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.compras.dto.AnularCompraRequest;
import co.brangcol.compras.dto.CompraResponse;
import co.brangcol.compras.dto.RecepcionRequest;
import co.brangcol.compras.mapper.CompraMapper;
import co.brangcol.compras.mapper.OrdenCompraMapper;
import co.brangcol.compras.service.RecepcionService;

// La mercancia de una compra entra a la bodega cuando llega
@RestController
@RequestMapping("/api/v1/compras")
public class RecepcionController {

	private final RecepcionService recepcionService;

	private final OrdenCompraMapper ordenMapper;

	private final CompraMapper compraMapper;

	public RecepcionController(RecepcionService recepcionService, OrdenCompraMapper ordenMapper, CompraMapper compraMapper) {
		this.recepcionService = recepcionService;
		this.ordenMapper = ordenMapper;
		this.compraMapper = compraMapper;
	}

	@PostMapping("/{codigo}/recepciones")
	public CompraResponse recibir(@PathVariable String codigo, @RequestBody RecepcionRequest request) {
		return compraMapper.aRespuesta(recepcionService.recibir(codigo, ordenMapper.aRecepcion(request)));
	}

	@PostMapping("/recepciones/{codigo}/anular")
	public CompraResponse anular(@PathVariable String codigo, @RequestBody AnularCompraRequest request) {
		return compraMapper.aRespuesta(recepcionService.anular(codigo, request.motivo()));
	}

}
