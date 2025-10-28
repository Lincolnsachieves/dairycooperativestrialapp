/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package reports;

/**
 *
 * @author WH-COMPUTERS
 */
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;
import java.sql.*;
public class menuBrokerCommission {
     public static void generatePDF() {
         String sql = """
            SELECT b.broker_name, COUNT(d.delivery_id) AS total_deliveries,
                   SUM(d.liters) AS total_liters, SUM(d.liters * d.price_per_liter) AS total_value
            FROM brokers b
            JOIN deliveries d ON b.broker_id = d.broker_id
            GROUP BY b.broker_id;
        """;

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/dairy_cooperatives", "root", "");
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream("BrokerPerformanceReport.pdf"));
            doc.open();
            doc.add(new Paragraph("Broker Performance Report"));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.addCell("Broker Name");
            table.addCell("Deliveries");
            table.addCell("Total Liters");
            table.addCell("Total Value");

            while (rs.next()) {
                table.addCell(rs.getString("broker_name"));
                table.addCell(rs.getString("total_deliveries"));
                table.addCell(rs.getString("total_liters"));
                table.addCell(rs.getString("total_value"));
            }

            doc.add(table);
            doc.close();
            System.out.println("BrokerPerformanceReport.pdf generated successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
     }
}
