package co.brangcol.ventas.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.ventas.model.AbonoCuenta;
import co.brangcol.ventas.model.CuentaEncabezado;
import co.brangcol.ventas.model.CuentaResumen;

@Repository
// Abierta: lo pagado son sus pagos; ya facturada: lo que diga la factura (incluye pagos hechos despues)
public class CuentaConsultaRepository {

	private static final String RESUMEN = """
			select c.codigo, c.numero, c.fecha, t.codigo as cliente_codigo, t.nombre_completo as cliente, c.estado,
			       (select count(*) from ventas.factura_linea l where l.empresa_id = c.empresa_id and l.factura_id = c.factura_id) as trabajos,
			       coalesce(f.total, 0) as total,
			       case when f.estado = 'EMITIDA' then f.total - f.saldo else ventas.abonado_cuenta(c.id) end as abonado,
			       case when f.estado = 'EMITIDA' then f.saldo else greatest(coalesce(f.total, 0) - ventas.abonado_cuenta(c.id), 0) end as falta,
			       case when f.estado <> 'BORRADOR' then f.codigo end as factura,
			       f.numero_completo as factura_numero, f.codigo as factura_borrador,
			       td.abreviatura || ' ' || t.numero_documento || coalesce('-' || t.dv, '') as cliente_documento,
			       concat_ws(', ', t.direccion, m.nombre) as cliente_direccion, t.telefono,
			       coalesce(t.correo_facturacion, t.correo) as cliente_correo, c.observaciones, c.motivo_anulacion
			from ventas.cuenta_abierta c
			join tercero.tercero t on t.empresa_id = c.empresa_id and t.id = c.tercero_id
			left join parametro.tipo_documento_identidad td on td.id = t.tipo_documento_id
			left join parametro.municipio m on m.id = t.municipio_id
			left join ventas.factura f on f.empresa_id = c.empresa_id and f.id = c.factura_id
			""";

	private final JdbcTemplate jdbc;

	public CuentaConsultaRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<CuentaResumen> listar(String estado, String texto) {
		return jdbc.query(RESUMEN + """
				where (cast(? as varchar) is null or c.estado = cast(? as varchar))
				  and (cast(? as varchar) is null or t.nombre_completo ilike '%' || cast(? as varchar) || '%' or c.numero ilike cast(? as varchar) || '%')
				order by c.estado = 'ABIERTA' desc, c.fecha desc, c.id desc
				limit 200
				""", (rs, n) -> resumen(rs), estado, estado, texto, texto, texto);
	}

	public CuentaEncabezado encabezado(String codigo) {
		List<CuentaEncabezado> lista = jdbc.query(RESUMEN + " where c.codigo = ?", (rs, n) -> new CuentaEncabezado(
				resumen(rs), rs.getString("factura_borrador"), rs.getString("cliente_documento"),
				rs.getString("cliente_direccion"), rs.getString("telefono"), rs.getString("cliente_correo"),
				rs.getString("observaciones"), rs.getString("motivo_anulacion")), codigo);
		return lista.isEmpty() ? null : lista.get(0);
	}

	// Fecha en que se agrego cada trabajo, por orden de linea
	public Map<Integer, LocalDate> fechasTrabajos(String facturaCodigo) {
		Map<Integer, LocalDate> fechas = new HashMap<>();
		jdbc.query("""
				select l.orden, (l.creado_en at time zone 'America/Bogota')::date as fecha
				from ventas.factura f join ventas.factura_linea l on l.empresa_id = f.empresa_id and l.factura_id = f.id
				where f.codigo = ?
				""", rs -> {
			fechas.put(rs.getInt("orden"), rs.getObject("fecha", LocalDate.class));
		}, facturaCodigo);
		return fechas;
	}

	public List<AbonoCuenta> abonos(String codigo) {
		return jdbc.query("""
				select p.codigo, p.numero, p.fecha, p.valor_total, p.estado, p.saldo_antes, p.saldo_despues,
				       (select string_agg(mp.nombre, ', ' order by pm.id) from cartera.pago_medio pm
				        join tesoreria.medio_pago mp on mp.empresa_id = pm.empresa_id and mp.id = pm.medio_pago_id
				        where pm.empresa_id = p.empresa_id and pm.pago_id = p.id) as medios
				from ventas.cuenta_abierta c
				join cartera.pago p on p.empresa_id = c.empresa_id and p.cuenta_abierta_id = c.id
				where c.codigo = ?
				union all
				select p.codigo, p.numero, p.fecha, a.valor, case when a.anulada then 'ANULADO' else p.estado end, a.saldo_antes, a.saldo_despues,
				       (select string_agg(mp.nombre, ', ' order by pm.id) from cartera.pago_medio pm
				        join tesoreria.medio_pago mp on mp.empresa_id = pm.empresa_id and mp.id = pm.medio_pago_id
				        where pm.empresa_id = p.empresa_id and pm.pago_id = p.id)
				from ventas.cuenta_abierta c
				join ventas.factura f on f.empresa_id = c.empresa_id and f.id = c.factura_id and f.estado <> 'BORRADOR'
				join cartera.aplicacion a on a.empresa_id = f.empresa_id and a.factura_id = f.id and a.origen = 'PAGO'
				join cartera.pago p on p.empresa_id = a.empresa_id and p.id = a.pago_id and p.cuenta_abierta_id is null
				where c.codigo = ?
				order by 3, 1
				""", (rs, n) -> new AbonoCuenta(rs.getString("codigo"), rs.getString("numero"),
				rs.getObject("fecha", LocalDate.class), rs.getString("medios"), rs.getBigDecimal("valor_total"),
				rs.getString("estado"), rs.getBigDecimal("saldo_antes"), rs.getBigDecimal("saldo_despues")), codigo, codigo);
	}

	private static CuentaResumen resumen(ResultSet rs) throws SQLException {
		return new CuentaResumen(rs.getString("codigo"), rs.getString("numero"), rs.getObject("fecha", LocalDate.class),
				rs.getString("cliente_codigo"), rs.getString("cliente"), rs.getString("estado"), rs.getInt("trabajos"),
				rs.getBigDecimal("total"), rs.getBigDecimal("abonado"), rs.getBigDecimal("falta"), rs.getString("factura"),
				rs.getString("factura_numero"));
	}

}
