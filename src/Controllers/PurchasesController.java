
package Controllers;

import Models.DynamicComboBox;
import Models.EmployeesDao;
import static Models.EmployeesDao.rol_user;
import Models.Products;
import Models.ProductsDao;
import Models.Purchases;
import Models.PurchasesDao;
import Views.Print;
import Views.SystemView;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;


public class PurchasesController implements ActionListener, MouseListener, KeyListener{

    private Purchases purchase;
    private PurchasesDao purchaseDao;
    private SystemView views;
    Products product = new Products();
    ProductsDao productsDao = new ProductsDao();
    String rol = rol_user; 
    private int getIdSupplier = 0; 
    private int item = 0;
    DefaultTableModel model = new DefaultTableModel();
    DefaultTableModel temp; 
    
    private int selectedProductId = 0;
    

    public PurchasesController(Purchases purchase, PurchasesDao purchaseDao, SystemView views) {
        views.txt_purchase_id.setEnabled(true);
        views.txt_purchase_id.setEditable(false);
        

        
        
        this.purchase = purchase;
        this.purchaseDao = purchaseDao;
        this.views = views;
        //PONER A LA ESCUCHA TEXTOS DE COMPRA
        this.views.txt_purchase_product_code.addKeyListener(this);
        this.views.txt_purchase_price.addKeyListener(this);
        //PONER A LA ESCUCHA EL BOTON DE AGREGAR
        this.views.btn_add_product_to_buy.addActionListener(this);
        //PONER A LA ESCUCHA EL BOTON DE COMPRAR
        this.views.btn_confirm_purchase.addActionListener(this);
        //PONER A LA ESCUCHA EL BOTON DE ELIMINAR
        this.views.btn_remove_purchase.addActionListener(this);
        //PONER A LA ESCUCHA EL BOTON DE NUEVO
        this.views.btn_new_purchase.addActionListener(this);
        //PONER A LA ESCUCHA EL LABEL DEL MENU
        this.views.jLabelPurchases.addMouseListener(this);
        //PONER A LA ESCUCHA EL LABEL DE REPORTES
        this.views.jLabelReports.addMouseListener(this);
        
    }
    
    
    
    
   @Override
public void actionPerformed(ActionEvent e) {

    if (e.getSource() == views.btn_add_product_to_buy) {

        // Obtener proveedor seleccionado
        DynamicComboBox supplier_cmb = (DynamicComboBox) views.cmb_purchase_supplier.getSelectedItem();
        int supplier_id = supplier_cmb.getId();

        // Validación de proveedor único
        if (getIdSupplier == 0) {
            getIdSupplier = supplier_id;
        } else {
            if (getIdSupplier != supplier_id) {
                JOptionPane.showMessageDialog(null,
                        "No se puede realizar una compra con varios proveedores.");
                return;
            }
        }

        // Validar campos
        if (views.txt_purchase_amount.getText().trim().isEmpty()
                || views.txt_purchase_price.getText().trim().isEmpty()
                || views.txt_purchase_product_name.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios.");
            return;
        }

        // Obtener valores
        int amount = Integer.parseInt(views.txt_purchase_amount.getText());
        double price = Double.parseDouble(views.txt_purchase_price.getText());

        // txt_purchase_id = ID PRODUCTO
        String idText = views.txt_product_id.getText().trim();
        int product_id = idText.isEmpty() ? 0 : Integer.parseInt(idText);

        String product_name = views.txt_purchase_product_name.getText();
        String supplier_name = views.cmb_purchase_supplier.getSelectedItem().toString();

        // Validación de cantidad
        if (amount > 0) {

            temp = (DefaultTableModel) views.purchases_table.getModel();

            // Evitar duplicados en la tabla
            for (int i = 0; i < views.purchases_table.getRowCount(); i++) {
                if (views.purchases_table.getValueAt(i, 2).equals(product_name)) {
                    JOptionPane.showMessageDialog(null,
                            "El producto YA está registrado en la tabla de compras.");
                    return;
                }
            }

            // Número de item
            int item = views.purchases_table.getRowCount() + 1;

            // Insertar fila (6 columnas como tu tabla)
            Object[] obj = new Object[6];
            obj[0] = item;              // #
            obj[1] = product_id;        // ID producto
            obj[2] = product_name;      // Nombre del producto
            obj[3] = amount;            // Cantidad
            obj[4] = amount * price;    // Subtotal
            obj[5] = supplier_name;     // Proveedor

            temp.addRow(obj);
            views.purchases_table.setModel(temp);

            // Limpiar campos
            cleanFieldsPurchases();
            views.cmb_purchase_supplier.setEditable(false);
            views.txt_purchase_product_code.requestFocus();

            // Recalcular total
            calculatePurchase();
        }

    } else if (e.getSource() == views.btn_confirm_purchase) {
        insertPurchase();
    }else if(e.getSource() == views.btn_remove_purchase){
        model = (DefaultTableModel) views.purchases_table.getModel();
        model.removeRow(views.purchases_table.getSelectedRow());
        calculatePurchase();
        views.txt_purchase_product_code.requestFocus();
    }else if (e.getSource() == views.btn_new_purchase){
        cleanTableTemp();
        cleanFieldsPurchases();
        
    }
}

public void listAllPurchases(){
    
    if (rol.equals("Administrador") || rol.equals("Auxiliar")){
        List<Purchases> list = purchaseDao.listAllPurchasesQuery();
        model = (DefaultTableModel) views.table_all_purchases.getModel();
        Object[] row = new Object[4];
        for (int i = 0; i<list.size(); i++){
            row[0] = list.get(i).getId();
            row[1] =list.get(i).getSupplier_name_product();
            row [2] = list.get(i).getTotal();
            row [3] = list.get(i).getCreated();
            model.addRow(row);
    }
        views.table_all_purchases.setModel(model);
    }
    
}



    
    public void cleanFieldsPurchases(){
        views.txt_purchase_product_name.setText("");
        views.txt_purchase_price.setText("");
        views.txt_purchase_amount.setText("");
        views.txt_purchase_product_code.setText("");
        views.txt_purchase_subtotal.setText("");
        views.txt_purchase_id.setText("");
        views.txt_purchase_total_to_pay.setText("");
    }
    
    public void calculatePurchase(){
        double total = 0;
        int numRow = views.purchases_table.getRowCount();
        for (int i = 0; i < numRow; i++){
            total = total + Double.parseDouble(String.valueOf(views.purchases_table.getValueAt(i, 4)));
        }
        views.txt_purchase_total_to_pay.setText(""+total);
    }
    
    private void insertPurchase() {
    double total = Double.parseDouble(views.txt_purchase_total_to_pay.getText());
    int employee_id = EmployeesDao.id_user;

    if (purchaseDao.registerPurchasesQuery(getIdSupplier, employee_id, total)) {

        int purchase_id = purchaseDao.purchaseId();

        for (int i = 0; i < views.purchases_table.getRowCount(); i++) {

            int product_id = Integer.parseInt(
                views.purchases_table.getValueAt(i, 1).toString()
            );

            int purchase_amount = Integer.parseInt(
                views.purchases_table.getValueAt(i, 3).toString()
            );

            double purchase_subtotal = Double.parseDouble(
                views.purchases_table.getValueAt(i, 4).toString()
            );

            double purchase_price = purchase_subtotal / purchase_amount;

            // <-- CORREGIR ORDEN: (purchase_id, purchase_price, purchase_amount, purchase_subtotal, product_id)
            purchaseDao.registerPurchaseDetailQuery(
                purchase_id,
                purchase_price,
                purchase_amount,
                purchase_subtotal,
                product_id
            
            );
            
            product = productsDao.searchId(product_id);
            int amount = product.getProduct_quantity() + purchase_amount;
            productsDao.updateStockQuery(amount, product_id);
            
        }

        cleanTableTemp();
        JOptionPane.showMessageDialog(null, "Compra generada con EXITO");
        cleanFieldsPurchases();
        Print print = new Print(purchase_id);
        print.setVisible(true);
        
    }
}
    
    

    
    public void cleanTableTemp(){
        for (int i = 0; i < temp.getRowCount(); i++){
            temp.removeRow(i);
            i = i -1;
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        
        if (e.getSource() == views.jLabelPurchases){
            if (rol.equals("Administrador")){
                views.jTabbedPane1.setSelectedIndex(6);
                cleanTableTemp();
            }else{
                views.jTabbedPane1.setEnabledAt(6, false);
                views.jLabelPurchases.setEnabled(false);
                JOptionPane.showMessageDialog(null, "NO tienes permisos de administrador");
            }
        }else if (e.getSource() == views.jLabelReports){
            views.jTabbedPane1.setSelectedIndex(1);
            cleanTable();
            listAllPurchases();
        }    
    }
    
    public void cleanTable(){
        for (int i = 0; i<model.getRowCount(); i++){
            model.removeRow(i);
            i = i-1;
        }
    }
    

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        
        /*if (e.getSource() == views.txt_purchase_product_code){
            if (e.getKeyCode() == KeyEvent.VK_ENTER){
                if (views.txt_purchase_product_code.getText().equals("")){
                    JOptionPane.showMessageDialog(null, "Ingresa el codigo del producto");
                }else{
                    int id = Integer.parseInt(views.txt_purchase_product_code.getText());
                    products = productsDao.searchCode(id);
                    views.txt_purchase_product_name.setText(products.getName());
                    views.txt_product_id.setText("" + products.getId());
                    views.txt_purchase_amount.requestFocus();
                }
            }
        }*/
        
        if (e.getSource() == views.txt_purchase_product_code) {
    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
        if (views.txt_purchase_product_code.getText().equals("")) {
            JOptionPane.showMessageDialog(null, "Ingresa el codigo del producto");
        } else {
            int id = Integer.parseInt(views.txt_purchase_product_code.getText());
            product = productsDao.searchCode(id);
            if (product != null && product.getId() > 0) {
                views.txt_purchase_product_name.setText(product.getName());
                // llenar ambos campos por seguridad
                views.txt_purchase_id.setText("" + product.getId());
                views.txt_product_id.setText("" + product.getId()); // por si existe ese campo en otra pestaña
                // guardar en variable del controller (ESTO ES LO IMPORTANTE)
                selectedProductId = product.getId();
                System.out.println("DEBUG: producto seleccionado id = " + selectedProductId);
                views.txt_purchase_amount.requestFocus();
            } else {
                JOptionPane.showMessageDialog(null, "Producto no encontrado para el código: " + id);
                selectedProductId = 0;
            }
        }
    }
}
        

    }

    @Override
    public void keyReleased(KeyEvent e) {
        
        if (e.getSource() == views.txt_purchase_price ){
            int quantity;
            double price = 0.0;
            if (views.txt_purchase_amount.getText().equals("")){
                quantity = 1;
                views.txt_purchase_price.setText(""+price);
                
            }else{
                quantity = Integer.parseInt(views.txt_purchase_amount.getText());
                price = Double.parseDouble(views.txt_purchase_price.getText());
                views.txt_purchase_subtotal.setText(""+quantity * price);
                        
            }
                
        }
        
    }
    
    
    
}
