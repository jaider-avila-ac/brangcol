package co.brangcol.tercero.service.impl;

import org.springframework.stereotype.Component;

import co.brangcol.shared.texto.Correos;
import co.brangcol.shared.texto.Telefonos;
import co.brangcol.shared.texto.Textos;
import co.brangcol.tercero.model.DatosTercero;

// Como se guardan los clientes y proveedores, entren por el formulario o por el Excel:
// nombres, razon social y direccion en MAYUSCULAS, correo en minusculas y telefono solo con digitos
@Component
public class NormalizadorTercero {

	public DatosTercero normalizar(DatosTercero d) {
		return new DatosTercero(d.tipoPersona(), d.tipoDocumento(), Textos.documento(d.numeroDocumento()),
				Textos.mayusculas(d.razonSocial()), Textos.mayusculas(d.nombres()), Textos.mayusculas(d.apellidos()),
				Textos.mayusculas(d.nombreComercial()), d.responsableIva(), Textos.mayusculas(d.direccion()),
				d.municipio(), Correos.normalizar(d.correo()), Telefonos.normalizar(d.telefono()),
				Textos.vacioANulo(d.notas()), d.cliente(), d.proveedor());
	}

}
