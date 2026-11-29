package co.brangcol.ventas.repository;

import java.time.LocalDate;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// Acciones sobre la cuenta abierta: cada una es una funcion pequena de la base
@Repository
public class CuentaAbiertaRepository {

	private final JdbcTemplate jdbc;

	public CuentaAbiertaRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public String abrir(String cliente, String observaciones) {
		return jdbc.queryForObject("select ventas.abrir_cuenta(?, ?)", String.class, cliente, observaciones);
	}

	public void agregarTrabajo(String codigo, String lineasJson) {
		jdbc.queryForObject("select 1 from ventas.agregar_trabajo(?, ?::jsonb)", Integer.class, codigo, lineasJson);
	}

	public void quitarTrabajo(String codigo, int orden) {
		jdbc.queryForObject("select 1 from ventas.quitar_trabajo(?, ?::smallint)", Integer.class, codigo, orden);
	}

	public String abonar(String codigo, String reciboJson) {
		return jdbc.queryForObject("select ventas.abonar_cuenta(?, ?::jsonb)", String.class, codigo, reciboJson);
	}

	public String facturar(String codigo, LocalDate vencimiento) {
		return jdbc.queryForObject("select ventas.facturar_cuenta(?, ?)", String.class, codigo, vencimiento);
	}

	public void anular(String codigo, String motivo) {
		jdbc.queryForObject("select 1 from ventas.anular_cuenta(?, ?)", Integer.class, codigo, motivo);
	}

	public String cliente(String codigo) {
		return jdbc.queryForObject("""
				select t.codigo from ventas.cuenta_abierta c join tercero.tercero t on t.empresa_id = c.empresa_id and t.id = c.tercero_id
				where c.codigo = ?
				""", String.class, codigo);
	}

}
