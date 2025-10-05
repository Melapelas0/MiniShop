package Database;

import java.util.List;

public interface CRUD<T> {
    // Usamos tipo genérico T para que esta interfaz funcione con cualquier tipo de entidad.
    // En ProductRepository, T será reemplazado por Product.
    T insert(T obj);
    List<T> findAll();
    boolean update(T obj);
    boolean delete(int id);
    T findById(int id);
    T findByName(String name);
}
