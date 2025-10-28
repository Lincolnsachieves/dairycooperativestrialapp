package reports;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author WH-COMPUTERS
 */
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;
import java.sql.*;
public class menuEarnings {
    public static void generatePDF() {
        String fileName = "FarmerEarningsReport.pdf";
        try {
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, new FileOutputStream(fileName));
            document.open();

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLUE);
            Paragraph title = new Paragraph("Farmer Earnings Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));

            // Table
            PdfPTable table = new PdfPTable(7);
            table.setWidthPercentage(100);

            String[] headers = {"Farmer Code", "First Name", "Last Name", "Period Start", "Period End", "Total Liters", "Net Amount"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            // Database connection
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/dairy_cooperatives","root","");
            Statement stmt = con.createStatement();
            String query = "SELECT f.farmer_code, f.first_name, f.last_name, e.period_start, e.period_end, e.total_liters, e.net_amount " +
                           "FROM earnings e JOIN farmers f ON e.owner_id = f.farmer_id WHERE e.owner_type='FARMER'";
            ResultSet rs = stmt.executeQuery(query);

            while(rs.next()){
                table.addCell(rs.getString("farmer_code"));
                table.addCell(rs.getString("first_name"));
                table.addCell(rs.getString("last_name"));
                table.addCell(rs.getDate("period_start").toString());
                table.addCell(rs.getDate("period_end").toString());
                table.addCell(rs.getBigDecimal("total_liters").toString());
                table.addCell(rs.getBigDecimal("net_amount").toString());
            }

            document.add(table);
            document.close();
            con.close();
            System.out.println("PDF generated: " + fileName);

        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}
