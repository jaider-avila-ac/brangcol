package co.brangcol.producto.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.producto.dto.AcabadoRequest;
import co.brangcol.producto.dto.AcabadoResponse;
import co.brangcol.producto.mapper.MedidaProductoMapper;
import co.brangcol.producto.model.Acabado;
import co.brangcol.producto.service.AcabadoService;

@RestController
@RequestMapping("/api/v1/productos/acabados")
public class AcabadoController {

	private final AcabadoService acabadoService;

	private final MedidaProductoMapper medidaMapper;

	public AcabadoController(AcabadoService acabadoService, MedidaProductoMapper medidaMapper) {
		this.acabadoService = acabadoService;
		this.medidaMapper = medidaMapper;
	}

	@GetMapping
	public List<AcabadoResponse> listar() {
		return respuesta(acabadoService.listar());
	}

	@PostMapping
	public List<AcabadoResponse> crear(@RequestBody AcabadoRequest request) {
		return respuesta(acabadoService.crear(medidaMapper.aAcabado(request)));
	}

	@PutMapping("/{codigo}")
	public List<AcabadoResponse> actualizar(@PathVariable String codigo, @RequestBody AcabadoRequest request) {
		return respuesta(acabadoService.actualizar(codigo, medidaMapper.aAcabado(request)));
	}

	private List<AcabadoResponse> respuesta(List<Acabado> acabados) {
		return acabados.stream().map(medidaMapper::aRespuesta).toList();
	}

}
