package co.brangcol.ventas.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// Escrituras de cotizaciones: todo pasa por las funciones de la base
@Repository
public class CotizacionRepository {

	private final JdbcTemplate jdbc;

	public CotizacionRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public String registrar(String cotizacionJson) {
		return jdbc.queryForObject("select ventas.registrar_cotizacion(?::jsonb)", String.class, cotizacionJson);
	}

	public void corregir(String codigo, String cotizacionJson) {
		jdbc.queryForObject("select 1 from ventas.corregir_cotizacion(?, ?::jsonb)", Integer.class, codigo,
				cotizacionJson);
	}

	public void anular(String codigo, String motivo) {
		jdbc.queryForObject("select 1 from ventas.anular_cotizacion(?, ?)", Integer.class, codigo, motivo);
	}

}
