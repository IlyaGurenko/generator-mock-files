package ru.itone.illya4gurenko.service.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import ru.itone.illya4gurenko.config.AppConfig;
import ru.itone.illya4gurenko.config.Base;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * менеджер пула соединений hikaricp и миграций liquibase для postgresql
 */
public class PostgresDataSourceManager extends Base {

    private static final PostgresDataSourceManager INSTANCE = new PostgresDataSourceManager();
    private HikariDataSource dataSource;

    private PostgresDataSourceManager() {}

    public static PostgresDataSourceManager getInstance() {
        return INSTANCE;
    }

    /**
     * инициализирует пул соединений hikaricp и запускает миграции liquibase
     */
    public synchronized void init() {
        if (dataSource != null) {
            return;
        }
        AppConfig cfg = AppConfig.getInstance();

        HikariConfig hikari = new HikariConfig();
        hikari.setJdbcUrl(cfg.getPgUrl());
        hikari.setUsername(cfg.getPgUser());
        hikari.setPassword(cfg.getPgPassword());
        hikari.setMaximumPoolSize(cfg.getPgPoolMaxSize());
        hikari.setMinimumIdle(cfg.getPgPoolMinIdle());
        hikari.setConnectionTimeout(10_000);
        hikari.setPoolName("generator-pg-pool");

        dataSource = new HikariDataSource(hikari);
        runLiquibase();
    }

    private void runLiquibase() {
        try (Connection conn = dataSource.getConnection()) {
            // гарантируем наличие схемы до запуска Liquibase, т.к. changelog-таблицы тоже живут в ней
            try (Statement st = conn.createStatement()) {
                st.execute("CREATE SCHEMA IF NOT EXISTS \"ACC_GEN_FILES\"");
            }

            Database database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(conn));
            database.setDefaultSchemaName("ACC_GEN_FILES");
            database.setLiquibaseSchemaName("ACC_GEN_FILES");
            database.setDatabaseChangeLogTableName("databasechangelog_generator");
            database.setDatabaseChangeLogLockTableName("databasechangeloglock_generator");

            try (Liquibase liquibase = new Liquibase(
                    "db/changelog/db.changelog-master.yaml",
                    new ClassLoaderResourceAccessor(),
                    database)) {
                liquibase.update("");
            }
            info("PostgreSQL Liquibase migrations applied successfully");
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize PostgreSQL / Liquibase", e);
        }
    }

    /**
     * проверяет, инициализирован ли пул соединений
     */
    public boolean isInitialized() {
        return dataSource != null && !dataSource.isClosed();
    }

    public Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new IllegalStateException("PostgresDataSourceManager is not initialized");
        }
        return dataSource.getConnection();
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}
