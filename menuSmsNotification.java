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
public class menuSmsNotification {
     private static Connection connect() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/dairy_cooperatives";
        String user = "root";   // change if needed
        String pass = "";       // add password if applicable
        return DriverManager.getConnection(url, user, pass);
    }

    public static void generatePDF() {
        String sql = """
            SELECT s.sms_id, s.phone, s.message, s.status, s.created_at, f.first_name, f.last_name
            FROM sms_outbox s
            LEFT JOIN farmers f ON s.farmer_id = f.farmer_id
            ORDER BY s.created_at DESC;
        """;

        try (Connection conn = connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            // ✅ Setup document
            Document doc = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(doc, new FileOutputStream("SMSCommunicationReport.pdf"));
            doc.open();

            // ✅ Header
            Paragraph title = new Paragraph("SMS Communication Report",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLUE));
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);
            doc.add(new Paragraph("Generated on: " + new java.util.Date().toString()));
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph(" "));

            // ✅ Table setup
            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1, 2, 2, 4, 1.5f, 2});

            table.addCell("SMS ID");
            table.addCell("Farmer Name");
            table.addCell("Phone");
            table.addCell("Message");
            table.addCell("Status");
            table.addCell("Sent At");

            // ✅ Populate table
            while (rs.next()) {
                String farmerName = (rs.getString("first_name") != null)
                        ? rs.getString("first_name") + " " + rs.getString("last_name")
                        : "N/A";

                table.addCell(String.valueOf(rs.getInt("sms_id")));
                table.addCell(farmerName);
                table.addCell(rs.getString("phone"));
                table.addCell(rs.getString("message"));
                table.addCell(rs.getString("status"));
                table.addCell(rs.getString("created_at"));
            }

            doc.add(table);
            doc.close();
            System.out.println("✅ SMSCommunicationReport.pdf generated successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
