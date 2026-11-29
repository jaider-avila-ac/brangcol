package co.brangcol.ventas.service.impl;

import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.shared.error.NegocioException;
import co.brangcol.ventas.model.Autorizacion;
import co.brangcol.ventas.repository.AutorizacionRepository;
import co.brangcol.ventas.service.AutorizacionService;

@Service
public class AutorizacionServiceImpl implements AutorizacionService {

	private static final Pattern CODIGO = Pattern.compile("^[A-Za-z0-9]{12,16}$");

	private final AutorizacionRepository autorizacionRepository;

	public AutorizacionServiceImpl(AutorizacionRepository autorizacionRepository) {
		this.autorizacionRepository = autorizacionRepository;
	}

	@Override
	@Transactional
	public Autorizacion autorizar(String correo, String contrasena, String ip) {
		if (correo == null || correo.isBlank() || contrasena == null || contrasena.isEmpty()) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Escriba el correo y la clave de quien autoriza");
		}
		if (correo.length() > 254 || contrasena.length() > 200) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Correo o clave incorrectos");
		}
		return autorizacionRepository.autorizar(correo.trim(), contrasena, ip);
	}

	@Override
	@Transactional(propagation = Propagation.MANDATORY)
	public void usar(String codigo) {
		if (codigo == null || codigo.isBlank()) {
			return;
		}
		if (!CODIGO.matcher(codigo).matches()) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "La autorización no es válida");
		}
		autorizacionRepository.usar(codigo);
	}

}
