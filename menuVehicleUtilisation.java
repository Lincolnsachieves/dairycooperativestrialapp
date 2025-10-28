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
public class menuVehicleUtilisation {
      private static Connection connect() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/dairy_cooperatives";
        String user = "root";  
        String pass = "";   
        return DriverManager.getConnection(url, user, pass);
    }

    public static void generatePDF() {
        String sql = """
            SELECT v.plate_number, v.owner_type, COUNT(p.pickup_id) AS total_trips,
                   SUM(p.liters) AS total_liters
            FROM vehicles v
            JOIN pickups p ON v.vehicle_id = p.vehicle_id
            GROUP BY v.vehicle_id;
        """;

        try (Connection conn = connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream("VehicleUtilizationReport.pdf"));
            doc.open();

            // ✅ Title section
            Paragraph title = new Paragraph("Vehicle Utilization Report",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BaseColor.BLUE));
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Generated on: " + new java.util.Date().toString()));
            doc.add(new Paragraph(" "));

            // ✅ Table
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3, 2, 2, 2});
            table.addCell("Plate Number");
            table.addCell("Owner Type");
            table.addCell("Total Trips");
            table.addCell("Total Liters");

            while (rs.next()) {
                table.addCell(rs.getString("plate_number"));
                table.addCell(rs.getString("owner_type"));
                table.addCell(String.valueOf(rs.getInt("total_trips")));
                table.addCell(String.valueOf(rs.getDouble("total_liters")));
            }

            doc.add(table);
            doc.close();

            System.out.println("✅ VehicleUtilizationReport.pdf generated successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
     }

