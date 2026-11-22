package co.brangcol.ventas.repository;

// Quien no ve las ventas de todos solo ve los documentos donde es el vendedor
final class Visibilidad {

	static final String SOLO_PERMITIDAS = " and ((select ventas.ve_todas()) or %s.vendedor_id = (select plataforma.mi_membresia()))";

	private Visibilidad() {
	}

	static String de(String alias) {
		return String.format(SOLO_PERMITIDAS, alias);
	}

}
