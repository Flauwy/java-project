import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DbHandler implements AutoCloseable {
    private final Connection conn;

    public DbHandler(String dbUrl) throws SQLException {
        this.conn = DriverManager.getConnection(dbUrl);
    }

    private void createTables() throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("DROP TABLE IF EXISTS games");
            st.execute("DROP TABLE IF EXISTS platforms");
            st.execute("DROP TABLE IF EXISTS genres");
            st.execute("DROP TABLE IF EXISTS publishers");

            st.execute("CREATE TABLE platforms (id INTEGER PRIMARY KEY, name TEXT UNIQUE)");
            st.execute("CREATE TABLE genres (id INTEGER PRIMARY KEY, name TEXT UNIQUE)");
            st.execute("CREATE TABLE publishers (id INTEGER PRIMARY KEY, name TEXT UNIQUE)");
            st.execute("""
                    CREATE TABLE games (
                        id INTEGER PRIMARY KEY,
                        rank_num INTEGER UNIQUE,
                        name TEXT,
                        year INTEGER,
                        platform_id INTEGER REFERENCES platforms(id),
                        genre_id INTEGER REFERENCES genres(id),
                        publisher_id INTEGER REFERENCES publishers(id),
                        na_sales REAL,
                        eu_sales REAL,
                        jp_sales REAL,
                        other_sales REAL,
                        global_sales REAL
                    )
                    """);
        }
    }

    public void saveGames(List<Game> games) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        conn.setAutoCommit(false);
        try {
            createTables();
            insertGames(games);
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }

    private void insertGames(List<Game> games) throws SQLException {
        Map<String, Integer> platformIds = new HashMap<>();
        Map<String, Integer> genreIds = new HashMap<>();
        Map<String, Integer> publisherIds = new HashMap<>();

        String sql = """
                INSERT INTO games (rank_num, name, year, platform_id, genre_id, publisher_id,
                                   na_sales, eu_sales, jp_sales, other_sales, global_sales)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Game g : games) {
                int pId = getOrInsertId("platforms", g.platform, platformIds);
                int gId = getOrInsertId("genres", g.genre, genreIds);
                int pubId = getOrInsertId("publishers", g.publisher, publisherIds);

                ps.setInt(1, g.rank);
                ps.setString(2, g.name);
                ps.setObject(3, g.year);
                ps.setInt(4, pId);
                ps.setInt(5, gId);
                ps.setInt(6, pubId);
                ps.setDouble(7, g.naSales);
                ps.setDouble(8, g.euSales);
                ps.setDouble(9, g.jpSales);
                ps.setDouble(10, g.otherSales);
                ps.setDouble(11, g.globalSales);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private int getOrInsertId(String table, String value, Map<String, Integer> cache) throws SQLException {
        if (cache.containsKey(value)) return cache.get(value);

        int id = cache.size() + 1;
        String sql = "INSERT INTO " + table + " (id, name) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, value);
            ps.executeUpdate();
        }
        cache.put(value, id);
        return id;
    }

    public Map<String, Double> getAverageSales() throws SQLException {
        String sql = """
                SELECT p.name, AVG(g.global_sales) AS average_sales
                FROM games g JOIN platforms p ON g.platform_id = p.id
                GROUP BY p.name
                ORDER BY average_sales DESC, p.name
                """;
        Map<String, Double> averages = new LinkedHashMap<>();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                averages.put(rs.getString("name"), rs.getDouble("average_sales"));
            }
        }
        return averages;
    }

    public void printTopEu2000() throws SQLException {
        String sql = """
                SELECT g.name, p.name AS platform, g.eu_sales
                FROM games g
                JOIN platforms p ON g.platform_id = p.id
                WHERE g.year = 2000
                ORDER BY g.eu_sales DESC
                LIMIT 1
                """;
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                System.out.printf("2. Европа, 2000 г. — лидер продаж: %s (%s) — %.2f млн копий%n",
                        rs.getString("name"), rs.getString("platform"), rs.getDouble("eu_sales"));
            }
        }
    }

    public void printTopSportsJp2000to2006() throws SQLException {
        String sql = """
                SELECT g.name, g.jp_sales
                FROM games g
                JOIN genres gr ON g.genre_id = gr.id
                WHERE g.year BETWEEN 2000 AND 2006 AND gr.name = 'Sports'
                ORDER BY g.jp_sales DESC
                LIMIT 1
                """;
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                System.out.printf("3. Япония, Sports, 2000–2006 гг. — лидер продаж: %s — %.2f млн копий%n",
                        rs.getString("name"), rs.getDouble("jp_sales"));
            }
        }
    }

    public void close() throws SQLException {
        if (conn != null && !conn.isClosed()) {
            conn.close();
        }
    }
}