
package Controllers;

import Models.EmployeesDao;
import static Models.EmployeesDao.address_user;
import static Models.EmployeesDao.email_user;
import static Models.EmployeesDao.full_name_user;
import static Models.EmployeesDao.id_user;
import static Models.EmployeesDao.telephone_user;
import Views.SystemView;
import java.awt.Color;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;



public class SettingsControllers implements MouseListener {
    private SystemView views;
    public SettingsControllers(SystemView views){
        this.views = views;
        
        this.views.jLabelProducts.addMouseListener(this);
        this.views.jLabelPurchases.addMouseListener(this);
        this.views.jLabelCustomers.addMouseListener(this);
        this.views.jLabelEmployees.addMouseListener(this);
        this.views.jLabelSuppliers.addMouseListener(this);
        this.views.jLabelCategories.addMouseListener(this);
        this.views.jLabelReports.addMouseListener(this);
        this.views.jLabelSettings.addMouseListener(this);
        this.views.jLabelSales.addMouseListener(this);
        
        Profile();
        

        
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getSource() == views.jLabelSettings) {
        views.jTabbedPane1.setSelectedIndex(0); 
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
        
        if(e.getSource()== views.jLabelProducts){
           views.jPanelProducts.setBackground(new Color(215, 165, 125));
        }
        else if(e.getSource()== views.jLabelPurchases){
            views.jPanelPurchases.setBackground(new Color(215, 165, 125));
        }
        else if(e.getSource()== views.jLabelCustomers){
            views.jPanelCustomers.setBackground(new Color(215, 165, 125));
        }
        else if(e.getSource()== views.jLabelEmployees){
            views.jPanelEmployees.setBackground(new Color(215, 165, 125));
        }
        else if(e.getSource()== views.jLabelSuppliers){
            views.jPanelSuplimers.setBackground(new Color(215, 165, 125));
        }
        else if(e.getSource()== views.jLabelCategories){
            views.jPanelCategories.setBackground(new Color(215, 165, 125));
        }
        else if(e.getSource()== views.jLabelReports){
            views.jPanelReports.setBackground(new Color(215, 165, 125));
        }
        else if(e.getSource()== views.jLabelSettings){
            views.jPanelSettings.setBackground(new Color(215, 165, 125));
        }
        else if(e.getSource()== views.jLabelSales){
            views.jPanelSales.setBackground(new Color(215, 165, 125));
        }
        
    }

    @Override
    public void mouseExited(MouseEvent e) {
        
        if(e.getSource()== views.jLabelProducts){
           views.jPanelProducts.setBackground(new Color(155, 100, 60));
        }
        else if(e.getSource()== views.jLabelPurchases){
            views.jPanelPurchases.setBackground(new Color(155, 100, 60));
        }
        else if(e.getSource()== views.jLabelCustomers){
            views.jPanelCustomers.setBackground(new Color(155, 100, 60));
        }
        else if(e.getSource()== views.jLabelEmployees){
            views.jPanelEmployees.setBackground(new Color(155, 100, 60));
        }
        else if(e.getSource()== views.jLabelSuppliers){
            views.jPanelSuplimers.setBackground(new Color(155, 100, 60));
        }
        else if(e.getSource()== views.jLabelCategories){
            views.jPanelCategories.setBackground(new Color(155, 100, 60));
        }
        else if(e.getSource()== views.jLabelReports){
            views.jPanelReports.setBackground(new Color(155, 100, 60));
        }
        else if(e.getSource()== views.jLabelSettings){
            views.jPanelSettings.setBackground(new Color(155, 100, 60));
        }
        else if(e.getSource()== views.jLabelSales){
            views.jPanelSales.setBackground(new Color(155, 100, 60));
        }
        
        
    }

    private void Profile() {
        this.views.txt_id_profile.setText(""+id_user);
        this.views.txt_name_profile.setText(full_name_user);
        this.views.txt_address_profile.setText(address_user);
        this.views.txt_telephone_profile.setText(telephone_user);
        this.views.txt_email_profile.setText(email_user);
    }
    
}
