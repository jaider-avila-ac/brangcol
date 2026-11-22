package co.brangcol.empresa.service.impl;

import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.empresa.model.ConfiguracionDocumentos;
import co.brangcol.empresa.model.PlantillaDocumentos;
import co.brangcol.empresa.repository.DocumentosRepository;
import co.brangcol.empresa.service.DocumentosService;
import co.brangcol.shared.error.NegocioException;

@Service
public class DocumentosServiceImpl implements DocumentosService {

	private static final Set<String> DISENOS = Set.of("CLASICO", "FRANJA", "LINEA");

	private static final Set<String> FORMATOS = Set.of("TIRILLA", "MEDIA_CARTA", "CARTA");

	private static final int MAXIMO_MENSAJE = 500;

	private final DocumentosRepository documentosRepository;

	public DocumentosServiceImpl(DocumentosRepository documentosRepository) {
		this.documentosRepository = documentosRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public PlantillaDocumentos plantilla() {
		return documentosRepository.plantilla();
	}

	@Override
	@Transactional
	public PlantillaDocumentos actualizar(ConfiguracionDocumentos c) {
		if (c.diseno() == null || !DISENOS.contains(c.diseno())) {
			fallar("Elija un diseño de documento");
		}
		if (c.impresionVentaRapida() == null || !FORMATOS.contains(c.impresionVentaRapida())
				|| c.impresionFactura() == null || !FORMATOS.contains(c.impresionFactura())) {
			fallar("Elija el tamaño de impresión");
		}
		String mensaje = c.mensaje() == null || c.mensaje().isBlank() ? null : c.mensaje().trim();
		if (mensaje != null && mensaje.length() > MAXIMO_MENSAJE) {
			fallar("El mensaje admite hasta " + MAXIMO_MENSAJE + " caracteres");
		}
		documentosRepository.actualizar(
				new ConfiguracionDocumentos(c.diseno(), mensaje, c.impresionVentaRapida(), c.impresionFactura()));
		return documentosRepository.plantilla();
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
