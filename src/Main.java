import Controller.DatesProduct;
import Database.DBConnection;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        // Llamamos al método para abrir la conexión
        Connection conn = DBConnection.openConnection();

        // Validamos si se conectó
        if (conn != null) {
            System.out.println("✅ La conexión se estableció correctamente.");
        } else {
            System.out.println("❌ No se pudo establecer la conexión.");
        }

        // Cerramos la conexión
        DBConnection.closeConnection();

        DatesProduct.showMenu();
    }
}