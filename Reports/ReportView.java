
package bakery.Reports;





import bakery.db.DBConnection;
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
import net.sf.jasperreports.engine.data.JRTableModelDataSource;
import net.sf.jasperreports.engine.export.JRPrintServiceExporter;
import net.sf.jasperreports.engine.export.JRPrintServiceExporterParameter;
import net.sf.jasperreports.view.JasperViewer;



public class ReportView extends JFrame
{
    String fileName;
    HashMap para;
    public ReportView(String fileName, HashMap para)
    {
        this.fileName=fileName;
        this.para=para;
        this.setAlwaysOnTop(true);
//        
    }

    public void view() throws SQLException
    {
        try
        {
            Connection con = DBConnection.getConnection();
            JasperPrint print = JasperFillManager.fillReport(fileName, para, con);
            JasperViewer viewer = new JasperViewer(print);
            this.setContentPane(viewer.getContentPane());
//            Container c = getContentPane();
//            c.add(viewer);            
        this.setBounds(2, 2, 900, 920);
        this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        this.setVisible(true);
        } 
        catch (JRException jRException)
        {
           JOptionPane.showMessageDialog(null, jRException);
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
        this.setBounds(2, 2, 900, 900);
        this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        this.setVisible(true);
        } 
        catch (JRException jRException)
        {
           JOptionPane.showMessageDialog(null, jRException);
        }
        
    }
     
public void printToSpecificPrinter(String printerName) {
    try {
        Connection con = DBConnection.getConnection();
        JasperPrint print = JasperFillManager.fillReport(fileName, para, con);

        JRPrintServiceExporter exporter = new JRPrintServiceExporter();
        exporter.setParameter(JRPrintServiceExporterParameter.JASPER_PRINT, print);
        exporter.setParameter(JRPrintServiceExporterParameter.DISPLAY_PAGE_DIALOG, Boolean.FALSE);
        exporter.setParameter(JRPrintServiceExporterParameter.DISPLAY_PRINT_DIALOG, Boolean.FALSE);

        // Find the printer
        PrintService[] services = PrintServiceLookup.lookupPrintServices(null, null);
        for (PrintService service : services) {
            if (service.getName().equalsIgnoreCase(printerName)) {
                exporter.setParameter(JRPrintServiceExporterParameter.PRINT_SERVICE, service);
                break;
            }
        }

        exporter.exportReport();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Error printing: " + e.getMessage());
    }
}

     public void printDirect() throws SQLException {
    try {
        Connection con = DBConnection.getConnection();
        JasperPrint print = JasperFillManager.fillReport(fileName, para, con);
        
        // true = show print dialog, false = print directly without dialog
        JasperPrintManager.printReport(print, false);
        
    } catch (JRException e) {
        JOptionPane.showMessageDialog(null, "Printing failed: " + e.getMessage());
    }
}

    public void print() { 
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
}
