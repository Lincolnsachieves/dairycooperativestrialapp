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
public class menuMilkPriceTend {
     private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/dairy_cooperatives", "root", "");
    }

    public static void generatePDF() {
        String sql = """
                SELECT price_date, price_per_liter
                FROM milk_prices
                ORDER BY price_date;
                """;

        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream("MilkPriceTrendReport.pdf"));
            doc.open();

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
            Paragraph title = new Paragraph("Milk Price Trend Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);
            doc.add(Chunk.NEWLINE);

            // Table
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);
            table.setWidths(new float[]{3f, 2f});

            // Table headers
            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
            String[] headers = {"Date", "Price per Liter"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headFont));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                table.addCell(cell);
            }

            // Table rows
            while (rs.next()) {
                table.addCell(rs.getString("price_date"));
                table.addCell(String.format("%.2f", rs.getDouble("price_per_liter"))); // formatted price
            }

            doc.add(table);
            doc.close();
            System.out.println("MilkPriceTrendReport.pdf generated successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
