package com.github.saphyra.apphub.integration.framework.db;

import com.github.saphyra.apphub.integration.core.connection.ConnectionProvider;
import com.github.saphyra.apphub.integration.core.util.AutoCloseableImpl;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Slf4j
public class DatabaseUtil {
    private static final String JDBC_DRIVER = "org.postgresql.Driver";

    private static final String FIND_SKYXPLORE_CHARACTER_NAME_BY_USER_ID = "SELECT name FROM skyxplore.character WHERE user_id = '%s'";
    private static final String GET_ROW_COUNT_BY_USER_ID = "SELECT count(*) from %s.%s WHERE %s='%s'";

    private static <T> T query(String sql, Mapper<T> mapper) throws Exception {
        Class.forName(JDBC_DRIVER);
        try (AutoCloseableImpl<Connection> conn = ConnectionProvider.getDatabaseConnection()) {
            Connection connection = conn.getObject();
            try (Statement statement = connection.createStatement()) {
                ResultSet resultSet = statement.executeQuery(sql);

                T result = mapper.map(resultSet);

                statement.close();

                return result;
            }
        }
    }

    public static void insertAlliance(UUID gameId, String allianceName) {
        String sql = "INSERT INTO skyxplore.alliance (alliance_id, game_id, alliance_name) VALUES ('%s', '%s', '%s')".formatted(UUID.randomUUID(), gameId, allianceName);
        try {
            execute(sql);
        } catch (Exception e) {
            throw new RuntimeException("Failed inserting alliance", e);
        }
    }

    public static void setMarkedForDeletionAt(UUID gameId, LocalDateTime markedForDeletionAt) {
        String sql = "UPDATE skyxplore.game SET marked_for_deletion_at = %s WHERE game_id = '%s'".formatted(markedForDeletionAt == null ? "NULL" : "'" + markedForDeletionAt + "'", gameId);
        try {
            execute(sql);
        } catch (Exception e) {
            throw new RuntimeException("Failed setting marked_for_deletion_at for game_id " + gameId, e);
        }
    }

    public static boolean isGameMarkedForDeletion(UUID gameId) {
        String sql = "SELECT marked_for_deletion FROM skyxplore.game WHERE game_id = '%s'".formatted(gameId);

        try {
            return query(
                sql,
                rs -> {
                    if (rs.next()) {
                        return rs.getBoolean(1);
                    }

                    throw new IllegalStateException("Game with game_id " + gameId + " does not exist");
                }
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed querying marked_for_deletion for game_id " + gameId, e);
        }
    }

    private static void execute(String sql) throws Exception {
        Class.forName(JDBC_DRIVER);

        try (AutoCloseableImpl<Connection> conn = ConnectionProvider.getDatabaseConnection()) {
            Connection connection = conn.getObject();
            try (Statement statement = connection.createStatement()) {
                statement.execute(sql);
            }
        }
    }

    public static Optional<String> findSkyXploreCharacterByUserId(UUID userId) {
        String sql = String.format(FIND_SKYXPLORE_CHARACTER_NAME_BY_USER_ID, userId);

        try {
            return query(
                sql,
                rs -> {
                    if (rs.next()) {
                        return Optional.of(rs.getString(1));
                    } else {
                        return Optional.empty();
                    }
                }
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed querying SkyXploreCharacter name", e);
        }
    }

    public static Integer getRowCountByValue(UUID userId, String schema, String tableName, String column) {
        String sql = GET_ROW_COUNT_BY_USER_ID.formatted(schema, tableName, column, userId);

        try {
            return query(
                sql,
                rs -> {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }

                    throw new IllegalStateException("Failed querying row count from table %s.%s for user_id %s".formatted(schema, tableName, userId));
                }
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed querying row count from table %s.%s for user_id %s".formatted(schema, tableName, userId), e);
        }
    }

    public static boolean materialTraderExists() {
        String sql = "SELECT count(*) FROM elite_base.station_service_v2 WHERE service='MATERIAL_TRADER' limit 1";

        try {
            return query(
                sql,
                rs -> {
                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }

                    throw new IllegalStateException("Query returned no results");
                }
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed querying material trader existence", e);
        }
    }

    public static String anyStarSystemName() {
        String sql = "SELECT star_name FROM elite_base.star_system limit 1";

        try {
            return query(
                sql,
                rs -> {
                    if (rs.next()) {
                        return rs.getString(1);
                    }

                    throw new IllegalStateException("Star system does not exist");
                }
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed querying any star system name", e);
        }
    }

    public static Optional<String> starSystemSellingCommodity(String commodity) {
        String sql = """
            SELECT star_name from elite_base.item_commodity_v2
            INNER JOIN elite_base.station_v2 on item_commodity_v2.station_id = station_v2.id
            INNER JOIN elite_base.star_system on station_v2.star_system_id = star_system.id
            WHERE item_name='%s' AND stock > 0
            limit 1
            """.formatted(commodity);

        try {
            return query(
                sql,
                rs -> {
                    if (rs.next()) {
                        return Optional.of(rs.getString(1));
                    }

                    return Optional.empty();
                }
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed querying star system selling commodity: " + commodity, e);
        }
    }

    public static Optional<String> starSystemBuyingCommodity(String commodity) {
        String sql = """
            SELECT star_name from elite_base.item_commodity_v2
            INNER JOIN elite_base.station_v2 on item_commodity_v2.station_id = station_v2.id
            INNER JOIN elite_base.star_system on station_v2.star_system_id = star_system.id
            WHERE item_name='%s' AND demand > 0
            limit 1
            """.formatted(commodity);

        try {
            return query(
                sql,
                rs -> {
                    if (rs.next()) {
                        return Optional.of(rs.getString(1));
                    }

                    return Optional.empty();
                }
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed querying star system selling commodity: " + commodity, e);
        }
    }

    private interface Mapper<T> {
        T map(ResultSet rs) throws SQLException;
    }
}
