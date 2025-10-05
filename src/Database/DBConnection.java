package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    //Declaramos la conexion en nula
    public static Connection objConnection = null;

    //Aca declaramos la variable que abre la conexion
    public static Connection openConnection(){
        //Le decimos que intente hacer la conexion
        try {
            //Esto es necesario para poder hacer la conexion con la base de datos
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url =  "jdbc:mysql://localhost:3306/NameOfYourDatabase";
            String user = "YourUserNameInYourDatabase";
            String password = "YourPasswordInYourDatabase";

            //Aca lo que hacemos es darle los parametros para conectarse a la base de datos.
            objConnection = DriverManager.getConnection(url,user,password);
            //Si se conecto exitosamente aparecera el siguiente mensaje.
            System.out.println("Connected to database successfully");
        } catch (ClassNotFoundException error){ //Si tenemos un error de driver nos dira que error es.
            System.out.println("Driver not found " + error.getMessage());
        } catch (SQLException error){ //Aca mostramos el error de SQL
            System.out.println("SQL Error " + error.getMessage());
        }
        //Aca obtenemos la conexion sea positiva o negativa (conectado o desconectado)
        return objConnection;
    }

    public static void closeConnection(){
        try {
            if (objConnection != null) {
                objConnection.close();
                System.out.println("Connection closed with successfully");
            }
        }catch (SQLException error){
            System.out.println("SQL Error " + error.getMessage());
        }
    }
}
