package co.brangcol.tesoreria.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.tesoreria.model.Caja;
import co.brangcol.tesoreria.model.DatosCaja;

@Repository
public class CajaRepository {

	private final JdbcTemplate jdbc;

	public CajaRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<Caja> listar() {
		return jdbc.query("""
				select d.codigo, d.tipo, d.nombre, d.activa, tesoreria.saldo(d.id) as saldo, b.nombre as banco,
				       cb.numero_cuenta, cb.tipo_cuenta, f.monto_fondo,
				       (select t.codigo from tesoreria.turno_caja t
				        where t.empresa_id = d.empresa_id and t.cuenta_dinero_id = d.id and t.estado = 'ABIERTO') as turno
				from tesoreria.cuenta_dinero d
				left join tesoreria.cuenta_bancaria cb on cb.empresa_id = d.empresa_id and cb.cuenta_dinero_id = d.id
				left join parametro.banco b on b.id = cb.banco_id
				left join tesoreria.fondo_caja_menor f on f.empresa_id = d.empresa_id and f.cuenta_dinero_id = d.id
				order by d.activa desc, case d.tipo when 'CAJA_POS' then 1 when 'CAJA_GENERAL' then 2 when 'CAJA_MENOR' then 3 else 4 end,
				         d.nombre
				""", (rs, n) -> new Caja(rs.getString("codigo"), rs.getString("tipo"), rs.getString("nombre"),
				rs.getBoolean("activa"), rs.getBigDecimal("saldo"), rs.getString("banco"), rs.getString("numero_cuenta"),
				rs.getString("tipo_cuenta"), rs.getBigDecimal("monto_fondo"), rs.getString("turno")));
	}

	public String crear(DatosCaja d) {
		return jdbc.queryForObject("""
				insert into tesoreria.cuenta_dinero (tipo, nombre, sede_id)
				values (?, ?, (select id from plataforma.sede where es_principal))
				returning codigo
				""", String.class, d.tipo(), d.nombre());
	}

	public int actualizar(String codigo, DatosCaja d) {
		return jdbc.update("update tesoreria.cuenta_dinero set nombre = ?, activa = ? where codigo = ?", d.nombre(),
				d.activa(), codigo);
	}

	// Datos de la cuenta bancaria: se crean o se actualizan
	public void guardarBanco(String codigo, DatosCaja d) {
		jdbc.update("""
				insert into tesoreria.cuenta_bancaria (cuenta_dinero_id, banco_id, numero_cuenta, tipo_cuenta)
				select c.id, (select b.id from parametro.banco b where b.nombre = ?), ?, ?
				from tesoreria.cuenta_dinero c where c.codigo = ?
				on conflict (empresa_id, cuenta_dinero_id) do update
				set banco_id = excluded.banco_id, numero_cuenta = excluded.numero_cuenta, tipo_cuenta = excluded.tipo_cuenta
				""", d.banco(), d.numeroCuenta(), d.tipoCuenta(), codigo);
	}

	public void guardarFondo(String codigo, DatosCaja d) {
		jdbc.update("""
				insert into tesoreria.fondo_caja_menor (cuenta_dinero_id, monto_fondo)
				select c.id, ? from tesoreria.cuenta_dinero c where c.codigo = ?
				on conflict (empresa_id, cuenta_dinero_id) do update set monto_fondo = excluded.monto_fondo
				""", d.montoFondo(), codigo);
	}

	public String tipo(String codigo) {
		List<String> tipos = jdbc.queryForList("select tipo from tesoreria.cuenta_dinero where codigo = ?", String.class,
				codigo);
		return tipos.isEmpty() ? null : tipos.get(0);
	}

	public boolean nombreUsado(String nombre, String exceptoCodigo) {
		Boolean usado = jdbc.queryForObject("""
				select exists (select 1 from tesoreria.cuenta_dinero where lower(nombre) = lower(?)
				               and codigo is distinct from ?::varchar)
				""", Boolean.class, nombre, exceptoCodigo);
		return Boolean.TRUE.equals(usado);
	}

}
