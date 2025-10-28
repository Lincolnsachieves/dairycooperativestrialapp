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
public class menuPendingAdvances {
     private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/dairy_cooperatives", "root", "");
    }

    public static void generatePDF() {
        String sql = """
                SELECT f.first_name, f.last_name, a.amount, a.status, a.requested_at
                FROM advances a
                JOIN farmers f ON a.farmer_id = f.farmer_id;
                """;

        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream("AdvanceRepaymentReport.pdf"));
            doc.open();

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
            Paragraph title = new Paragraph("Advance Repayment Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);
            doc.add(Chunk.NEWLINE);

            // Table
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);
            table.setWidths(new float[]{2f, 2f, 2f, 2f, 3f});

            // Table headers
            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
            String[] headers = {"First Name", "Last Name", "Amount", "Status", "Requested At"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headFont));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                table.addCell(cell);
            }

            // Table rows
            while (rs.next()) {
                table.addCell(rs.getString("first_name"));
                table.addCell(rs.getString("last_name"));
                table.addCell(String.format("%.2f", rs.getDouble("amount"))); // formatted amount
                table.addCell(rs.getString("status"));
                table.addCell(rs.getString("requested_at"));
            }

            doc.add(table);
            doc.close();
            System.out.println("AdvanceRepaymentReport.pdf generated successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
