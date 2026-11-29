package co.brangcol.empresa.mapper;

import org.springframework.stereotype.Component;

import co.brangcol.empresa.dto.EmpresaRequest;
import co.brangcol.empresa.dto.EmpresaResponse;
import co.brangcol.empresa.model.DatosEmpresa;
import co.brangcol.empresa.model.Empresa;
import co.brangcol.shared.texto.Textos;
import co.brangcol.shared.texto.Correos;
import co.brangcol.shared.texto.Telefonos;

@Component
public class EmpresaMapper {

	public EmpresaResponse aRespuesta(Empresa empresa) {
		return new EmpresaResponse(empresa.codigo(), empresa.tipoPersona(), empresa.razonSocial(),
				empresa.nombreComercial(), empresa.tipoDocumento(), empresa.numeroDocumento(), empresa.dv(),
				empresa.responsableIva(), empresa.direccion(),
				new EmpresaResponse.Municipio(empresa.municipioCodigo(), empresa.municipio(), empresa.departamento()),
				empresa.telefono(), empresa.correo(), empresa.estado());
	}

	public DatosEmpresa aDatos(EmpresaRequest request) {
		return new DatosEmpresa(Textos.mayusculas(request.razonSocial()), Textos.espacios(request.nombreComercial()),
				request.responsableIva(), Textos.mayusculas(request.direccion()), request.municipio(),
				Telefonos.validarOpcional(Telefonos.normalizar(request.telefono())),
				Correos.validar(Correos.normalizar(request.correo())));
	}

}
