package co.brangcol.contabilidad.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.contabilidad.model.CuentaContable;

@Repository
public class CuentaContableRepository {

	private final JdbcTemplate jdbc;

	public CuentaContableRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	// Solo cuentas que aceptan movimiento, por codigo o por nombre
	public List<CuentaContable> buscar(String texto) {
		return jdbc.query("""
				select codigo_cuenta, nombre from contabilidad.cuenta
				where activa and acepta_movimiento
				  and (codigo_cuenta like ? || '%' or unaccent(nombre) ilike '%' || unaccent(?) || '%')
				order by codigo_cuenta
				limit 30
				""", (rs, n) -> new CuentaContable(rs.getString("codigo_cuenta"), rs.getString("nombre")), texto, texto);
	}

}
