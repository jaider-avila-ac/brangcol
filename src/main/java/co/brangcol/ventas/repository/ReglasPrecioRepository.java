package co.brangcol.ventas.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.ventas.model.ReglasPrecio;

@Repository
public class ReglasPrecioRepository {

	private final JdbcTemplate jdbc;

	public ReglasPrecioRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public ReglasPrecio obtener() {
		return jdbc.queryForObject("""
				select rebaja_maxima, plataforma.tiene_permiso('ventas:costo:ver') as ve_costo,
				       plataforma.tiene_permiso('ventas:precio:autorizar') as autoriza
				from plataforma.empresa_configuracion
				""", (rs, n) -> new ReglasPrecio(rs.getBigDecimal("rebaja_maxima"), rs.getBoolean("ve_costo"),
				rs.getBoolean("autoriza")));
	}

}
