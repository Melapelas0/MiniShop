package Model;

import Database.CRUD;
import Database.DBConnection;
import Entity.Product;

import javax.swing.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

                                                                                //NOTA:
                                                                        //Cuando trabajamos con signos (?,?,?)
                                                                    //Siempre se usa PreparedStatement, proteje contra inyeciones
                                                                //Maneja automaticamente todos los datos existenes (int, str, double, etc)

//Se pone implements, porque CRUD es una interfaz
//CRUD<Product> significa que esos métodos en <Product> van a trabajar con objetos del tipo Product.
public class ProductRepository implements CRUD<Product> {

    //Aca hacemos la sobreescritura de nuestro CRUD
    @Override
    public Product insert(Product product) {

        //Aca abrimos la conexion
        //Esto se hace mediante el DBConnection.openConnection() que es una funcion que ya la tenemos definida en database
        Connection objConnection = DBConnection.openConnection();

        //Abrimos un try para que intente hacer lo que esta adentro, en caso tal de que no funcione ira al catch
        PreparedStatement objPrepare = null;
        ResultSet objResultSet = null;

        try {
            //Intentamos hacer la query SQL, los signos de interrogacion son para evitar inyecciones SQL
            String sql = "INSERT INTO Product(Name, Price, Stock) VALUES (?, ?, ?)";

            //Aca preparamos el statement que sirve como puente entre las peticiones que mandamos aqui a la base de datos
            //PreparedStatement.RETURN_GENERATED_KEYS, el PreparedStatement pone todos los valores por defecto para
            //Poder poner valores y el RETURNGENERATEDKEYS es el que indica que queremos que recupere las claves automaticas
            //Osea que nos devuelva el ID automaticamente (Del nuevo producto).
            objPrepare = objConnection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);

            // Asignar el valor a los ? ? ?
            //El objPrepare se usa para preparar el objeto a las peticiones que va a recibir
            objPrepare.setString(1, product.getName());
            objPrepare.setDouble(2, product.getPrice());
            objPrepare.setInt(3, product.getStock());

            //Ejecutamos la query
            objPrepare.executeUpdate();

            //El ResultSet es una palabra predeterminada Recupera las claves
            //Generadas automáticamente por la base de datos (como el ID del nuevo producto).
            objResultSet = objPrepare.getGeneratedKeys();

            //Con el while recorremos fila por fila para asegurarnos de que se procesen todos los resultados
            //si hay más de uno. Si hay más de uno solo abra una fila con un unico ID
            while (objResultSet.next()) {
                //Obtiene el valor de la primer columna que seria el ID generado y lo asignamos al product.
                //Esto nos permite que el objeto tenga el mismo ID que en la base de datos, lo cual nos facilita
                //La manipulacion del mismo para actualizar, mostrar, etc.
                product.setID(objResultSet.getInt(1));
            }

            //Mostramos que fue añadido exitosamente
            JOptionPane.showMessageDialog(null, "Product Inserted Successfully");

        } catch (Exception error) {
            //Aca hacemos el catch de que en caso de que haya un error nos salga el tipo de error.
            JOptionPane.showMessageDialog(null, error.getMessage());
        } finally {
            //Aca cerramos los recursos
            try {
                if (objResultSet != null) objResultSet.close();
                if (objPrepare != null) objPrepare.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            DBConnection.closeConnection();
        }

        //Y retornamos el product creado
        return product;
    }

    @Override
    public List<Product> findAll() {
        //Aca hacemos una Lista de objetos para guardar los productos.
        List<Product> list = new ArrayList<>();

        //abrimos la base de datos
        Connection objConnection = DBConnection.openConnection();
        PreparedStatement objPrepare = null;
        ResultSet result = null;

        try {
            String sql = "SELECT * FROM Product";

            //Aca preparamos el statement que sirve como puente entre las peticiones que mandamos aqui a la base de datos
            objPrepare = objConnection.prepareStatement(sql);

            //Ejecutamos la query y guardamos lo ejecutado dentro de una variable
            result = objPrepare.executeQuery();
            //Estas dos cosas de ponen para evitar fugas de conexion.



            //Con el while recorremos fila por fila para asegurarnos de que se procesen todos los resultados
            while (result.next()) {
                //Crear producto para poder agregarlo a la lista
                Product product = new Product();

                product.setID(result.getInt("ID"));
                product.setName(result.getString("Name"));
                product.setPrice(result.getDouble("Price"));
                product.setStock(result.getInt("Stock"));

                //Aca agregamos cada producto a la lista de Product
                list.add(product);
            }
        } catch (Exception error) {
            JOptionPane.showMessageDialog(null, error.getMessage());
        } finally {
            //Cerramos recursos
            try {
                if (result != null) result.close();
                if (objPrepare != null) objPrepare.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            DBConnection.closeConnection();
        }

        return list;
    }

    @Override
    public boolean update(Product product) {
        Connection objConnection = DBConnection.openConnection();
        PreparedStatement objPrepare = null;

        //Ponemos por defecto en false
        boolean isUpdated = false;

        try {
            String sql = "UPDATE Product SET Name = ?, Price = ?, Stock = ? WHERE ID = ?";
            objPrepare = objConnection.prepareStatement(sql);

            //Asignamos valor a cada parametro
            objPrepare.setString(1, product.getName());
            objPrepare.setDouble(2, product.getPrice());
            objPrepare.setInt(3, product.getStock());
            objPrepare.setInt(4, product.getID());

            // Guardamos el resultado de la bd para verificar si si hubo modificaciones en las columnas
            int result = objPrepare.executeUpdate();

            //Si hubo mas de una columna modificada significa que fue exitoso
            if (result > 0) {
                isUpdated = true;
                JOptionPane.showMessageDialog(null, "The product was updated");
            }
        } catch (Exception error) {
            JOptionPane.showMessageDialog(null, error.getMessage());
        } finally {
            try {
                if (objPrepare != null) objPrepare.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            DBConnection.closeConnection();
        }

        return isUpdated;
    }

    @Override
    public boolean delete(int id) {
        Connection objConnection = DBConnection.openConnection();
        PreparedStatement objPrepare = null;
        boolean isDeleted = false;

        try {
            String sql = "DELETE FROM Product WHERE ID = ?";
            objPrepare = objConnection.prepareStatement(sql);

            //Paso el Id del producto que pusieron para eliminarlo.
            objPrepare.setInt(1, id);

            //Obtengo las columnas afectadas
            int result = objPrepare.executeUpdate();

            //Si mas de una columna fue modificada eso significa que fue eliminada
            if (result > 0) {
                isDeleted = true;
                JOptionPane.showMessageDialog(null, "The product was removed");
            }
        } catch (Exception error) {
            JOptionPane.showMessageDialog(null, error.getMessage());
        } finally {
            try {
                if (objPrepare != null) objPrepare.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            DBConnection.closeConnection();
        }

        return isDeleted;
    }

    @Override
    public Product findById(int id) {
        Connection objConnection = DBConnection.openConnection();
        PreparedStatement objPrepare = null;
        ResultSet result = null;
        Product product = null;
        try {
            String sql = "SELECT * FROM Product WHERE ID = ?";
            objPrepare = objConnection.prepareStatement(sql);
            objPrepare.setInt(1, id);
            result = objPrepare.executeQuery();
            while (result.next()) {
                product = new Product();
                product.setID(result.getInt("ID"));
                product.setName(result.getString("Name"));
                product.setPrice(result.getDouble("Price"));
                product.setStock(result.getInt("Stock"));
            }
        } catch (Exception error) {
            JOptionPane.showMessageDialog(null, error.getMessage());
        }
        DBConnection.closeConnection();
        return product;
    }

    @Override
    public Product findByName(String name) {
        Connection objConnection = DBConnection.openConnection();
        PreparedStatement objPrepare = null;
        ResultSet result = null;
        Product product = null;
        try {
            String sql = "SELECT * FROM Product WHERE Name like ?";
            objPrepare = objConnection.prepareStatement(sql);
            objPrepare.setString(1, name);
            result = objPrepare.executeQuery();
            while (result.next()) {
                product = new Product();
                product.setID(result.getInt("ID"));
                product.setName(result.getString("Name"));
                product.setPrice(result.getDouble("Price"));
                product.setStock(result.getInt("Stock"));
            }
        } catch (Exception error) {
            JOptionPane.showMessageDialog(null, error.getMessage());
        }
        DBConnection.closeConnection();
        return product;
    }
}