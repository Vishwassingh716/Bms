package com.vishwas.bms.component;

import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.regex.Pattern;

@Component
public class SchemaConnectionProvider implements MultiTenantConnectionProvider<String> {
    // Whitelist: lowercase letters, digits, underscore. Prevents SQL injection via schema name.
    private static final Pattern SAFE_SCHEMA = Pattern.compile("^[a-z][a-z0-9_]{0,62}$");

    private final DataSource dataSource;

    public SchemaConnectionProvider(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Connection getAnyConnection() throws SQLException {
        return dataSource.getConnection();
    }

    @Override
    public void releaseAnyConnection(Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public Connection getConnection(String tenantSchema) throws SQLException {
        if (!SAFE_SCHEMA.matcher(tenantSchema).matches()) {
            throw new SQLException("Invalid schema name");
        }
        Connection connection = dataSource.getConnection();
        try (Statement st = connection.createStatement()) {
            st.execute("SET search_path TO \"" + tenantSchema + "\", public");
        } catch (SQLException e) {
            connection.close();
            throw e;
        }
        return connection;
    }

    @Override
    public void releaseConnection(String tenantSchema, Connection connection) throws SQLException {
        // CRITICAL: reset before returning to the pool, or the next request inherits this tenant
        try(Statement st = connection.createStatement()) {
            st.execute("SET search_path TO public");
        } finally {
            connection.close();
        }
    }

    @Override public boolean supportsAggressiveRelease() { return false; }
    @Override public boolean isUnwrappableAs(Class<?> unwrapType) { return false; }
    @Override public <T> T unwrap(Class<T> unwrapType) { throw new UnsupportedOperationException(); }

}
