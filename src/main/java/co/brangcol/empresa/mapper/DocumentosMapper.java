package co.brangcol.empresa.mapper;

import org.springframework.stereotype.Component;

import co.brangcol.empresa.dto.DocumentosRequest;
import co.brangcol.empresa.dto.PlantillaDocumentosResponse;
import co.brangcol.empresa.model.ConfiguracionDocumentos;
import co.brangcol.empresa.model.PlantillaDocumentos;

@Component
public class DocumentosMapper {

	public ConfiguracionDocumentos aConfiguracion(DocumentosRequest r) {
		return new ConfiguracionDocumentos(r.diseno(), r.mensaje(), r.impresionVentaRapida(), r.impresionFactura());
	}

	public PlantillaDocumentosResponse aRespuesta(PlantillaDocumentos p) {
		ConfiguracionDocumentos c = p.configuracion();
		return new PlantillaDocumentosResponse(p.razonSocial(), p.nombreComercial(), p.documento(), p.direccion(),
				p.municipio(), p.telefono(), p.correo(), p.logo(), p.membreteEncabezado(), p.membretePie(), c.diseno(),
				c.mensaje(), c.impresionVentaRapida(), c.impresionFactura());
	}

}
