package co.brangcol.empresa.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import co.brangcol.empresa.dto.DocumentosRequest;
import co.brangcol.empresa.dto.PlantillaDocumentosResponse;
import co.brangcol.empresa.mapper.DocumentosMapper;
import co.brangcol.empresa.service.DocumentosService;
import co.brangcol.empresa.service.MembreteService;

@RestController
@RequestMapping("/api/v1/empresa/documentos")
public class DocumentosController {

	private final DocumentosService documentosService;

	private final MembreteService membreteService;

	private final DocumentosMapper documentosMapper;

	public DocumentosController(DocumentosService documentosService, MembreteService membreteService,
			DocumentosMapper documentosMapper) {
		this.documentosService = documentosService;
		this.membreteService = membreteService;
		this.documentosMapper = documentosMapper;
	}

	@GetMapping
	public PlantillaDocumentosResponse plantilla() {
		return documentosMapper.aRespuesta(documentosService.plantilla());
	}

	@PutMapping
	public PlantillaDocumentosResponse actualizar(@RequestBody DocumentosRequest request) {
		return documentosMapper.aRespuesta(documentosService.actualizar(documentosMapper.aConfiguracion(request)));
	}

	@PostMapping("/membrete/{parte}")
	public PlantillaDocumentosResponse subirMembrete(@PathVariable String parte,
			@RequestParam("imagen") MultipartFile imagen) {
		membreteService.subir(parte, imagen);
		return documentosMapper.aRespuesta(documentosService.plantilla());
	}

	@DeleteMapping("/membrete/{parte}")
	public PlantillaDocumentosResponse quitarMembrete(@PathVariable String parte) {
		membreteService.quitar(parte);
		return documentosMapper.aRespuesta(documentosService.plantilla());
	}

}
