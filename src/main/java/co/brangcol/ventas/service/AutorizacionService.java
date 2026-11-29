package co.brangcol.ventas.service;

import co.brangcol.ventas.model.Autorizacion;

public interface AutorizacionService {

	Autorizacion autorizar(String correo, String contrasena, String ip);

	// Usa la autorizacion dentro de la transaccion del documento que se guarda (nada si no viene)
	void usar(String codigo);

}
