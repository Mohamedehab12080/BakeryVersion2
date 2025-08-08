
package bakery.TOOLS;
import bakery.db.DBConnection;
import java.awt.Container;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.data.JRTableModelDataSource;
import net.sf.jasperreports.view.JasperViewer;



public class ReportView2 extends JFrame
{
    String fileName;
    HashMap para;
    public ReportView2(String fileName, HashMap para)
    {
        this.fileName=fileName;
        this.para=para;
//        
    }

    public void view() throws SQLException
    {
        Connection con=null;
        try
        {
            con= DBConnection.getConnection();
            JasperPrint print = JasperFillManager.fillReport(fileName, para, con);
            JasperViewer viewer = new JasperViewer(print);
            this.setContentPane(viewer.getContentPane());
//            Container c = getContentPane();
//            c.add(viewer);            
        this.setBounds(2, 2, 800, 900);
        this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        this.setVisible(true);
        } 
        catch (JRException jRException)
        {
           JOptionPane.showMessageDialog(null, jRException);
        }
        finally
        {
            try {
                if(con!=null)
                {
                    con.close();
                    System.out.println("Connection Closed Successfully from the ReportView page");
                }else 
                {
                 System.out.println("Connection can't be closed Successfully from the ReportView page");   
                }
            } catch (Exception e) {
            }
        }
        
    }
       public void view1() throws SQLException
    {
        Connection con=null;
        try
        {
            con= DBConnection.getConnection();
            JasperPrint print = JasperFillManager.fillReport(fileName, para, con);
//            JasperViewer viewer = new JasperViewer(print);
//            
//            PrintService defaultService=PrintServiceLookup.lookupDefaultPrintService();
            JasperPrintManager.printReport(print, false);
//            this.setContentPane(viewer.getContentPane());
////            Container c = getContentPane();
////            c.add(viewer);            
//        this.setBounds(2, 2, 800, 900);
//        this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
//        this.setVisible(true);
        } 
        catch (JRException jRException)
        {
           JOptionPane.showMessageDialog(null, jRException);
        }
        finally
        {
            try {
                if(con!=null)
                {
                    con.close();
                    System.out.println("Connection Closed Successfully from the ReportView page");
                }else 
                {
                 System.out.println("Connection can't be closed Successfully from the ReportView page");   
                }
            } catch (Exception e) {
            }
        }
        
    }
    public void view2(DefaultTableModel JRModel,String reportSource)
    {
        try
        {
            JasperReport jr = JasperCompileManager.compileReport(reportSource);
            JasperPrint print = JasperFillManager.fillReport(jr, null, new JRTableModelDataSource(JRModel));
            JasperViewer viewer = new JasperViewer(print,false);
            this.setContentPane(viewer.getContentPane());
//            Container c = getContentPane();
//            c.add(viewer);            
        this.setBounds(2, 2, 900, 700);
        this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        this.setVisible(true);
        } 
        catch (JRException jRException)
        {
           JOptionPane.showMessageDialog(null, jRException);
        }
        
    }
     public void view3(DefaultTableModel JRModel,String reportSource)
    {
        try
        {
            JasperReport jr = JasperCompileManager.compileReport(reportSource);
            JasperPrint print = JasperFillManager.fillReport(jr, para, new JRTableModelDataSource(JRModel));
            JasperViewer viewer = new JasperViewer(print,false);
            this.setContentPane(viewer.getContentPane());
//            Container c = getContentPane();
//            c.add(viewer);            
        this.setBounds(2, 2, 900, 700);
        this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        this.setVisible(true);
        } 
        catch (JRException jRException)
        {
           JOptionPane.showMessageDialog(null, jRException);
        }
        
    }
    public void print() { 
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
}
