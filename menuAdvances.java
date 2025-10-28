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
public class menuAdvances {
   public static void generatePDF() {
        String fileName = "AdvancesLoansReport.pdf";
        try{
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, new FileOutputStream(fileName));
            document.open();

            Paragraph title = new Paragraph("Advances & Loans Report",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLUE));
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);

            String[] headers = {"Farmer Code", "First Name", "Last Name", "Amount", "Status"};
            for(String h: headers){
                PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/dairy_cooperatives","root","");
            Statement stmt = con.createStatement();
            String query = "SELECT f.farmer_code, f.first_name, f.last_name, a.amount, a.status " +
                           "FROM advances a JOIN farmers f ON a.farmer_id=f.farmer_id";
            ResultSet rs = stmt.executeQuery(query);
            while(rs.next()){
                table.addCell(rs.getString("farmer_code"));
                table.addCell(rs.getString("first_name"));
                table.addCell(rs.getString("last_name"));
                table.addCell(rs.getBigDecimal("amount").toString());
                table.addCell(rs.getString("status"));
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
