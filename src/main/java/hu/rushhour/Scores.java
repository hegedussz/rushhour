package hu.rushhour;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class Scores {
    private String url;

    public Scores(String url) {
        this.url = url;
    }

    private Connection connect() throws SQLException {
        Connection conn = DriverManager.getConnection(url);
        Statement st = conn.createStatement();
        st.executeUpdate("CREATE TABLE IF NOT EXISTS scores (name TEXT, wins INTEGER)");
        st.close();
        return conn;
    }

    public void addWin(String name) throws SQLException {
        Connection conn = connect();

        PreparedStatement update = conn.prepareStatement("UPDATE scores SET wins = wins + 1 WHERE name = ?");
        update.setString(1, name);
        int changed = update.executeUpdate();
        update.close();

        if (changed == 0) {
            PreparedStatement insert = conn.prepareStatement("INSERT INTO scores VALUES (?, 1)");
            insert.setString(1, name);
            insert.executeUpdate();
            insert.close();
        }
        conn.close();
    }

    public ArrayList<String> list() throws SQLException {
        ArrayList<String> result = new ArrayList<>();
        Connection conn = connect();
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery("SELECT name, wins FROM scores ORDER BY wins DESC");
        while (rs.next()) {
            result.add(rs.getString("name") + ": " + rs.getInt("wins"));
        }
        rs.close();
        st.close();
        conn.close();
        return result;
    }
}
