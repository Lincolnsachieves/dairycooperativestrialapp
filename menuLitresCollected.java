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
public class menuLitresCollected {
    public static void generatePDF() {
        String fileName = "MilkDeliveryPickupReport.pdf";
        try {
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, new FileOutputStream(fileName));
            document.open();

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLUE);
            Paragraph title = new Paragraph("Milk Delivery & Pickup Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));

            // Table
            PdfPTable table = new PdfPTable(7);
            table.setWidthPercentage(100);

            String[] headers = {"Pickup Time", "Farmer", "Broker ID", "Liters", "Price/Liter", "Collector", "Total Value"};
            for(String h: headers){
                PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            // DB connection
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/dairy_cooperatives","root","");
            Statement stmt = con.createStatement();
            String query = "SELECT p.pickup_time, CONCAT(f.first_name,' ',f.last_name) AS farmer_name, d.broker_id, p.liters, mp.price_per_liter, " +
                           "CONCAT(e.first_name,' ',e.last_name) AS collector, (p.liters*mp.price_per_liter) AS total_value " +
                           "FROM pickups p " +
                           "JOIN farmers f ON p.farmer_id=f.farmer_id " +
                           "JOIN employees e ON p.employee_id=e.employee_id " +
                           "JOIN milk_prices mp ON p.price_id=mp.price_id " +
                           "JOIN deliveries d ON d.broker_id=p.farmer_id"; // adjust if needed

            ResultSet rs = stmt.executeQuery(query);
            while(rs.next()){
                table.addCell(rs.getTimestamp("pickup_time").toString());
                table.addCell(rs.getString("farmer_name"));
                table.addCell(rs.getString("broker_id"));
                table.addCell(rs.getBigDecimal("liters").toString());
                table.addCell(rs.getBigDecimal("price_per_liter").toString());
                table.addCell(rs.getString("collector"));
                table.addCell(rs.getBigDecimal("total_value").toString());
            }

            document.add(table);
            document.close();
            con.close();
            System.out.println("PDF generated: " + fileName);

        } catch(Exception e){
            e.printStackTrace();
        }
    } 
}
