package com.fca.desarrollo.integracion;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;

import org.dbunit.Assertion;
import org.dbunit.database.DatabaseConfig;
import org.dbunit.database.DatabaseConnection;
import org.dbunit.database.IDatabaseConnection;
import org.dbunit.dataset.Column;
import org.dbunit.dataset.DefaultTable;
import org.dbunit.dataset.IDataSet;
import org.dbunit.dataset.ITable;
import org.dbunit.dataset.datatype.DataType;
import org.dbunit.dataset.xml.FlatXmlDataSetBuilder;
import org.dbunit.ext.mysql.MySqlDataTypeFactory;
import org.dbunit.ext.mysql.MySqlMetadataHandler;
import org.dbunit.operation.DatabaseOperation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fca.desarrollo.unitarias.unitcrud.dao.DAOUsuarioMySQL;
import com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario;
import com.fca.desarrollo.unitarias.unitcrud.servicio.UsuarioServicio;

@DisplayName("Pruebas de integracion con DBUnit para UsuarioServicio")
public class UsuarioServicioIntegracionTest {

    private static final String JDBC_URL = "jdbc:mysql://localhost:3307/calidad2026";
    private static final String JDBC_USER = "root";
    private static final String JDBC_PASS = "123456";

    private Connection jdbcConnection;
    private IDatabaseConnection dbUnitConnection;
    private UsuarioServicio usuarioServicio;

    @BeforeEach
    void setUp() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        jdbcConnection = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASS);

        dbUnitConnection = new DatabaseConnection(jdbcConnection, "calidad2026");
        DatabaseConfig config = dbUnitConnection.getConfig();
        config.setProperty(DatabaseConfig.PROPERTY_DATATYPE_FACTORY, new MySqlDataTypeFactory());
        config.setProperty(DatabaseConfig.PROPERTY_METADATA_HANDLER, new MySqlMetadataHandler());

        IDataSet initialDataSet = cargarDataSet("usuario_dataset.xml");
        DatabaseOperation.CLEAN_INSERT.execute(dbUnitConnection, initialDataSet);

        try (Statement stmt = jdbcConnection.createStatement()) {
            stmt.execute("ALTER TABLE Usuario AUTO_INCREMENT = 3");
        }

        usuarioServicio = new UsuarioServicio(new DAOUsuarioMySQL());
    }

    @AfterEach
    void tearDown() throws Exception {
        if (dbUnitConnection != null) {
            dbUnitConnection.close();
        }
        if (jdbcConnection != null && !jdbcConnection.isClosed()) {
            jdbcConnection.close();
        }
    }

    private IDataSet cargarDataSet(String nombreArchivo) throws Exception {
        InputStream stream = getClass().getClassLoader().getResourceAsStream(nombreArchivo);
        if (stream == null) {
            throw new IllegalArgumentException("No se encontro el archivo XML: " + nombreArchivo);
        }
        return new FlatXmlDataSetBuilder().build(stream);
    }

    private DefaultTable crearTablaDesdeUsuarios(List<Usuario> usuarios) throws Exception {
        Column[] columnas = new Column[] {
                new Column("id", DataType.VARCHAR),
                new Column("nombre", DataType.VARCHAR),
                new Column("email", DataType.VARCHAR),
                new Column("password", DataType.VARCHAR)
        };
        DefaultTable tabla = new DefaultTable("Usuario", columnas);
        for (Usuario usuario : usuarios) {
            tabla.addRow(new Object[] {
                    String.valueOf(usuario.getId()),
                    usuario.getNombre(),
                    usuario.getEmail(),
                    usuario.getPassword()
            });
        }
        return tabla;
    }

    @Test
    @DisplayName("1. Crear un usuario comparando XML")
    void crearUsuarioComparandoXml() throws Exception {
        usuarioServicio.createUser("Carlos Ruiz", "carlos@correo.com", "claveNueva1");

        ITable tablaActual = dbUnitConnection.createDataSet().getTable("Usuario");
        ITable tablaEsperada = cargarDataSet("usuario_expected_create.xml").getTable("Usuario");

        Assertion.assertEquals(tablaEsperada, tablaActual);
    }

    @Test
    @DisplayName("2. Borrar usuario comparando XML")
    void borrarUsuarioComparandoXml() throws Exception {
        usuarioServicio.deleteUser(2);

        ITable tablaActual = dbUnitConnection.createDataSet().getTable("Usuario");
        ITable tablaEsperada = cargarDataSet("usuario_expected_delete.xml").getTable("Usuario");

        Assertion.assertEquals(tablaEsperada, tablaActual);
    }

    @Test
    @DisplayName("3. Actualizar password comparando XML")
    void actualizarPasswordComparandoXml() throws Exception {
        Usuario cambios = new Usuario("Ana Lopez", "ana@correo.com", "claveNueva16", 1);
        usuarioServicio.updateUser(cambios);

        ITable tablaActual = dbUnitConnection.createDataSet().getTable("Usuario");
        ITable tablaEsperada = cargarDataSet("usuario_expected_update_password.xml").getTable("Usuario");

        Assertion.assertEquals(tablaEsperada, tablaActual);
    }

    @Test
    @DisplayName("4. Buscar por email comparando XML")
    void buscarPorEmailComparandoXml() throws Exception {
        Usuario encontrado = usuarioServicio.findUserByEmail("ana@correo.com");

        ITable tablaActual = crearTablaDesdeUsuarios(List.of(encontrado));
        ITable tablaEsperada = cargarDataSet("usuario_expected_buscar_email.xml").getTable("Usuario");

        Assertion.assertEquals(tablaEsperada, tablaActual);
    }

    @Test
    @DisplayName("5. Buscar todos comparando XML")
    void buscarTodosComparandoXml() throws Exception {
        List<Usuario> usuarios = usuarioServicio.findAllUsers();

        ITable tablaActual = crearTablaDesdeUsuarios(usuarios);
        ITable tablaEsperada = cargarDataSet("usuario_expected_buscar_todos.xml").getTable("Usuario");

        Assertion.assertEquals(tablaEsperada, tablaActual);
    }
}
