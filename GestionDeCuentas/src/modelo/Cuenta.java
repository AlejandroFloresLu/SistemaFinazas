package modelo;

import datos.CuentaMD;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase de entidad que representa una cuenta financiera personal del usuario.
 * Contiene los atributos, las validaciones de negocio y delega la persistencia
 * en la clase CuentaMD de la capa de datos.
 * Capa: Modelo.
 *
 * @author Alejandro Flores
 */
public class Cuenta {

    // Tipos de cuenta permitidos por el sistema
    public static final String TIPO_DINERO_DISPONIBLE  = "Dinero Disponible";
    public static final String TIPO_TARJETAS_CREDITO   = "Tarjetas de Crédito";
    public static final String TIPO_DEUDAS_PRESTAMOS   = "Deudas/Préstamos";
    public static final String TIPO_INVERSIONES_AHORROS = "Inversiones/Ahorros";

    /**
     * Arreglo con los cuatro tipos de cuenta válidos, usado para poblar
     * combos en la vista y para la validación interna.
     */
    public static final String[] TIPOS_VALIDOS = {
        TIPO_DINERO_DISPONIBLE,
        TIPO_TARJETAS_CREDITO,
        TIPO_DEUDAS_PRESTAMOS,
        TIPO_INVERSIONES_AHORROS
    };

    // Atributos de la entidad, con sus valores por defecto
    private int     idCuenta   = 0;
    private String  tipoCuenta = "";
    private String  nombre     = "";
    private boolean estado     = true;

    /**
     * Constructor vacío requerido para instanciar la entidad sin datos previos.
     */
    public Cuenta() {}

    // -------------------------------------------------------------------------
    // Getters y setters
    // -------------------------------------------------------------------------

    public int getIdCuenta() {
        return idCuenta;
    }

    public void setIdCuenta(int idCuenta) {
        this.idCuenta = idCuenta;
    }

    public String getTipoCuenta() {
        return tipoCuenta;
    }

    public void setTipoCuenta(String tipoCuenta) {
        this.tipoCuenta = tipoCuenta;
    }

    public String getNombre() {
        return nombre;
    }

    /**
     * Asigna el nombre de la cuenta aplicando trim() y toLowerCase()
     * para normalizar el dato antes de guardarlo.
     *
     * @param nombre texto ingresado por el usuario
     */
    public void setNombre(String nombre) {
        if (nombre != null) {
            this.nombre = nombre.trim().toLowerCase();
        } else {
            this.nombre = "";
        }
    }

    public boolean getEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    // -------------------------------------------------------------------------
    // Lógica de negocio
    // -------------------------------------------------------------------------

    /**
     * Verifica que los datos principales de la cuenta sean válidos
     * antes de intentar persistirlos en la base de datos.
     * Comprueba que el nombre no esté vacío y que el tipo de cuenta
     * corresponda a uno de los cuatro valores permitidos.
     *
     * @return true si los datos son correctos, false en caso contrario
     */
    public boolean verificarDP() {
        if (nombre == null || nombre.trim().isEmpty()) {
            return false;
        }
        for (String tipo : TIPOS_VALIDOS) {
            if (tipo.equals(tipoCuenta)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Restablece todos los atributos a sus valores por defecto.
     * Se utiliza para limpiar el formulario después de una operación.
     */
    public void limpiarDatos() {
        idCuenta   = 0;
        tipoCuenta = "";
        nombre     = "";
        estado     = true;
    }

    /**
     * Persiste la cuenta actual en la base de datos delegando la operación
     * en la clase CuentaMD de la capa de datos.
     * @return true si la inserción fue exitosa
     */
    public boolean grabarDP() {
        CuentaMD cuentaMD = new CuentaMD();
        return cuentaMD.insertar(this);
    }

    /**
     * Modifica la cuenta actual en la base de datos.
     * @return true si la modificación fue exitosa
     */
    public boolean modificarDP() {
        CuentaMD cuentaMD = new CuentaMD();
        return cuentaMD.modificar(this);
    }

    /**
     * Borra lógicamente la cuenta actual.
     * @return true si la operación fue exitosa
     */
    public boolean borrarDP() {
        CuentaMD cuentaMD = new CuentaMD();
        return cuentaMD.borrar(this);
    }

    /**
     * Verifica si la cuenta tiene movimientos asociados.
     * @return true si tiene movimientos
     */
    public boolean verificarMovimientos() {
        CuentaMD cuentaMD = new CuentaMD();
        return cuentaMD.verificarMovimientos(this);
    }

    /**
     * Consulta todas las cuentas para la vista.
     * @return ResultSet con las cuentas
     */
    public static ResultSet consultarTodos() {
        CuentaMD cuentaMD = new CuentaMD();
        return cuentaMD.consultar();
    }

    /**
     * Consulta cuentas filtradas.
     * @return ResultSet con las cuentas filtradas
     */
    public ResultSet consultarFiltro() {
        CuentaMD cuentaMD = new CuentaMD();
        return cuentaMD.consultar(this);
    }

    /**
     * Carga todas las cuentas.
     * @return ResultSet con las cuentas cargadas
     */
    public static ResultSet cargarCuentasTodos() {
        CuentaMD cuentaMD = new CuentaMD();
        return cuentaMD.cargarCuentas();
    }

    /**
     * Consulta todas las cuentas activas sin aplicar ningún filtro.
     *
     * @return ResultSet con el listado completo de cuentas activas
     */
    public List<Cuenta> buscarCuentas() {
        List<Cuenta> lista = new ArrayList<>();
        CuentaMD cuentaMD = new CuentaMD();
        ResultSet rs = cuentaMD.consultar();
        try {
            if (rs != null) {
                while (rs.next()) {
                    Cuenta c = new Cuenta();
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

    /**
     * Consulta cuentas activas aplicando los criterios de búsqueda
     * que contenga el objeto filtro (tipo y/o nombre).
     *
     * @param filtro objeto Cuenta con los campos a utilizar como criterio de búsqueda
     * @return ResultSet con las cuentas que coincidan con el filtro
     */
    public List<Cuenta> buscarCuentas(Cuenta filtro) {
        List<Cuenta> lista = new ArrayList<>();
        CuentaMD cuentaMD = new CuentaMD();
        ResultSet rs = cuentaMD.consultar(filtro);
        try {
            if (rs != null) {
                while (rs.next()) {
                    Cuenta c = new Cuenta();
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
}
