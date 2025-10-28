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
public class menuEmployeePickup {
     private static final String DB_URL = "jdbc:mysql://localhost:3306/dairy_cooperatives";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";
     public static void generatePDF() {
         String filePath = "Employee_Pickup_Summary_Report.pdf";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {

            // Query to summarize pickups by employee
            String sql = """
                SELECT e.employee_id, e.full_name,
                       COUNT(p.pickup_id) AS total_pickups,
                       IFNULL(SUM(p.liters_collected), 0) AS total_liters
                FROM employees e
                LEFT JOIN milk_pickups p ON e.employee_id = p.employee_id
                GROUP BY e.employee_id, e.full_name
                ORDER BY total_pickups DESC;
            """;

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream(filePath));
            doc.open();

            // Title
            Paragraph title = new Paragraph("Employee Pickup Summary Report",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK));
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Summary of milk pickups handled by each employee."));
            doc.add(new Paragraph(" "));

            // Table
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.addCell("Employee ID");
            table.addCell("Full Name");
            table.addCell("Total Pickups");
            table.addCell("Total Liters Collected");

            while (rs.next()) {
                table.addCell(String.valueOf(rs.getInt("employee_id")));
                table.addCell(rs.getString("full_name"));
                table.addCell(String.valueOf(rs.getInt("total_pickups")));
                table.addCell(String.format("%.2f", rs.getDouble("total_liters")));
            }

            doc.add(table);
            doc.close();

            System.out.println("✅ Employee Pickup Summary Report generated: " + filePath);

        } catch (Exception e) {
            e.printStackTrace();
        }
     }
    
}
