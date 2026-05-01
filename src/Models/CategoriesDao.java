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

public class CategoriesDao {

    // Instanciar conexión
    ConnectionMySQL cn = new ConnectionMySQL();
    Connection conn;
    PreparedStatement pst;
    ResultSet rs;

    // Registrar Categoria 
    public boolean registerCategoryQuery(Categories categories) {
        String query = "INSERT INTO categories (name, created, `update`) VALUES (?,?,?)";
        Timestamp dateTime = new Timestamp(new Date().getTime());

        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setString(1, categories.getName());
            pst.setTimestamp(2, dateTime); 
            pst.setTimestamp(3, dateTime); 
            pst.execute();
            return true;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al registrar la categoria: " + e);
            return false;
        }
    }

    // Listar categoría
    public List listCateogoriesQuery(String value) {
        List<Categories> list_categories = new ArrayList<>();
        String query = "SELECT * FROM categories";
        String query_search_category = "SELECT * FROM categories WHERE name LIKE '%" + value + "%'";

        try {
            conn = cn.getConnection();

            if (value.equalsIgnoreCase("")) {
                pst = conn.prepareStatement(query);
            } else {
                pst = conn.prepareStatement(query_search_category);
            }

            rs = pst.executeQuery();

            while (rs.next()) {
                Categories category = new Categories();
                category.setId(rs.getInt("id"));
                category.setName(rs.getString("name"));

                list_categories.add(category);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar categorías: " + e);
        }

        return list_categories;
    }
    
    //Modificar categoria
    public boolean updateCategoryQuery(Categories categories) {
        String query = "UPDATE categories SET name = ?, `update` = ? WHERE id = ?";
        Timestamp dateTime = new Timestamp(new Date().getTime());

        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setString(1, categories.getName());
            pst.setTimestamp(2, dateTime); 
            pst.setInt(3, categories.getId()); 
            pst.execute();
            return true;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al modificar la categoria: " + e);
            return false;
        }
    }
    
    //Eliminar categoria
    public boolean deleteCategoriesQuery(int id){
        String query = "DELETE FROM categories WHERE id = "+id;
        try{
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.execute();
            return true;
        }catch(SQLException e){
            JOptionPane.showMessageDialog(null, "Error al eliminar la categoria "+ e);
            return false;
        }
    }
}
