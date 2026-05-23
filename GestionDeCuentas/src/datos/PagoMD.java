package datos;

import modelo.Pago;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Clase de acceso a datos para la entidad Pago.
 * Capa: Datos (MD).
 * Gestiona las operaciones CRUD sobre la tabla pago en PostgreSQL.
 * A diferencia de Cuenta y Servicio, la eliminación de pagos es física
 * (DELETE real), no lógica.
 *
 * @author Alejandro Flores
 */
public class PagoMD {

    /**
     * Constructor vacío requerido para instanciar la clase desde otras capas.
     */
    public PagoMD() {}

    /**
     * Inserta un nuevo pago en la base de datos.
     * La validación del monto debe realizarse en la capa modelo antes de llamar
     * a este método; aquí no se repite esa lógica de negocio.
     *
     * @param pago objeto Pago con los datos a persistir
     * @return true si la inserción fue exitosa, false en caso contrario
     */
    public boolean insertar(Pago pago) {
        String sql = "INSERT INTO pago (id_cuenta, id_servicio, tipo, monto, descripcion, estado) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            ps.setInt(1, pago.getCuentaId());
            ps.setInt(2, pago.getServicioId());
            ps.setString(3, pago.getTipo());
            ps.setDouble(4, pago.getMonto());
            ps.setString(5, pago.getDescripcion());
            ps.setBoolean(6, pago.getEstado());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Modifica un pago existente identificándolo por su idPago.
     *
     * @param pago objeto Pago con los datos actualizados (debe incluir idPago)
     * @return true si la modificación fue exitosa, false en caso contrario
     */
    public boolean modificar(Pago pago) {
        String sql = "UPDATE pago SET id_cuenta = ?, id_servicio = ?, tipo = ?, "
                   + "monto = ?, descripcion = ?, estado = ? WHERE id_pago = ?";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            ps.setInt(1, pago.getCuentaId());
            ps.setInt(2, pago.getServicioId());
            ps.setString(3, pago.getTipo());
            ps.setDouble(4, pago.getMonto());
            ps.setString(5, pago.getDescripcion());
            ps.setBoolean(6, pago.getEstado());
            ps.setInt(7, pago.getIdPago());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Elimina físicamente un pago de la base de datos mediante un DELETE.
     * Este es el único caso en el sistema donde la eliminación es permanente,
     * a diferencia de Cuenta y Servicio que usan eliminación lógica.
     *
     * @param pago objeto Pago a eliminar (debe incluir idPago)
     * @return true si la eliminación fue exitosa, false en caso contrario
     */
    public boolean eliminar(Pago pago) {
        String sql = "DELETE FROM pago WHERE id_pago = ?";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            ps.setInt(1, pago.getIdPago());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Consulta todos los pagos activos sin aplicar ningún filtro.
     * Incluye los nombres de cuenta y servicio mediante JOIN para
     * que la vista pueda mostrar información legible al usuario.
     *
     * @return ResultSet con el listado completo de pagos activos
     */
    public ResultSet consultar() {
        String sql = "SELECT p.id_pago, p.id_cuenta, c.nombre AS cuenta, "
                   + "p.id_servicio, s.nombre AS servicio, "
                   + "p.tipo, p.monto, p.descripcion, p.estado "
                   + "FROM pago p "
                   + "JOIN cuenta c   ON p.id_cuenta   = c.id_cuenta "
                   + "JOIN servicio s ON p.id_servicio = s.id_servicio "
                   + "WHERE p.estado = true "
                   + "ORDER BY p.id_pago DESC";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            return ps.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Devuelve una lista de `Pago` sin filtros.
     * @return List<Pago>
     */
    public java.util.List<modelo.Pago> consultarList() {
        return cargarPagosList();
    }

    /**
     * Devuelve una lista de `Pago` aplicando el filtro proporcionado.
     * @param filtro Pago con criterios
     * @return List<Pago>
     */
    public java.util.List<modelo.Pago> consultarList(Pago filtro) {
        java.util.List<modelo.Pago> lista = new java.util.ArrayList<>();
        ResultSet rs = consultar(filtro);
        try {
            if (rs != null) {
                while (rs.next()) {
                    modelo.Pago p = new modelo.Pago();
                    p.setIdPago(rs.getInt("id_pago"));
                    p.setCuentaIdForInternalUse(rs.getInt("id_cuenta"));
                    p.setServicioIdForInternalUse(rs.getInt("id_servicio"));
                    p.setTipo(rs.getString("tipo"));
                    p.setMonto(rs.getDouble("monto"));
                    p.setDescripcion(rs.getString("descripcion"));
                    p.setEstado(rs.getBoolean("estado"));
                    p.setCuentaNombre(rs.getString("cuenta"));
                    p.setServicioNombre(rs.getString("servicio"));
                    lista.add(p);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Consulta pagos activos aplicando los criterios presentes en el objeto filtro.
     * Se filtra por cuenta, servicio y/o tipo según los campos que tengan
     * valores distintos de cero o cadena vacía en el objeto recibido.
     *
     * @param filtro objeto Pago con los criterios de búsqueda
     * @return ResultSet con los pagos que coincidan con el filtro
     */
    public ResultSet consultar(Pago filtro) {
        boolean filtroCuenta   = filtro.getCuentaId()   > 0;
        boolean filtroServicio = filtro.getServicioId() > 0;
        boolean filtroTipo     = filtro.getTipo() != null
                                 && !filtro.getTipo().trim().isEmpty();

        StringBuilder sql = new StringBuilder(
            "SELECT p.id_pago, p.id_cuenta, c.nombre AS cuenta, "
          + "p.id_servicio, s.nombre AS servicio, "
          + "p.tipo, p.monto, p.descripcion, p.estado "
          + "FROM pago p "
          + "JOIN cuenta c   ON p.id_cuenta   = c.id_cuenta "
          + "JOIN servicio s ON p.id_servicio = s.id_servicio "
          + "WHERE p.estado = true");

        if (filtroCuenta)   sql.append(" AND p.id_cuenta = ?");
        if (filtroServicio) sql.append(" AND p.id_servicio = ?");
        if (filtroTipo)     sql.append(" AND p.tipo = ?");
        sql.append(" ORDER BY p.id_pago DESC");

        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql.toString());
            int indice = 1;
            if (filtroCuenta)   ps.setInt(indice++, filtro.getCuentaId());
            if (filtroServicio) ps.setInt(indice++, filtro.getServicioId());
            if (filtroTipo)     ps.setString(indice, filtro.getTipo());
            return ps.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Devuelve todos los pagos activos para poblar tablas en la vista.
     * Es un alias de consultar() sin filtros, mantenido por claridad semántica.
     *
     * @return ResultSet con datos enriquecidos de todos los pagos activos
     */
    public ResultSet cargarPagos() {
        return consultar();
    }

    /**
     * Devuelve una lista de objetos `Pago` con los datos enriquecidos (incluye nombres de cuenta y servicio).
     * Utíl para vistas que prefieren trabajar con listas de objetos en lugar de ResultSet.
     *
     * @return List<Pago> con los pagos activos
     */
    public java.util.List<modelo.Pago> cargarPagosList() {
        java.util.List<modelo.Pago> lista = new java.util.ArrayList<>();
        ResultSet rs = cargarPagos();
        try {
            if (rs != null) {
                while (rs.next()) {
                    modelo.Pago p = new modelo.Pago();
                    p.setIdPago(rs.getInt("id_pago"));
                    p.setCuenta(new modelo.Cuenta());
                    p.setServicio(new modelo.Servicio());
                    p.setTipo(rs.getString("tipo"));
                    p.setMonto(rs.getDouble("monto"));
                    p.setDescripcion(rs.getString("descripcion"));
                    p.setEstado(rs.getBoolean("estado"));
                    // establecer ids
                    // Los setters setCuenta/setServicio esperan objetos con id; asignamos directamente los ids
                    p.setCuentaIdForInternalUse(rs.getInt("id_cuenta"));
                    p.setServicioIdForInternalUse(rs.getInt("id_servicio"));
                    // Nombres de cuenta y servicio — usar campos auxiliares en modelo.Pago
                    p.setCuentaNombre(rs.getString("cuenta"));
                    p.setServicioNombre(rs.getString("servicio"));
                    lista.add(p);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}
