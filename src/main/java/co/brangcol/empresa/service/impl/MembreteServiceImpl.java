package co.brangcol.empresa.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import co.brangcol.archivo.model.ImagenGuardada;
import co.brangcol.archivo.service.ImagenService;
import co.brangcol.empresa.repository.MembreteRepository;
import co.brangcol.empresa.service.MembreteService;
import co.brangcol.shared.error.NegocioException;

@Service
public class MembreteServiceImpl implements MembreteService {

	private final ImagenService imagenService;

	private final MembreteRepository membreteRepository;

	public MembreteServiceImpl(ImagenService imagenService, MembreteRepository membreteRepository) {
		this.imagenService = imagenService;
		this.membreteRepository = membreteRepository;
	}

	@Override
	@Transactional
	public String subir(String parte, MultipartFile archivo) {
		String clave = parte(parte);
		ImagenGuardada imagen = imagenService.guardar(archivo);
		try {
			return membreteRepository.registrar(clave, imagen);
		}
		catch (RuntimeException ex) {
			imagenService.descartar(imagen);
			throw ex;
		}
	}

	@Override
	@Transactional
	public void quitar(String parte) {
		membreteRepository.quitar(parte(parte));
	}

	private String parte(String parte) {
		if ("encabezado".equals(parte)) {
			return "ENCABEZADO";
		}
		if ("pie".equals(parte)) {
			return "PIE";
		}
		throw new NegocioException(HttpStatus.NOT_FOUND, "El membrete tiene encabezado y pie");
	}

}
