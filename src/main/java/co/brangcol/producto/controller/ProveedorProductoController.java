package co.brangcol.producto.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.producto.dto.ProveedorProductoRequest;
import co.brangcol.producto.dto.ProveedorProductoResponse;
import co.brangcol.producto.mapper.ProveedorProductoMapper;
import co.brangcol.producto.service.ProveedorProductoService;

@RestController
@RequestMapping("/api/v1/productos/{codigo}/proveedores")
public class ProveedorProductoController {

	private final ProveedorProductoService proveedorProductoService;

	private final ProveedorProductoMapper proveedorProductoMapper;

	public ProveedorProductoController(ProveedorProductoService proveedorProductoService,
			ProveedorProductoMapper proveedorProductoMapper) {
		this.proveedorProductoService = proveedorProductoService;
		this.proveedorProductoMapper = proveedorProductoMapper;
	}

	@GetMapping
	public List<ProveedorProductoResponse> listar(@PathVariable String codigo) {
		return proveedorProductoMapper.aRespuestas(proveedorProductoService.listar(codigo));
	}

	@PutMapping("/{tercero}")
	public List<ProveedorProductoResponse> guardar(@PathVariable String codigo, @PathVariable String tercero,
			@RequestBody(required = false) ProveedorProductoRequest request) {
		return proveedorProductoMapper
			.aRespuestas(proveedorProductoService.guardar(codigo, tercero, proveedorProductoMapper.aDatos(request)));
	}

	@DeleteMapping("/{tercero}")
	public List<ProveedorProductoResponse> quitar(@PathVariable String codigo, @PathVariable String tercero) {
		return proveedorProductoMapper.aRespuestas(proveedorProductoService.quitar(codigo, tercero));
	}

}
