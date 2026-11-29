package co.brangcol.compras.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.compras.dto.SugerenciaReposicionResponse;
import co.brangcol.compras.model.SugerenciaReposicion;
import co.brangcol.compras.service.ReposicionService;

@RestController
public class ReposicionController {

	private final ReposicionService reposicionService;

	public ReposicionController(ReposicionService reposicionService) {
		this.reposicionService = reposicionService;
	}

	@GetMapping("/api/v1/compras/reposicion")
	public List<SugerenciaReposicionResponse> sugerencias() {
		return reposicionService.sugerencias().stream().map(ReposicionController::respuesta).toList();
	}

	private static SugerenciaReposicionResponse respuesta(SugerenciaReposicion s) {
		return new SugerenciaReposicionResponse(s.item(), s.nombre(), s.unidad(), s.existencia(), s.minimo(), s.maximo(),
				s.sugerido(), s.ultimoCosto(), s.proveedor(), s.proveedorNombre());
	}

}
