
package Models;

import java.sql.Timestamp;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException; 
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;

public class ProductsDao {

    // Instanciar conexión
    ConnectionMySQL cn = new ConnectionMySQL();
    Connection conn;
    PreparedStatement pst;
    ResultSet rs;

    // Registrar productos 
    public boolean registerProductQuery(Products products) {

        String query = "INSERT INTO products (code, name, description, unit_price, created, `update`, category_id) "
                + "VALUES (?,?,?,?,?,?,?)";

        Timestamp dateTime = new Timestamp(new Date().getTime());

        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);

            pst.setInt(1, products.getCode());
            pst.setString(2, products.getName());
            pst.setString(3, products.getDescription());
            pst.setDouble(4, products.getUnit_price());
            pst.setTimestamp(5, dateTime);
            pst.setTimestamp(6, dateTime);
            pst.setInt(7, products.getCategory_id());

            pst.execute();
            return true;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al registrar producto: " + e);
            return false;
        }
    }
    
//Listar Productos
public List<Products> listProductsQuery(String value){
    // Es buena práctica usar el tipo genérico en la declaración
    List <Products> list_products = new ArrayList<>(); 
    
    // Tus consultas están bien para obtener el nombre de la categoría
    String query = "SELECT pro.*, ca.name AS category_name FROM products pro INNER JOIN categories ca ON pro.category_id = ca.id";
    String query_search_products = "SELECT pro.*, ca.name AS category_name FROM"
            + " products pro INNER JOIN categories ca ON pro.category_id = ca.id WHERE pro.name "
            + "LIKE '%"+value+"%'";

    try {
        conn = cn.getConnection();

        if (value.equalsIgnoreCase("")) {
            pst = conn.prepareStatement(query);
        } else {
            pst = conn.prepareStatement(query_search_products);
        }

        
        rs = pst.executeQuery();

        while (rs.next()) {
            Products product = new Products();
            product.setId(rs.getInt("id"));
            product.setCode(rs.getInt("code"));
            product.setName(rs.getString("name"));
            product.setDescription(rs.getString("description"));
            product.setUnit_price(rs.getDouble("unit_price"));
            product.setProduct_quantity(rs.getInt("product_quantity"));
            
            // --- ¡LA CORRECCIÓN CLAVE ESTÁ AQUÍ! ---
            // Recuperamos el ID (si lo necesitas para referencias futuras/actualizar)
            product.setCategory_id(rs.getInt("category_id")); 
            
            // Y recuperamos el nombre de la categoría usando el alias 'category_name' de tu SQL
            // **IMPORTANTE**: Debes tener un método `setCategory_name(String)` en tu clase Products.
            product.setCategory_name(rs.getString("category_name"));
            // ----------------------------------------
            
            list_products.add(product);               
        }

    }catch(SQLException e){
        // Usar System.err.println() o un logger es preferible a JOptionPane.showMessageDialog en código DAO
        JOptionPane.showMessageDialog(null, e.toString()); 
    }
    return list_products;
}

    
    //Modificar productos
    public boolean updateProductQuery(Products product){       
        String query = "UPDATE products SET code = ?, name = ?, description = ?,"
                + "unit_price = ?, `update` = ?, category_id = ? WHERE id = ?";
        Timestamp dateTime = new Timestamp(new Date().getTime());
        
        try{
        conn = cn.getConnection();
        pst = conn.prepareStatement(query);
        
        pst.setInt(1, product.getCode());
        pst.setString(2, product.getName());
        pst.setString(3, product.getDescription());
        pst.setDouble(4, product.getUnit_price());
        pst.setTimestamp(5, dateTime);
        
        pst.setInt(6, product.getCategory_id());
        pst.setInt(7, product.getId());
        
        pst.execute();
        return true;
       }catch(SQLException e){
               JOptionPane.showMessageDialog(null, "Error al modificar el "
                       + "producto "+e);
               return false;
               }      
    }
    
    //Eliminar producto
    public boolean deleteProductQuery(int id){
        String query = "DELETE from products WHERE id = "+id;
        try{
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            
            pst.execute();
            return true;
        }catch(SQLException e){
            JOptionPane.showMessageDialog(null, "No se puede eliminar el"
                    + " producto si tiene relacion con otra tabla "+e);
            return false;
        }
    }
    
    //Buscar producto
    public Products searchProduct(int id){
        String query = "SELECT pro.*, ca.name as category_name from products pro inner join "
                + "categories ca on pro.category_id = ca.id where pro.id = ?";
        Products product = new Products();
        
        try{
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setInt(1, id);
            rs = pst.executeQuery();
            if(rs.next()){
                product.setId(rs.getInt("id"));
                product.setCode(rs.getInt("code"));
                product.setName(rs.getString("name"));
                product.setDescription(rs.getString("description"));
                product.setUnit_price(rs.getDouble("unit_price"));
                product.setCategory_id(rs.getInt("category_id"));
                product.setCategory_name(rs.getString("category_name"));
                       
            }      
        }catch(SQLException e){
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
        return product;
    }
    
    //Buscar producto por codigo
    public Products searchCode (int code){
        String query = "SELECT pro.id, pro.name, pro.unit_price, pro.product_quantity from products pro where pro.code = ?";
        Products product = new Products();
        try{
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            
            pst.setInt(1, code);
            
            rs = pst.executeQuery();
            if (rs.next()){
                product.setId(rs.getInt("id"));
                product.setName(rs.getString("name"));
                product.setUnit_price(rs.getDouble("unit_price"));
                product.setProduct_quantity(rs.getInt("product_quantity"));
            }
        }catch(SQLException e){
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
        return product;
    }
    
    //Traer la cantidad de productos
    public Products searchId (int id){
        String query = "SELECT pro.product_quantity from products pro where pro.id = ?";
        Products product = new Products();
        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setInt(1, id);
            rs = pst.executeQuery();
            if (rs.next()){
                product.setProduct_quantity(rs.getInt("product_quantity"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
        return product;
    }
    
    //Actualizar Stock
    public boolean updateStockQuery(int amount, int product_id){
        String query = "update products set product_quantity = ? where id = ?";
        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setInt(1, amount);
            pst.setInt(2, product_id);
            pst.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
            return false;
        }
    }
    
}
