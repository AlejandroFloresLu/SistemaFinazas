package datos;

import modelo.Cuenta;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Clase de acceso a datos para la entidad Cuenta.
 * Capa: Datos (MD).
 * Gestiona las operaciones CRUD sobre la tabla cuenta en PostgreSQL,
 * incluyendo validación de nombres duplicados y verificación de dependencias
 * antes de permitir la eliminación.
 *
 * @author Alejandro Flores
 */
public class CuentaMD {

    /**
     * Constructor vacío requerido para instanciar la clase desde otras capas.
     */
    public CuentaMD() {}

    /**
     * Inserta una nueva cuenta en la base de datos.
     * Antes de insertar verifica que no exista otra cuenta activa
     * con el mismo nombre para evitar duplicados.
     *
     * @param cuenta objeto Cuenta con los datos a persistir
     * @return true si la inserción fue exitosa, false si hubo error o nombre duplicado
     */
    public boolean insertar(Cuenta cuenta) {
        if (existeNombre(cuenta)) {
            System.out.println("[CuentaMD] Ya existe una cuenta activa con ese nombre.");
            return false;
        }
        String sql = "INSERT INTO cuenta (tipo_cuenta, nombre, estado) VALUES (?, ?, ?)";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            ps.setString(1, cuenta.getTipoCuenta());
            ps.setString(2, cuenta.getNombre());
            ps.setBoolean(3, cuenta.getEstado());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Modifica una cuenta existente identificándola por su idCuenta.
     * Verifica que el nuevo nombre no coincida con el de otra cuenta activa.
     *
     * @param cuenta objeto Cuenta con los datos actualizados (debe incluir idCuenta)
     * @return true si la modificación fue exitosa, false en caso contrario
     */
    public boolean modificar(Cuenta cuenta) {
        if (existeNombreExcluyendo(cuenta)) {
            System.out.println("[CuentaMD] Ya existe otra cuenta activa con ese nombre.");
            return false;
        }
        String sql = "UPDATE cuenta SET tipo_cuenta = ?, nombre = ?, estado = ? "
                   + "WHERE id_cuenta = ?";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            ps.setString(1, cuenta.getTipoCuenta());
            ps.setString(2, cuenta.getNombre());
            ps.setBoolean(3, cuenta.getEstado());
            ps.setInt(4, cuenta.getIdCuenta());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Realiza la eliminación lógica de una cuenta marcándola como inactiva
     * (estado = false). El registro permanece en la base de datos para
     * mantener la integridad referencial con los pagos existentes.
     *
     * @param cuenta objeto Cuenta a desactivar (debe incluir idCuenta)
     * @return true si la operación fue exitosa, false en caso contrario
     */
    public boolean borrar(Cuenta cuenta) {
        String sql = "UPDATE cuenta SET estado = false WHERE id_cuenta = ?";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            ps.setInt(1, cuenta.getIdCuenta());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Consulta todas las cuentas activas sin aplicar ningún filtro.
     *
     * @return ResultSet con el listado completo de cuentas activas
     */
    public ResultSet consultar() {
        String sql = "SELECT id_cuenta, tipo_cuenta, nombre, estado "
                   + "FROM cuenta WHERE estado = true ORDER BY nombre";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            return ps.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Consulta cuentas activas aplicando los criterios presentes en el objeto filtro.
     * Si el tipo de cuenta o el nombre no están vacíos, se usan como condiciones
     * de búsqueda. Ambos pueden combinarse en una misma consulta.
     *
     * @param filtro objeto Cuenta con los criterios de búsqueda (tipo y/o nombre)
     * @return ResultSet con las cuentas que coincidan con el filtro
     */
    public ResultSet consultar(Cuenta filtro) {
        boolean filtroTipo   = filtro.getTipoCuenta() != null
                               && !filtro.getTipoCuenta().trim().isEmpty();
        boolean filtroNombre = filtro.getNombre() != null
                               && !filtro.getNombre().trim().isEmpty();

        StringBuilder sql = new StringBuilder(
            "SELECT id_cuenta, tipo_cuenta, nombre, estado "
          + "FROM cuenta WHERE estado = true");

        if (filtroTipo)   sql.append(" AND tipo_cuenta = ?");
        if (filtroNombre) sql.append(" AND nombre LIKE ?");
        sql.append(" ORDER BY nombre");

        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql.toString());
            int indice = 1;
            if (filtroTipo)   ps.setString(indice++, filtro.getTipoCuenta());
            if (filtroNombre) ps.setString(indice, "%" + filtro.getNombre() + "%");
            return ps.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Verifica si una cuenta tiene pagos activos asociados en la base de datos.
     * Se utiliza para bloquear la eliminación de cuentas con movimientos registrados.
     *
     * @param cuenta objeto Cuenta con el idCuenta a verificar
     * @return true si existen pagos asociados, false en caso contrario
     */
    public boolean verificarMovimientos(Cuenta cuenta) {
        String sql = "SELECT COUNT(*) FROM pago WHERE id_cuenta = ? AND estado = true";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            ps.setInt(1, cuenta.getIdCuenta());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Devuelve todas las cuentas activas para poblar los combos de la vista.
     * Incluye el tipo de cuenta además del nombre para que la vista
     * pueda mostrar información más completa en los controles desplegables.
     *
     * @return ResultSet con id_cuenta, tipo_cuenta y nombre de cuentas activas
     */
    public ResultSet cargarCuentas() {
        String sql = "SELECT id_cuenta, tipo_cuenta, nombre, estado "
                   + "FROM cuenta WHERE estado = true ORDER BY nombre";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            return ps.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Versión que devuelve una lista de objetos `Cuenta` en lugar de ResultSet.
     * Útil para capas superiores que prefieren trabajar con objetos de dominio.
     *
     * @return List<Cuenta> con las cuentas activas
     */
    public java.util.List<modelo.Cuenta> cargarCuentasList() {
        java.util.List<modelo.Cuenta> lista = new java.util.ArrayList<>();
        ResultSet rs = cargarCuentas();
        try {
            if (rs != null) {
                while (rs.next()) {
                    modelo.Cuenta c = new modelo.Cuenta();
                    c.setIdCuenta(rs.getInt("id_cuenta"));
                    c.setTipoCuenta(rs.getString("tipo_cuenta"));
                    c.setNombre(rs.getString("nombre"));
                    lista.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // -------------------------------------------------------------------------
    // Métodos privados de apoyo interno
    // -------------------------------------------------------------------------

    /**
     * Verifica si ya existe una cuenta activa con el mismo nombre.
     * Se usa antes de insertar para prevenir duplicados.
     *
     * @param cuenta objeto Cuenta con el nombre a verificar
     * @return true si el nombre ya está registrado en otra cuenta activa
     */
    private boolean existeNombre(Cuenta cuenta) {
        String sql = "SELECT COUNT(*) FROM cuenta "
                   + "WHERE LOWER(nombre) = ? AND estado = true";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            ps.setString(1, cuenta.getNombre().toLowerCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Verifica si el nombre ya pertenece a otra cuenta activa distinta a la actual.
     * Se usa antes de modificar para prevenir duplicados sin bloquear el propio registro.
     *
     * @param cuenta objeto Cuenta con el idCuenta actual y el nuevo nombre a verificar
     * @return true si otro registro activo tiene el mismo nombre
     */
    private boolean existeNombreExcluyendo(Cuenta cuenta) {
        String sql = "SELECT COUNT(*) FROM cuenta "
                   + "WHERE LOWER(nombre) = ? AND estado = true AND id_cuenta != ?";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            ps.setString(1, cuenta.getNombre().toLowerCase());
            ps.setInt(2, cuenta.getIdCuenta());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
