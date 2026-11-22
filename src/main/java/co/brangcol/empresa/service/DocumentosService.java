package co.brangcol.empresa.service;

import co.brangcol.empresa.model.ConfiguracionDocumentos;
import co.brangcol.empresa.model.PlantillaDocumentos;

public interface DocumentosService {

	PlantillaDocumentos plantilla();

	PlantillaDocumentos actualizar(ConfiguracionDocumentos configuracion);

}
