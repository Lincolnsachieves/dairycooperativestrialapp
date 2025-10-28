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
public class menuFarmerPerformance {
     private static final String DB_URL = "jdbc:mysql://localhost:3306/dairy_cooperatives";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";
     public static void generatePDF() {
          String filePath = "Farmer_Performance_Report.pdf";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {

            // Query combines milk deliveries and earnings per farmer
            String sql = """
                SELECT f.farmer_id, f.full_name,
                       IFNULL(SUM(md.liters_collected), 0) AS total_liters,
                       IFNULL(SUM(md.liters_collected * 1200), 0) AS estimated_earnings
                FROM farmers f
                LEFT JOIN milk_deliveries md ON f.farmer_id = md.farmer_id
                GROUP BY f.farmer_id, f.full_name
                ORDER BY total_liters DESC;
            """;

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream(filePath));
            doc.open();

            // Title
            Paragraph title = new Paragraph("Farmer Performance Report",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK));
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Performance comparison of farmers based on deliveries and estimated earnings."));
            doc.add(new Paragraph(" "));

            // Table
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.addCell("Farmer ID");
            table.addCell("Full Name");
            table.addCell("Total Liters");
            table.addCell("Estimated Earnings (UGX)");

            while (rs.next()) {
                table.addCell(String.valueOf(rs.getInt("farmer_id")));
                table.addCell(rs.getString("full_name"));
                table.addCell(String.format("%.2f", rs.getDouble("total_liters")));
                table.addCell(String.format("%.0f", rs.getDouble("estimated_earnings")));
            }

            doc.add(table);
            doc.close();

            System.out.println("✅ Farmer Performance Report generated: " + filePath);

        } catch (Exception e) {
            e.printStackTrace();
        }
     }
}
