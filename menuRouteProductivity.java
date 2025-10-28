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
public class menuRouteProductivity {
         private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/dairy_cooperatives", "root", "");
    }

    public static void generatePDF() {
        String sql = """
                SELECT r.route_code, r.route_name, COUNT(p.pickup_id) AS total_pickups,
                       SUM(p.liters) AS total_liters
                FROM routes r
                JOIN pickups p ON r.route_id = p.route_id
                GROUP BY r.route_id;
                """;

        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream("RouteEfficiencyReport.pdf"));
            doc.open();

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
            Paragraph title = new Paragraph("Route Efficiency Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);
            doc.add(Chunk.NEWLINE);

            // Table
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);

            // Set column widths
            float[] columnWidths = {2f, 3f, 2f, 2f};
            table.setWidths(columnWidths);

            // Table headers with bold font
            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
            String[] headers = {"Route Code", "Route Name", "Total Pickups", "Total Liters"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headFont));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                table.addCell(cell);
            }

            // Table rows
            while (rs.next()) {
                table.addCell(rs.getString("route_code"));
                table.addCell(rs.getString("route_name"));
                table.addCell(String.valueOf(rs.getInt("total_pickups")));
                table.addCell(String.valueOf(rs.getDouble("total_liters")));
            }

            doc.add(table);
            doc.close();
            System.out.println("RouteEfficiencyReport.pdf generated successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
