package co.brangcol.producto.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.producto.dto.MedidaProductoRequest;
import co.brangcol.producto.dto.MedidaProductoResponse;
import co.brangcol.producto.mapper.MedidaProductoMapper;
import co.brangcol.producto.service.MedidaProductoService;

@RestController
@RequestMapping("/api/v1/productos/{codigo}/medida")
public class MedidaProductoController {

	private final MedidaProductoService medidaService;

	private final MedidaProductoMapper medidaMapper;

	public MedidaProductoController(MedidaProductoService medidaService, MedidaProductoMapper medidaMapper) {
		this.medidaService = medidaService;
		this.medidaMapper = medidaMapper;
	}

	@GetMapping
	public MedidaProductoResponse obtener(@PathVariable String codigo) {
		return medidaMapper.aRespuesta(medidaService.obtener(codigo));
	}

	@PutMapping
	public MedidaProductoResponse guardar(@PathVariable String codigo, @RequestBody MedidaProductoRequest request) {
		return medidaMapper.aRespuesta(medidaService.guardar(codigo, medidaMapper.aMedida(request)));
	}

}
