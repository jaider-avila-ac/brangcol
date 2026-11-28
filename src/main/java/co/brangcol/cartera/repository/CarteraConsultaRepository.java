package co.brangcol.cartera.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.cartera.model.ClienteCartera;
import co.brangcol.cartera.model.EdadCliente;
import co.brangcol.cartera.model.FacturaCartera;
import co.brangcol.cartera.model.ResumenCartera;

// Lo que deben los clientes: por edades y el estado de cuenta de cada uno
@Repository
public class CarteraConsultaRepository {

	private final JdbcTemplate jdbc;

	public CarteraConsultaRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<EdadCliente> edades(String texto) {
		String patron = texto == null ? null : "%" + texto + "%";
		return jdbc.query("""
				select t.codigo, t.nombre_completo, t.numero_documento,
				       coalesce(e.vigente, 0) as vigente, coalesce(e.dias_1_30, 0) as d1, coalesce(e.dias_31_60, 0) as d2,
				       coalesce(e.dias_61_90, 0) as d3, coalesce(e.mas_de_90, 0) as d4, e.total,
				       coalesce(s.saldo_a_favor, 0) as saldo_favor
				from reportes.v_cartera_edades e
				join tercero.tercero t on t.empresa_id = e.empresa_id and t.id = e.tercero_id
				left join reportes.v_saldo_cliente s on s.empresa_id = e.empresa_id and s.tercero_id = e.tercero_id
				where (cast(? as text) is null or t.nombre_completo ilike ? or t.numero_documento ilike ?)
				order by e.total desc
				""", (rs, n) -> new EdadCliente(rs.getString("codigo"), rs.getString("nombre_completo"),
				rs.getString("numero_documento"), rs.getBigDecimal("vigente"), rs.getBigDecimal("d1"),
				rs.getBigDecimal("d2"), rs.getBigDecimal("d3"), rs.getBigDecimal("d4"), rs.getBigDecimal("total"),
				rs.getBigDecimal("saldo_favor")), patron, patron, patron);
	}

	public ClienteCartera cliente(String codigo) {
		List<ClienteCartera> encontrados = jdbc.query("""
				select t.codigo, t.nombre_completo,
				       case when t.numero_documento is null then null
				            else td.abreviatura || ' ' || t.numero_documento || coalesce('-' || t.dv, '') end as documento,
				       concat_ws(', ', t.direccion, m.nombre) as direccion, t.telefono, coalesce(t.correo_facturacion, t.correo) as correo
				from tercero.tercero t
				join tercero.cliente c on c.empresa_id = t.empresa_id and c.tercero_id = t.id
				left join parametro.tipo_documento_identidad td on td.id = t.tipo_documento_id
				left join parametro.municipio m on m.id = t.municipio_id
				where t.codigo = ? and not t.es_consumidor_final
				""", (rs, n) -> new ClienteCartera(rs.getString("codigo"), rs.getString("nombre_completo"),
				rs.getString("documento"), rs.getString("direccion"), rs.getString("telefono"), rs.getString("correo")),
				codigo);
		return encontrados.isEmpty() ? null : encontrados.get(0);
	}

	public ResumenCartera resumen(String codigo) {
		return jdbc.queryForObject("""
				select coalesce(sum(f.total + f.total_notas_debito), 0) as facturado, coalesce(sum(f.total_pagado), 0) as pagado,
				       coalesce(sum(f.total_notas_credito), 0) as notas, coalesce(sum(f.saldo), 0) as debe,
				       coalesce(sum(f.saldo) filter (where f.fecha_vencimiento < current_date), 0) as vencido,
				       cartera.saldo_favor(t.id) as saldo_favor
				from tercero.tercero t
				left join ventas.factura f on f.empresa_id = t.empresa_id and f.tercero_id = t.id and f.estado = 'EMITIDA'
				where t.codigo = ?
				group by t.id
				""", (rs, n) -> new ResumenCartera(rs.getBigDecimal("facturado"), rs.getBigDecimal("pagado"),
				rs.getBigDecimal("notas"), rs.getBigDecimal("debe"), rs.getBigDecimal("vencido"),
				rs.getBigDecimal("saldo_favor")), codigo);
	}

	public List<FacturaCartera> facturas(String codigo) {
		return jdbc.query("""
				select f.codigo, f.numero_completo, f.clase, f.fecha, f.fecha_vencimiento, f.total + f.total_notas_debito as total,
				       f.total_pagado + f.total_notas_credito as pagado, f.saldo, f.estado_pago, f.dias_vencida
				from reportes.v_factura_estado f
				where f.tercero_codigo = ? and f.estado = 'EMITIDA'
				order by (f.saldo > 0) desc, coalesce(f.fecha_vencimiento, f.fecha), f.id
				""", (rs, n) -> new FacturaCartera(rs.getString("codigo"), rs.getString("numero_completo"),
				rs.getString("clase"), rs.getObject("fecha", LocalDate.class),
				rs.getObject("fecha_vencimiento", LocalDate.class), rs.getBigDecimal("total"),
				rs.getBigDecimal("pagado"), rs.getBigDecimal("saldo"), rs.getString("estado_pago"),
				rs.getInt("dias_vencida")), codigo);
	}

}
