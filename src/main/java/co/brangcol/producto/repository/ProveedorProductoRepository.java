package co.brangcol.producto.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.producto.model.DatosProveedorProducto;
import co.brangcol.producto.model.ProveedorProducto;

@Repository
public class ProveedorProductoRepository {

	private final JdbcTemplate jdbc;

	public ProveedorProductoRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	// Los mas baratos primero, para comparar a quien conviene comprarle
	public List<ProveedorProducto> listar(String item) {
		return jdbc.query("""
				select t.codigo, t.nombre_completo, t.numero_documento, ip.codigo_proveedor, ip.ultimo_costo,
				       ip.fecha_ultimo_costo
				from producto.item i
				join producto.item_proveedor ip on ip.empresa_id = i.empresa_id and ip.item_id = i.id
				join tercero.tercero t on t.empresa_id = ip.empresa_id and t.id = ip.tercero_id
				where i.codigo = ?
				order by ip.ultimo_costo nulls last, t.nombre_completo
				""", (rs, n) -> new ProveedorProducto(rs.getString("codigo"), rs.getString("nombre_completo"),
				rs.getString("numero_documento"), rs.getString("codigo_proveedor"), rs.getBigDecimal("ultimo_costo"),
				rs.getObject("fecha_ultimo_costo", LocalDate.class)), item);
	}

	public boolean esProveedor(String tercero) {
		Boolean es = jdbc.queryForObject("""
				select exists (select 1 from tercero.tercero t
				               join tercero.proveedor p on p.empresa_id = t.empresa_id and p.tercero_id = t.id
				               where t.codigo = ?)
				""", Boolean.class, tercero);
		return Boolean.TRUE.equals(es);
	}

	// Si ya estaba, se actualizan su codigo y su costo
	public int guardar(String item, String tercero, DatosProveedorProducto datos) {
		return jdbc.update("""
				insert into producto.item_proveedor (item_id, tercero_id, codigo_proveedor, ultimo_costo, fecha_ultimo_costo)
				select i.id, t.id, ?, ?, case when ?::numeric is null then null else current_date end
				from producto.item i, tercero.tercero t
				where i.codigo = ? and t.codigo = ?
				on conflict (empresa_id, item_id, tercero_id) do update
				set codigo_proveedor = excluded.codigo_proveedor,
				    ultimo_costo = coalesce(excluded.ultimo_costo, producto.item_proveedor.ultimo_costo),
				    fecha_ultimo_costo = coalesce(excluded.fecha_ultimo_costo, producto.item_proveedor.fecha_ultimo_costo)
				""", datos.codigoProveedor(), datos.ultimoCosto(), datos.ultimoCosto(), item, tercero);
	}

	public int quitar(String item, String tercero) {
		return jdbc.update("""
				delete from producto.item_proveedor ip
				using producto.item i, tercero.tercero t
				where i.empresa_id = ip.empresa_id and i.id = ip.item_id and i.codigo = ?
				  and t.empresa_id = ip.empresa_id and t.id = ip.tercero_id and t.codigo = ?
				""", item, tercero);
	}

}
