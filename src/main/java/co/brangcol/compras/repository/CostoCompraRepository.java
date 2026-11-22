package co.brangcol.compras.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.compras.model.CostoCompra;

// Costos por unidad base: el ultimo que cobro el proveedor (o el proveedor general si no hay) y los del producto
@Repository
public class CostoCompraRepository {

	private final JdbcTemplate jdbc;

	public CostoCompraRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public CostoCompra costo(String item, String proveedor) {
		List<CostoCompra> encontrados = jdbc.query("""
				select ip.ultimo_costo as costo_proveedor, ip.fecha_ultimo_costo, i.ultimo_costo, i.costo_promedio,
				       i.precio_venta
				from producto.item i
				left join producto.item_proveedor ip on ip.empresa_id = i.empresa_id and ip.item_id = i.id
				     and ip.tercero_id = coalesce((select t.id from tercero.tercero t where t.codigo = ?),
				                                  compras.proveedor_general())
				where i.codigo = ?
				""", (rs, n) -> new CostoCompra(rs.getBigDecimal("costo_proveedor"),
				rs.getObject("fecha_ultimo_costo", LocalDate.class), rs.getBigDecimal("ultimo_costo"),
				rs.getBigDecimal("costo_promedio"), rs.getBigDecimal("precio_venta")), proveedor, item);
		return encontrados.isEmpty() ? null : encontrados.get(0);
	}

}
