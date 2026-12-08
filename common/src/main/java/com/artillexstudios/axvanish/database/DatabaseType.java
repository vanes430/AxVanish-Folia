package com.artillexstudios.axvanish.database;

import com.artillexstudios.axvanish.config.Config;
import com.artillexstudios.axvanish.utils.FileUtils;
import com.zaxxer.hikari.HikariConfig;
import org.jooq.SQLDialect;

public enum DatabaseType {
    H2 {
        @Override
        public HikariConfig getConfig() {
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setDataSourceClassName("org.h2.jdbcx.JdbcDataSource");
            hikariConfig.setPoolName("axvanish-database-pool");
            hikariConfig.setMaximumPoolSize(Config.database.pool.maximumPoolSize);
            hikariConfig.addDataSourceProperty("url", "jdbc:h2:./" + FileUtils.PLUGIN_DIRECTORY.toFile() + "/data;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE;IGNORECASE=TRUE");
            return hikariConfig;
        }
    },
    SQLITE {
        @Override
        public HikariConfig getConfig() {
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setDriverClassName("org.sqlite.JDBC");
            hikariConfig.setPoolName("axvanish-database-pool");
            hikariConfig.setMaximumPoolSize(Config.database.pool.maximumPoolSize);
            hikariConfig.setJdbcUrl("jdbc:sqlite:" + FileUtils.PLUGIN_DIRECTORY.toFile() + "/data");
            return hikariConfig;
        }
    },
    MySQL {
        @Override
        public HikariConfig getConfig() {
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setPoolName("axvanish-database-pool");
            hikariConfig.setMaximumPoolSize(Config.database.pool.maximumPoolSize);
            hikariConfig.setMinimumIdle(Config.database.pool.minimumIdle);
            hikariConfig.setMaxLifetime(Config.database.pool.maximumLifetime);
            hikariConfig.setKeepaliveTime(Config.database.pool.keepaliveTime);
            hikariConfig.setConnectionTimeout(Config.database.pool.connectionTimeout);

            hikariConfig.setDriverClassName("com.mysql.jdbc.Driver");
            hikariConfig.setJdbcUrl("jdbc:mysql://" + Config.database.address + ":" + Config.database.port + "/" + Config.database.database);
            hikariConfig.addDataSourceProperty("user", Config.database.username);
            hikariConfig.addDataSourceProperty("password", Config.database.password);
            return hikariConfig;
        }
    };

    public static final DatabaseType[] entries = DatabaseType.values();

    public static DatabaseType parse(String name) {
        for (DatabaseType entry : entries) {
            if (entry.name().equalsIgnoreCase(name)) {
                return entry;
            }
        }

        return DatabaseType.H2;
    }

    // Resolved lazily on purpose: this enum is initialized from Config while
    // the plugin is being constructed, before AxAPI has downloaded the
    // runtime libraries (jOOQ among them). Referencing SQLDialect only from
    // this method keeps enum initialization free of jOOQ class loading.
    public SQLDialect getType() {
        return switch (this) {
            case H2 -> SQLDialect.H2;
            case SQLITE -> SQLDialect.SQLITE;
            case MySQL -> SQLDialect.MYSQL;
        };
    }

    public abstract HikariConfig getConfig();
}
