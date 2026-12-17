package database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {
    private static Connection koneksi;
    public static Connection configDB() throws SQLException {
        if (koneksi == null || koneksi.isClosed()) {
            String url = "jdbc:mysql://localhost:3306/inventaris_gudang";
            String user = "root";
            String pass = "";
            DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());
            koneksi = DriverManager.getConnection(url, user, pass);
        }
        return koneksi;
    }
}
