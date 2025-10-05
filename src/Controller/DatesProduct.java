package Controller;

import javax.naming.Name;
import javax.swing.JOptionPane;
import Model.*;
import Entity.Product;
import java.util.List;

public class DatesProduct{
    //Contadores de operaciones Altas, bajas y actualizaciones.
    private static int CountHigh = 0;
    private static int CountLow = 0;
    private static int CountUpdates = 0;


    //Hacemos esto para tener una variable propia de DatesProduct, ninguna clase puede acceder a esta
    //Static hace que esto pertenezca a una clase no es un objeto, significa que no debemos crear una instancia de DatesProduct para usarla
    //Final significa que no puede ser cambiada
    //ProductRepository es lo que hereda las clases de Model y contiene todas las operaciones
    //Repository es una variable que permite hacer operaciones CRUD sobre Product.
    //new ProductRepository() Creamos una nueva instancia (objeto)
    private static final ProductRepository repository = new ProductRepository();


    //Hacemos el menu
    public static void showMenu() {
        String option;
        while (true) {
            option = JOptionPane.showInputDialog(
                            "1. Get all products\n" +
                            "2. Add new product\n" +
                            "3. Update product\n" +
                            "4. Delete Product\n" +
                            "5. Search product by id\n" +
                            "6. Find product by name\n" +
                            "7. Leave\n\n" +
                            "Choose a option:"
            );

            if (option == null) break; // Si el usuario cierra la ventana

            switch (option) {
                case "1":
                    AllProducts();
                    break;
                case "2":
                    AddProduct();
                    break;
                case "3":
                    UpdateProduct();
                    break;
                case "4":
                    DeleteProduct();
                    break;
                case "5":
                    SearchProductByID();
                    break;
                case "6":
                    FindByName();
                    break;
                case "7":
                    getResume();
                    JOptionPane.showMessageDialog(null, "Leaving the program...");
                    break;
                default:
                    JOptionPane.showMessageDialog(null, "Invalid option.");
            }
        }
    }

    //Hacemos el metodo de mostrar todos los productos
    private static void AllProducts() {
        try {
            //Hacemos una lista que agarra las variables definidas en el constructor dentro de Product (Entity)
            //Luego le decimos que acceda a ProductRepository con la variable de repository y el .finAll() es el metodo que ya hicimos
            List<Product> products = repository.findAll();
            //Si producto es vacio aparecera el mensaje de que el producto no se registro
            if (products.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No products registered.");
                return;
            }

            //El StringBuilder lo que hace es rendelizar la memoria, ya que lo que hace es que en vez de juntar
            //varios tipos String, no crea uno nuevo si no que modifica el ya existente.
            StringBuilder sb = new StringBuilder("=== PRODUCT LIST ===\n");

            //Hacemos un for each para que recorra uno por uno
            for (Product p : products) {

                //Aca añadimos un texto ID y luego con el append(p.getID()) guardamos el ID que acabamos de crear
                sb.append("ID: ").append(p.getID())
                        //Asi sucesivamente con todos
                        .append(" | Name: ").append(p.getName())
                        .append(" | Price: ").append(p.getPrice())
                        .append(" | Stock: ").append(p.getStock())
                        .append("\n");
            }
            JOptionPane.showMessageDialog(null, sb.toString());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error products: " + e.getMessage());
        }
    }

    //Metodo para añadir productos
    private static void AddProduct() {
        try {
            String Name = JOptionPane.showInputDialog("Enter the name of the product:");
            //Hacemos la comparacion del nombre
            if (Name == null || Name.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Name can't be empty.");
                return;
            }

            double Price = Double.parseDouble(JOptionPane.showInputDialog("Enter the price:"));
            int Stock = Integer.parseInt(JOptionPane.showInputDialog("Enter the stock:"));

            //Hacemos la variable de new product que van los valores directamente al constructor vacio en Product
            Product product = new Product(Name, Price, Stock);

            //Recordemos que ya declaramos esta palabra más arriba, aqui lo que hacemos es insertar lo dado en Product
            repository.insert(product);

            //Le sumamos 1
            CountHigh++;
            JOptionPane.showMessageDialog(null, "Product added successfully.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid price or stock value.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error adding product: " + e.getMessage());
        }
    }

    //Metodo para actualizar el producto
    private static void UpdateProduct() {
        try {
            //Pedimos el numero del producto
            int id = Integer.parseInt(JOptionPane.showInputDialog("Enter the ID of the product to update:"));

            //Creamos una variable que es para buscar el ID que escribieron en la base de datos.
            Product existing = repository.findById(id);

            //Si el ID ingresado arriba es nulo o inexistente saldra el mensaje de producto no encontrado.
            if (existing == null) {
                JOptionPane.showMessageDialog(null, "Product not found.");
                return;
            }

            String name = JOptionPane.showInputDialog("Enter new name:", existing.getName());
            double price = Double.parseDouble(JOptionPane.showInputDialog("Enter new price:", existing.getPrice()));
            int stock = Integer.parseInt(JOptionPane.showInputDialog("Enter new stock:", existing.getStock()));

            //Aca hacemos la agregacion de los productos pasados arriba que seria el nuevo nombre, nuevo precio y nuevo stock
            existing.setName(name);
            existing.setPrice(price);
            existing.setStock(stock);


            //Aca hacemos un booleano que accedera a nuestro metodo update declarado en Model
            //Lo que hace esto es que ejecuta el codigo en la base de datos
            //Si salio bien nos aparecera el mensaje de producto añadido correctamente
            boolean updated = repository.update(existing);

            //Aca hacemos la comparacion y dependiendo de como se ejecuto nos saldra el mensaje correspondiente
            if (updated) {
                CountUpdates++;
                JOptionPane.showMessageDialog(null, "Product updated successfully.");
            } else {
                JOptionPane.showMessageDialog(null, "No product was updated.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid input data.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error updating product: " + e.getMessage());
        }
    }

    //Metodo para eliminar el producto
    private static void DeleteProduct() {
        try {
            int id = Integer.parseInt(JOptionPane.showInputDialog("Enter the ID of the product to delete:"));

            //Aca hacemos un metodo de confirmacion que tiene por defecto Java, el cual es ConfirmDialog
            //El "Are you sure to delete this product" es el mensaje que le aparecera al usuario
            //"Confirm" sera el titulo arriba y el JOptionPane.YES_NO_OPTION
            //Le dice a Java que la ventana debe mostrar solo dos botones: “Yes” y “No”.
            int confirm = JOptionPane.showConfirmDialog(null, "Are you sure to delete this product?", "Confirm", JOptionPane.YES_NO_OPTION);

            //Si el JOption es YES eliminara el Producto como sabe que presiono YES, porque yes tiene el valor de 0
            //Recordar que 0 es YES y 1 o 2 es NO, tambien recordar que int recibe es numeros no Str
            if (confirm == JOptionPane.YES_OPTION) {

                //Aqui llamamos a nuestro metodo Delete de Model y le pasamos el booleano deleted y el ID al final
                boolean deleted = repository.delete(id);

                //Si encontro el producto que intenta eliminar nos saldra que se elimino con exito
                if (deleted) {
                    //Aca le sumamos uno a la cuenta de contador bajo
                    CountLow++;
                    JOptionPane.showMessageDialog(null, "Product deleted successfully.");
                } else {
                    JOptionPane.showMessageDialog(null, "Product not found.");
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid ID.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error deleting product: " + e.getMessage());
        }
    }

    //Metodo de buscar producto por su ID
    private static void SearchProductByID() {
        try {
            int id = Integer.parseInt(JOptionPane.showInputDialog("Enter the product ID:"));

            //Usamos nuestro metodo finByID de Model
            Product product = repository.findById(id);

            //Si no esta el numero que pasaron nos saldra el mensaje que no se encontro
            if (product == null) {
                JOptionPane.showMessageDialog(null, "No product found with that ID.");
                return;
            }

            //En caso tal de que si se encuentre saldra el mensaje completo con la informacion del producto en especifico
            JOptionPane.showMessageDialog(null,
                    "=== PRODUCT FOUND ===\n" +
                            "ID: " + product.getID() + "\n" +
                            "Name: " + product.getName() + "\n" +
                            "Price: " + product.getPrice() + "\n" +
                            "Stock: " + product.getStock()
            );
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid ID.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error searching product: " + e.getMessage());
        }
    }

    //Metodo para buscar el producto por su nombre
    private static void FindByName() {
        try {
            String name = JOptionPane.showInputDialog("Enter the name or part of the name to search:");

            //Verificamos que el nombre no contenga espacios, este vacio o nulo.
            if (name == null || name.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "You must enter a name.");
                return;
            }

            //Buscamos el nombre que paso
            Product product = repository.findByName(name);

            //Nuevamente volvemos a verificar, ante tod0 la seguridad
            if (product == null) {
                JOptionPane.showMessageDialog(null, "No product found with that name.");
                return;
            }


            //Mostramos la info
            JOptionPane.showMessageDialog(null,
                    "=== PRODUCT FOUND ===\n" +
                            "ID: " + product.getID() + "\n" +
                            "Name: " + product.getName() + "\n" +
                            "Price: " + product.getPrice() + "\n" +
                            "Stock: " + product.getStock()
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error searching product: " + e.getMessage());
        }
    }

    //Metodo para mostrar el resumen de tod0 lo que hicimos
    private static void getResume() {
        //Hacemos el String.format que es la mejor concatenacion para mi
        String summary = String.format(
                "=== OPERATIONS SUMMARY ===\n" +
                        "Added: %d\nDeleted: %d\nUpdated: %d",
                CountHigh, CountLow, CountUpdates
        );
        JOptionPane.showMessageDialog(null, summary);
    }
}