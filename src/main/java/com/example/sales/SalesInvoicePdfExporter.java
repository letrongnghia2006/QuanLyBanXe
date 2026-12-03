package com.example.sales;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.FileOutputStream;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class SalesInvoicePdfExporter {

    // 1. CHUẨN BỊ FONT SẴN ĐỂ TỐI ƯU HIỆU SUẤT KHI XUẤT NHIỀU FILE
    private static BaseFont baseFont;

    static {
        try {
            // Lưu ý: Nếu mang lên server Linux/Mac, hãy đổi đường dẫn này
            baseFont = BaseFont.createFont("c:/windows/fonts/arial.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== LỚP DỮ LIỆU =====
    public static class Item {
        public String productName;
        public int quantity;
        public double price;

        public Item(String productName, int quantity, double price) {
            this.productName = productName;
            this.quantity = quantity;
            this.price = price;
        }
    }

    public static class Customer {
        public String name;
        public String phone;
        public String address;

        public Customer(String name, String phone, String address) {
            this.name = name;
            this.phone = phone;
            this.address = address;
        }
    }

    // ===== HÀM XUẤT PDF CHÍNH =====
    public static void export(String orderCode, Customer customer, List<Item> items, String filePath) throws Exception {

        Document document = new Document(PageSize.A4, 40, 40, 50, 40);

        // 2. SỬ DỤNG TRY-WITH-RESOURCES ĐỂ TỰ ĐỘNG ĐÓNG LUỒNG FILE (CHỐNG LỖI KẸT FILE)
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            PdfWriter.getInstance(document, fos);
            document.open();

            Font titleFont = new Font(baseFont, 20, Font.BOLD);
            Font headerFont = new Font(baseFont, 14, Font.BOLD);
            Font bold = new Font(baseFont, 12, Font.BOLD);
            Font normal = new Font(baseFont, 12);
            Font italic = new Font(baseFont, 11, Font.ITALIC);

            NumberFormat money = NumberFormat.getInstance(new Locale("vi", "VN"));

            // ===== HEADER TÊN CỬA HÀNG =====
            Paragraph shopName = new Paragraph("CỬA HÀNG XE MÁY ABC\n", headerFont);
            shopName.setAlignment(Element.ALIGN_CENTER);

            Paragraph address = new Paragraph("123 Nguyễn Văn Linh - Đà Nẵng | 0123 456 789\n", italic);
            address.setAlignment(Element.ALIGN_CENTER);

            document.add(shopName);
            document.add(address);

            // ===== TITLE =====
            Paragraph title = new Paragraph("\nHÓA ĐƠN BÁN XE\n\n", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            // ===== 3. THÔNG TIN KHÁCH HÀNG =====
            if (customer != null) {
                PdfPTable customerTable = new PdfPTable(2);
                customerTable.setWidthPercentage(100);
                customerTable.setWidths(new float[]{1.5f, 6.5f});

                addCustomerInfoRow(customerTable, "Khách hàng:", customer.name, normal, bold);
                addCustomerInfoRow(customerTable, "Điện thoại:", customer.phone, normal, normal);
                addCustomerInfoRow(customerTable, "Địa chỉ:", customer.address, normal, normal);

                document.add(customerTable);
                document.add(new Paragraph("\n"));
            }

            // ===== THÔNG TIN ĐƠN HÀNG (Mã đơn, Ngày) =====
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new float[]{1, 1});

            PdfPCell left = new PdfPCell(new Phrase("Mã đơn: " + orderCode, bold));
            left.setBorder(Rectangle.NO_BORDER);

            PdfPCell right = new PdfPCell(new Phrase("Ngày: " + LocalDateTime.now().format(formatter), normal));
            right.setBorder(Rectangle.NO_BORDER);
            right.setHorizontalAlignment(Element.ALIGN_RIGHT);

            infoTable.addCell(left);
            infoTable.addCell(right);

            document.add(infoTable);
            document.add(new Paragraph("\n"));

            // ===== BẢNG DANH SÁCH SẢN PHẨM =====
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1, 4, 1, 2, 2});
            table.setSplitLate(false); // Ngăn cắt dòng ngang trang

            addHeader(table, "STT", bold);
            addHeader(table, "Sản phẩm", bold);
            addHeader(table, "SL", bold);
            addHeader(table, "Đơn giá", bold);
            addHeader(table, "Thành tiền", bold);

            double total = 0;
            int index = 1;

            for (Item i : items) {
                double thanhTien = i.quantity * i.price;
                total += thanhTien;

                // 4. Kẻ sọc xen kẽ màu nền cho hàng
                BaseColor rowColor = (index % 2 == 0) ? new BaseColor(245, 245, 245) : BaseColor.WHITE;

                addCell(table, String.valueOf(index++), Element.ALIGN_CENTER, normal, rowColor);
                addCell(table, i.productName, Element.ALIGN_LEFT, normal, rowColor);
                addCell(table, String.valueOf(i.quantity), Element.ALIGN_CENTER, normal, rowColor);
                addCell(table, money.format(i.price) + " đ", Element.ALIGN_RIGHT, normal, rowColor);
                addCell(table, money.format(thanhTien) + " đ", Element.ALIGN_RIGHT, normal, rowColor);
            }

            document.add(table);

            // ===== TỔNG CỘNG =====
            document.add(new Paragraph("\n"));
            PdfPTable totalTable = new PdfPTable(2);
            totalTable.setWidthPercentage(45);
            totalTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.setWidths(new float[]{1, 1.5f});

            PdfPCell lblCell = new PdfPCell(new Phrase("TỔNG CỘNG:", bold));
            lblCell.setBorder(Rectangle.NO_BORDER);
            lblCell.setHorizontalAlignment(Element.ALIGN_LEFT);

            PdfPCell valCell = new PdfPCell(new Phrase(money.format(total) + " đ", new Font(baseFont, 14, Font.BOLD)));
            valCell.setBorder(Rectangle.NO_BORDER);
            valCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

            totalTable.addCell(lblCell);
            totalTable.addCell(valCell);
            document.add(totalTable);

            // ===== GHI CHÚ VÀ CHỮ KÝ =====
            document.add(new Paragraph("\nGhi chú: Cảm ơn quý khách!", italic));
            document.add(new Paragraph("\n\n"));

            PdfPTable sign = new PdfPTable(2);
            sign.setWidthPercentage(100);

            PdfPCell c1 = new PdfPCell(new Phrase("Khách hàng\n(Ký & ghi rõ họ tên)", bold));
            c1.setBorder(Rectangle.NO_BORDER);
            c1.setHorizontalAlignment(Element.ALIGN_CENTER);

            PdfPCell c2 = new PdfPCell(new Phrase("Nhân viên bán hàng\n\n\nNguyễn Văn A", bold));
            c2.setBorder(Rectangle.NO_BORDER);
            c2.setHorizontalAlignment(Element.ALIGN_CENTER);

            sign.addCell(c1);
            sign.addCell(c2);

            document.add(sign);

            // Hoàn tất ghi file
            document.close();

        } catch (Exception e) {
            // Ném lỗi ra ngoài để dễ xử lý (vd: hiển thị thông báo lỗi)
            throw e;
        }
    }

    // ===== CÁC HÀM HỖ TRỢ (HELPER) =====
    private static void addHeader(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new BaseColor(220, 220, 220)); // Xám đậm hơn chút cho Header
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(8);
        table.addCell(cell);
    }

    private static void addCell(PdfPTable table, String text, int align, Font font, BaseColor color) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBackgroundColor(color);
        cell.setPadding(6);
        table.addCell(cell);
    }

    private static void addCustomerInfoRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(3);

        String safeValue = (value != null) ? value : "";
        PdfPCell valueCell = new PdfPCell(new Phrase(safeValue, valueFont));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(3);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }
}