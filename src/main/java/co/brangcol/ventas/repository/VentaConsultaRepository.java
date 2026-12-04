package co.brangcol.ventas.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;

import co.brangcol.ventas.model.MedidaLinea;
import co.brangcol.ventas.model.FiltroVentas;
import co.brangcol.ventas.model.LineaVenta;
import co.brangcol.ventas.model.NotaVenta;
import co.brangcol.ventas.model.Pagina;
import co.brangcol.ventas.model.PagoVenta;
import co.brangcol.ventas.model.VentaEncabezado;
import co.brangcol.ventas.model.VentaResumen;
import co.brangcol.ventas.model.ResumenDia;

@Repository
public class VentaConsultaRepository {

	private static final String RESUMEN = """
			select f.codigo, f.numero_completo, f.clase, f.fecha, f.cliente_nombre, ventas.nombre_vendedor(f.vendedor_id) as vendedor,
			       f.forma_pago, f.fecha_vencimiento, f.estado, f.estado_pago, f.total, f.saldo, count(*) over () as filas
			from ventas.factura f
			join tercero.tercero t on t.empresa_id = f.empresa_id and t.id = f.tercero_id
			where f.estado <> 'BORRADOR'
			""";

	private final JdbcTemplate jdbc;

	private final MedidaLineaRepository medidaLineaRepository;

	public VentaConsultaRepository(JdbcTemplate jdbc, MedidaLineaRepository medidaLineaRepository) {
		this.jdbc = jdbc;
		this.medidaLineaRepository = medidaLineaRepository;
	}

	public Pagina<VentaResumen> listar(FiltroVentas filtro) {
		StringBuilder sql = new StringBuilder(RESUMEN).append(Visibilidad.de("f"));
		List<Object> parametros = new ArrayList<>();
		if (filtro.texto() != null) {
			String patron = "%" + filtro.texto() + "%";
			sql.append(" and (f.numero_completo ilike ? or f.cliente_nombre ilike ? or f.cliente_documento ilike ?)");
			parametros.add(patron);
			parametros.add(patron);
			parametros.add(patron);
		}
		if (filtro.clase() != null) {
			sql.append(" and f.clase = ?");
			parametros.add(filtro.clase());
		}
		if (filtro.cliente() != null) {
			sql.append(" and t.codigo = ?");
			parametros.add(filtro.cliente());
		}
		if (filtro.soloPendientes()) {
			sql.append(" and f.estado = 'EMITIDA' and f.saldo > 0");
		}
		if (filtro.fecha() != null) {
			sql.append(" and f.fecha = ?");
			parametros.add(filtro.fecha());
		}
		sql.append(" order by f.fecha desc, f.id desc limit ? offset ?");
		parametros.add(filtro.tamano());
		parametros.add(filtro.pagina() * filtro.tamano());
		return jdbc.query(sql.toString(), new ResumenExtractor(), parametros.toArray());
	}

	public ResumenDia resumenDelDia(LocalDate fecha, String clase) {
		StringBuilder sql = new StringBuilder("""
				select count(*) as ventas, coalesce(sum(f.total), 0) as total
				from ventas.factura f
				where f.estado = 'EMITIDA' and f.fecha = ?
				""").append(Visibilidad.de("f"));
		List<Object> parametros = new ArrayList<>();
		parametros.add(fecha);
		if (clase != null) {
			sql.append(" and f.clase = ?");
			parametros.add(clase);
		}
		return jdbc.queryForObject(sql.toString(), (rs, n) -> new ResumenDia(rs.getLong("ventas"), rs.getBigDecimal("total")),
				parametros.toArray());
	}

	public List<VentaResumen> deCotizacion(String cotizacion) {
		return jdbc.query(RESUMEN + Visibilidad.de("f")
				+ " and f.cotizacion_id = (select id from ventas.cotizacion where codigo = ?) order by f.id",
				(rs, n) -> resumen(rs), cotizacion);
	}

	public VentaEncabezado encabezado(String codigo) {
		List<VentaEncabezado> encontradas = jdbc.query("""
				select f.codigo, f.numero_completo, f.clase, f.fecha, f.emitida_en, t.codigo as cliente_codigo, f.cliente_nombre,
				       f.cliente_documento, f.cliente_direccion, f.cliente_municipio, f.cliente_telefono, f.cliente_correo,
				       t.es_consumidor_final, ventas.nombre_vendedor(f.vendedor_id) as vendedor, b.nombre as bodega,
				       c.codigo as cotizacion, c.numero as cotizacion_numero, f.forma_pago, f.fecha_vencimiento, f.estado,
				       f.estado_pago, f.subtotal, f.total_descuento, f.total_impuesto, f.total, f.total_pagado, f.saldo,
				       f.observaciones, f.motivo_anulacion
				from ventas.factura f
				join tercero.tercero t on t.empresa_id = f.empresa_id and t.id = f.tercero_id
				left join inventario.bodega b on b.empresa_id = f.empresa_id and b.id = f.bodega_id
				left join ventas.cotizacion c on c.empresa_id = f.empresa_id and c.id = f.cotizacion_id
				where f.codigo = ? and f.estado <> 'BORRADOR'
				""" + Visibilidad.de("f"), (rs, n) -> new VentaEncabezado(rs.getString("codigo"),
				rs.getString("numero_completo"), rs.getString("clase"), rs.getObject("fecha", LocalDate.class),
				rs.getObject("emitida_en", OffsetDateTime.class), rs.getString("cliente_codigo"),
				rs.getString("cliente_nombre"), rs.getString("cliente_documento"), rs.getString("cliente_direccion"),
				rs.getString("cliente_municipio"), rs.getString("cliente_telefono"), rs.getString("cliente_correo"),
				rs.getBoolean("es_consumidor_final"), rs.getString("vendedor"), rs.getString("bodega"),
				rs.getString("cotizacion"), rs.getString("cotizacion_numero"), rs.getString("forma_pago"),
				rs.getObject("fecha_vencimiento", LocalDate.class), rs.getString("estado"), rs.getString("estado_pago"),
				rs.getBigDecimal("subtotal"), rs.getBigDecimal("total_descuento"), rs.getBigDecimal("total_impuesto"),
				rs.getBigDecimal("total"), rs.getBigDecimal("total_pagado"), rs.getBigDecimal("saldo"),
				rs.getString("observaciones"), rs.getString("motivo_anulacion")), codigo);
		return encontradas.isEmpty() ? null : encontradas.get(0);
	}

	public List<LineaVenta> lineas(String codigo) {
		Map<Integer, MedidaLinea> medidas = medidaLineaRepository.deVenta(codigo);
		return jdbc.query("""
				select l.orden, i.codigo as item, l.descripcion, l.cantidad, u.nombre as unidad, l.precio_unitario,
				       l.descuento_porcentaje, l.impuesto_porcentaje, l.subtotal, l.valor_descuento, l.valor_impuesto, l.total
				from ventas.factura f
				join ventas.factura_linea l on l.empresa_id = f.empresa_id and l.factura_id = f.id
				left join producto.item i on i.empresa_id = l.empresa_id and i.id = l.item_id
				join parametro.unidad_medida u on u.id = l.unidad_id
				where f.codigo = ?
				order by l.orden, l.id
				""", (rs, n) -> new LineaVenta(rs.getInt("orden"), rs.getString("item"), rs.getString("descripcion"),
				rs.getBigDecimal("cantidad"), rs.getString("unidad"), rs.getBigDecimal("precio_unitario"),
				rs.getBigDecimal("descuento_porcentaje"), rs.getBigDecimal("impuesto_porcentaje"),
				rs.getBigDecimal("subtotal"), rs.getBigDecimal("valor_descuento"), rs.getBigDecimal("valor_impuesto"),
				rs.getBigDecimal("total"), medidas.get(rs.getInt("orden"))), codigo);
	}

	// Pagos de la factura: si el recibo se uso solo en esta factura, una fila por medio (efectivo, Nequi...);
	// si se repartio entre varias, una fila con lo que se aplico aqui. Tambien saldo a favor y notas credito
	public List<PagoVenta> pagos(String codigo) {
		return jdbc.query("""
				select 'PAGO' as origen, p.numero, a.fecha, mp.nombre as medio, cd.nombre as cuenta, pm.referencia, pm.valor, pm.id as orden
				from ventas.factura f
				join cartera.aplicacion a on a.empresa_id = f.empresa_id and a.factura_id = f.id and a.origen = 'PAGO' and not a.anulada
				join cartera.pago p on p.empresa_id = a.empresa_id and p.id = a.pago_id and p.valor_total = a.valor
				join cartera.pago_medio pm on pm.empresa_id = p.empresa_id and pm.pago_id = p.id
				join tesoreria.medio_pago mp on mp.empresa_id = pm.empresa_id and mp.id = pm.medio_pago_id
				join tesoreria.cuenta_dinero cd on cd.empresa_id = pm.empresa_id and cd.id = pm.cuenta_dinero_id
				where f.codigo = ?
				union all
				select 'PAGO', p.numero, a.fecha,
				       (select string_agg(mp.nombre, ' y ' order by pm.id) from cartera.pago_medio pm
				        join tesoreria.medio_pago mp on mp.empresa_id = pm.empresa_id and mp.id = pm.medio_pago_id
				        where pm.empresa_id = p.empresa_id and pm.pago_id = p.id),
				       (select string_agg(distinct cd.nombre, ', ') from cartera.pago_medio pm
				        join tesoreria.cuenta_dinero cd on cd.empresa_id = pm.empresa_id and cd.id = pm.cuenta_dinero_id
				        where pm.empresa_id = p.empresa_id and pm.pago_id = p.id),
				       (select string_agg(pm.referencia, ', ') from cartera.pago_medio pm where pm.empresa_id = p.empresa_id and pm.pago_id = p.id),
				       a.valor, a.id
				from ventas.factura f
				join cartera.aplicacion a on a.empresa_id = f.empresa_id and a.factura_id = f.id and a.origen = 'PAGO' and not a.anulada
				join cartera.pago p on p.empresa_id = a.empresa_id and p.id = a.pago_id and p.valor_total <> a.valor
				where f.codigo = ?
				union all
				select a.origen, null, a.fecha, null, null, null, a.valor, a.id
				from ventas.factura f
				join cartera.aplicacion a on a.empresa_id = f.empresa_id and a.factura_id = f.id and a.origen <> 'PAGO' and not a.anulada
				where f.codigo = ?
				order by 3, 8
				""", (rs, n) -> new PagoVenta(rs.getString("origen"), rs.getString("numero"),
				rs.getObject("fecha", LocalDate.class), rs.getString("medio"), rs.getString("cuenta"),
				rs.getString("referencia"), rs.getBigDecimal("valor")), codigo, codigo, codigo);
	}

	public List<NotaVenta> notas(String codigo) {
		return jdbc.query("""
				select n.codigo, n.numero_completo, n.tipo, n.fecha, n.motivo, n.total
				from ventas.factura f
				join ventas.nota n on n.empresa_id = f.empresa_id and n.factura_id = f.id and n.estado = 'EMITIDA'
				where f.codigo = ?
				order by n.id
				""", (rs, n) -> new NotaVenta(rs.getString("codigo"), rs.getString("numero_completo"), rs.getString("tipo"),
				rs.getObject("fecha", LocalDate.class), rs.getString("motivo"), rs.getBigDecimal("total")), codigo);
	}

	private static VentaResumen resumen(ResultSet rs) throws SQLException {
		return new VentaResumen(rs.getString("codigo"), rs.getString("numero_completo"), rs.getString("clase"),
				rs.getObject("fecha", LocalDate.class), rs.getString("cliente_nombre"), rs.getString("vendedor"),
				rs.getString("forma_pago"), rs.getObject("fecha_vencimiento", LocalDate.class), rs.getString("estado"),
				rs.getString("estado_pago"), rs.getBigDecimal("total"), rs.getBigDecimal("saldo"));
	}

	private static final class ResumenExtractor implements ResultSetExtractor<Pagina<VentaResumen>> {

		@Override
		public Pagina<VentaResumen> extractData(ResultSet rs) throws SQLException {
			List<VentaResumen> items = new ArrayList<>();
			long total = 0;
			while (rs.next()) {
				items.add(resumen(rs));
				total = rs.getLong("filas");
			}
			return new Pagina<>(items, total);
		}

	}

}
