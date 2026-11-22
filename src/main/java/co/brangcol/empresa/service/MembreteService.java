package co.brangcol.empresa.service;

import org.springframework.web.multipart.MultipartFile;

public interface MembreteService {

	String subir(String parte, MultipartFile imagen);

	void quitar(String parte);

}
