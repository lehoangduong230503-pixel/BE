package com.chocolateshop.service.impl;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.chocolateshop.dto.response.DailyOrderCountResponse;
import com.chocolateshop.dto.response.InventoryBatchResponse;
import com.chocolateshop.dto.response.ProductSoldCountResponse;
import com.chocolateshop.dto.response.RevenueReportResponse;
import com.chocolateshop.dto.response.RevenueReportRowResponse;
import com.chocolateshop.entity.Order;
import com.chocolateshop.entity.OrderItem;
import com.chocolateshop.entity.Payment;
import com.chocolateshop.entity.ReturnRefund;
import com.chocolateshop.enums.OrderStatus;
import com.chocolateshop.enums.RefundStatus;
import com.chocolateshop.repository.OrderItemRepository;
import com.chocolateshop.repository.OrderRepository;
import com.chocolateshop.repository.PaymentRepository;
import com.chocolateshop.repository.ReturnRefundRepository;
import com.chocolateshop.service.ReportService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final ReturnRefundRepository returnRefundRepository;
    private final InventoryServiceImpl inventoryService;

    @Override
    public List<DailyOrderCountResponse> getDailyOrderCount(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);
        List<Order> orders = orderRepository.findByDateRange(start, end);
        long count = orders.stream().filter(o -> o.getOrderStatus() != OrderStatus.DA_HUY).count();
        return List.of(DailyOrderCountResponse.builder().date(date).orderCount(count).build());
    }

    @Override
    public List<ProductSoldCountResponse> getProductSoldCount(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);
        List<OrderItem> items = orderItemRepository.findByOrderDateRange(start, end);

        Map<Integer, Long> soldMap = new HashMap<>();
        Map<Integer, String> nameMap = new HashMap<>();
        for (OrderItem item : items) {
            if (item.getOrder().getOrderStatus() != OrderStatus.DA_HUY) {
                soldMap.merge(item.getProduct().getId(), (long) item.getQuantity(), Long::sum);
                nameMap.put(item.getProduct().getId(), item.getProduct().getName());
            }
        }
        return soldMap.entrySet().stream()
                .map(e -> ProductSoldCountResponse.builder()
                        .productId(e.getKey()).productName(nameMap.get(e.getKey())).totalSold(e.getValue()).build())
                .collect(Collectors.toList());
    }

    @Override
    public List<InventoryBatchResponse> getInventoryReport(int month, int year) {
        LocalDateTime from = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime to   = from.plusMonths(1).minusSeconds(1);
        return inventoryService.getAllBatches().stream()
                .filter(b -> {
                    LocalDateTime importDate = b.getImportDate();
                    // Lấy tất cả lô nhập trong tháng hoặc còn tồn kho trong tháng
                    return importDate != null &&
                           ((importDate.isAfter(from) || importDate.isEqual(from)) && importDate.isBefore(to));
                })
                .sorted(Comparator.comparing(InventoryBatchResponse::getExpiryDate,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    @Override
    public RevenueReportResponse getRevenueReport(int month, int year) {
        LocalDate firstDay = LocalDate.of(year, month, 1);
        LocalDate lastDay = firstDay.withDayOfMonth(firstDay.lengthOfMonth());

        List<RevenueReportRowResponse> rows = new ArrayList<>();
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalVat = BigDecimal.ZERO;
        BigDecimal totalCodDebt = BigDecimal.ZERO;

        for (LocalDate day = firstDay; !day.isAfter(lastDay); day = day.plusDays(1)) {
            LocalDateTime start = day.atStartOfDay();
            LocalDateTime end = day.atTime(23, 59, 59);
            List<Order> dayOrders = orderRepository.findByDateRange(start, end)
                    .stream().filter(o -> o.getOrderStatus() != OrderStatus.DA_HUY)
                    .collect(Collectors.toList());

            // Bỏ qua ngày không có đơn nào
            if (dayOrders.isEmpty()) continue;

            BigDecimal revenue = BigDecimal.ZERO;
            BigDecimal vat = BigDecimal.ZERO;

            for (Order order : dayOrders) {
                revenue = revenue.add(order.getTotalAmount());
                vat = vat.add(order.getVatAmount() != null ? order.getVatAmount() : BigDecimal.ZERO);

                // Trừ hoàn tiền
                Optional<ReturnRefund> rr = returnRefundRepository.findByOrderId(order.getId());
                if (rr.isPresent() && rr.get().getRefundStatus() == RefundStatus.DA_HOAN_TIEN) {
                    BigDecimal refundAmt = rr.get().getRefundAmount() != null ? rr.get().getRefundAmount() : BigDecimal.ZERO;
                    revenue = revenue.subtract(refundAmt);
                }
            }

            // Tính COD nợ
            BigDecimal codDebtFinal = BigDecimal.ZERO;
            for (Order order : dayOrders) {
                Optional<Payment> p = paymentRepository.findByOrderId(order.getId());
                if (p.isPresent() && p.get().getPaymentMethod().name().equals("COD")
                        && !Boolean.TRUE.equals(p.get().getCodReceived())) {
                    codDebtFinal = codDebtFinal.add(order.getTotalAmount());
                }
            }

            rows.add(RevenueReportRowResponse.builder()
                    .date(day).revenue(revenue).totalVat(vat).codDebt(codDebtFinal).build());

            totalRevenue = totalRevenue.add(revenue);
            totalVat = totalVat.add(vat);
            totalCodDebt = totalCodDebt.add(codDebtFinal);
        }

        return RevenueReportResponse.builder()
                .month(month).year(year).rows(rows)
                .totalRevenue(totalRevenue).totalVat(totalVat).totalCodDebt(totalCodDebt)
                .build();
    }

    @Override
    public ResponseEntity<byte[]> exportRevenueReportExcel(int month, int year) {
        RevenueReportResponse report = getRevenueReport(month, year);
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Doanh thu T" + month + "-" + year);
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Ngày");
            header.createCell(1).setCellValue("Doanh thu (VNĐ)");
            header.createCell(2).setCellValue("VAT (VNĐ)");
            header.createCell(3).setCellValue("Nợ COD (VNĐ)");

            int rowNum = 1;
            for (RevenueReportRowResponse row : report.getRows()) {
                Row r = sheet.createRow(rowNum++);
                r.createCell(0).setCellValue(row.getDate().toString());
                r.createCell(1).setCellValue(row.getRevenue().doubleValue());
                r.createCell(2).setCellValue(row.getTotalVat().doubleValue());
                r.createCell(3).setCellValue(row.getCodDebt().doubleValue());
            }
            Row total = sheet.createRow(rowNum);
            total.createCell(0).setCellValue("TỔNG");
            total.createCell(1).setCellValue(report.getTotalRevenue().doubleValue());
            total.createCell(2).setCellValue(report.getTotalVat().doubleValue());
            total.createCell(3).setCellValue(report.getTotalCodDebt().doubleValue());

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=doanh-thu-" + month + "-" + year + ".xlsx")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(out.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("Lỗi xuất Excel: " + e.getMessage());
        }
    }

    @Override
    public ResponseEntity<byte[]> exportOrderCountReportExcel(LocalDate date) {
        // Xuất theo tháng — date chỉ dùng để lấy month/year
        int month = date.getMonthValue();
        int year  = date.getYear();
        LocalDate firstDay = LocalDate.of(year, month, 1);
        LocalDate lastDay  = firstDay.withDayOfMonth(firstDay.lengthOfMonth());

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            // ── Sheet 1: Số đơn hàng từng ngày trong tháng ──
            Sheet sheet1 = workbook.createSheet("So don hang thang " + month);

            // Style header
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_ORANGE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row h1 = sheet1.createRow(0);
            String[] cols1 = {"Ngày", "Số đơn hàng", "Đơn hoàn thành", "Đơn bị hủy"};
            for (int k = 0; k < cols1.length; k++) {
                Cell c = h1.createCell(k);
                c.setCellValue(cols1[k]);
                c.setCellStyle(headerStyle);
            }

            int rowNum1 = 1;
            long totalOrders = 0;
            for (LocalDate day = firstDay; !day.isAfter(lastDay); day = day.plusDays(1)) {
                LocalDateTime start = day.atStartOfDay();
                LocalDateTime end   = day.atTime(23, 59, 59);
                List<Order> dayOrders = orderRepository.findByDateRange(start, end);
                long count     = dayOrders.stream().filter(o -> o.getOrderStatus() != OrderStatus.DA_HUY).count();
                long completed = dayOrders.stream().filter(o -> o.getOrderStatus() == OrderStatus.DA_GIAO).count();
                long cancelled = dayOrders.stream().filter(o -> o.getOrderStatus() == OrderStatus.DA_HUY).count();
                totalOrders += count;
                Row row = sheet1.createRow(rowNum1++);
                row.createCell(0).setCellValue(day.toString());
                row.createCell(1).setCellValue(count);
                row.createCell(2).setCellValue(completed);
                row.createCell(3).setCellValue(cancelled);
            }
            // Dòng tổng
            Row totalRow1 = sheet1.createRow(rowNum1);
            Cell tc = totalRow1.createCell(0);
            tc.setCellValue("TỔNG THÁNG " + month + "/" + year);
            tc.setCellStyle(headerStyle);
            totalRow1.createCell(1).setCellValue(totalOrders);

            sheet1.autoSizeColumn(0); sheet1.autoSizeColumn(1);
            sheet1.autoSizeColumn(2); sheet1.autoSizeColumn(3);

            // ── Sheet 2: Số lượng từng sản phẩm bán trong tháng ──
            Sheet sheet2 = workbook.createSheet("San pham ban thang " + month);

            // Gom toàn bộ order items trong tháng
            Map<Integer, Long>   soldMap = new HashMap<>();
            Map<Integer, String> nameMap = new HashMap<>();
            for (LocalDate day = firstDay; !day.isAfter(lastDay); day = day.plusDays(1)) {
                LocalDateTime start = day.atStartOfDay();
                LocalDateTime end   = day.atTime(23, 59, 59);
                List<OrderItem> items = orderItemRepository.findByOrderDateRange(start, end);
                for (OrderItem item : items) {
                    if (item.getOrder().getOrderStatus() != OrderStatus.DA_HUY) {
                        soldMap.merge(item.getProduct().getId(), (long) item.getQuantity(), Long::sum);
                        nameMap.put(item.getProduct().getId(), item.getProduct().getName());
                    }
                }
            }

            Row h2 = sheet2.createRow(0);
            String[] cols2 = {"STT", "Tên sản phẩm", "Số lượng bán trong tháng"};
            for (int k = 0; k < cols2.length; k++) {
                Cell c = h2.createCell(k);
                c.setCellValue(cols2[k]);
                c.setCellStyle(headerStyle);
            }
            int rowNum2 = 1;
            long grandTotal = 0;
            List<Map.Entry<Integer, Long>> sorted = soldMap.entrySet().stream()
                    .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                    .collect(Collectors.toList());
            for (Map.Entry<Integer, Long> e : sorted) {
                Row row = sheet2.createRow(rowNum2);
                row.createCell(0).setCellValue(rowNum2);
                row.createCell(1).setCellValue(nameMap.get(e.getKey()));
                row.createCell(2).setCellValue(e.getValue());
                grandTotal += e.getValue();
                rowNum2++;
            }
            Row totalRow2 = sheet2.createRow(rowNum2);
            Cell tc2 = totalRow2.createCell(0);
            tc2.setCellValue("TỔNG");
            tc2.setCellStyle(headerStyle);
            totalRow2.createCell(2).setCellValue(grandTotal);
            sheet2.autoSizeColumn(0); sheet2.autoSizeColumn(1); sheet2.autoSizeColumn(2);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=bao-cao-so-luong-" + month + "-" + year + ".xlsx")
                    .contentType(MediaType.parseMediaType(
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(out.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("Lỗi xuất Excel: " + e.getMessage());
        }
    }

    @Override
    public ResponseEntity<byte[]> exportInventoryReportExcel(int month, int year) {
        List<InventoryBatchResponse> batches = getInventoryReport(month, year);
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Ton kho " + month + "-" + year);

            // Style header
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_ORANGE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Style cảnh báo hết hạn (đỏ)
            CellStyle warnStyle = workbook.createCellStyle();
            warnStyle.setFillForegroundColor(IndexedColors.ROSE.getIndex());
            warnStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Style bình thường xen kẽ
            CellStyle normalStyle = workbook.createCellStyle();
            normalStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex());
            normalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            String[] cols = {"Mã lô", "Sản phẩm", "Ngày nhập", "Ngày SX", "Hạn sử dụng",
                             "SL nhập", "SL tồn", "Trạng thái", "Sắp hết hạn (<30 ngày)"};
            Row header = sheet.createRow(0);
            for (int k = 0; k < cols.length; k++) {
                Cell c = header.createCell(k);
                c.setCellValue(cols[k]);
                c.setCellStyle(headerStyle);
            }

            int rowNum = 1;
            int totalImport = 0, totalStock = 0, expiringSoonCount = 0;
            for (InventoryBatchResponse b : batches) {
                Row row = sheet.createRow(rowNum++);
                boolean expiringSoon = b.isExpiringSoon();
                if (expiringSoon) expiringSoonCount++;
                totalImport += b.getImportQuantity();
                totalStock  += b.getCurrentQuantity();

                CellStyle rowStyle = expiringSoon ? warnStyle : normalStyle;

                Cell c0 = row.createCell(0); c0.setCellValue(b.getBatchCode()); c0.setCellStyle(rowStyle);
                Cell c1 = row.createCell(1); c1.setCellValue(b.getProductName()); c1.setCellStyle(rowStyle);
                Cell c2 = row.createCell(2); c2.setCellValue(b.getImportDate() != null ? b.getImportDate().toLocalDate().toString() : ""); c2.setCellStyle(rowStyle);
                Cell c3 = row.createCell(3); c3.setCellValue(b.getManufactureDate() != null ? b.getManufactureDate().toLocalDate().toString() : ""); c3.setCellStyle(rowStyle);
                Cell c4 = row.createCell(4); c4.setCellValue(b.getExpiryDate() != null ? b.getExpiryDate().toLocalDate().toString() : ""); c4.setCellStyle(rowStyle);
                Cell c5 = row.createCell(5); c5.setCellValue(b.getImportQuantity()); c5.setCellStyle(rowStyle);
                Cell c6 = row.createCell(6); c6.setCellValue(b.getCurrentQuantity()); c6.setCellStyle(rowStyle);
                Cell c7 = row.createCell(7); c7.setCellValue(b.getStatus()); c7.setCellStyle(rowStyle);
                Cell c8 = row.createCell(8); c8.setCellValue(expiringSoon ? "⚠ CÓ" : "Không"); c8.setCellStyle(rowStyle);
            }

            // Dòng tổng
            Row totalRow = sheet.createRow(rowNum + 1);
            Cell tc0 = totalRow.createCell(0); tc0.setCellValue("TỔNG"); tc0.setCellStyle(headerStyle);
            Cell tc5 = totalRow.createCell(5); tc5.setCellValue(totalImport); tc5.setCellStyle(headerStyle);
            Cell tc6 = totalRow.createCell(6); tc6.setCellValue(totalStock); tc6.setCellStyle(headerStyle);
            Cell tc8 = totalRow.createCell(8); tc8.setCellValue("Sắp hết hạn: " + expiringSoonCount + " lô"); tc8.setCellStyle(headerStyle);

            for (int k = 0; k < cols.length; k++) sheet.autoSizeColumn(k);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=ton-kho-" + month + "-" + year + ".xlsx")
                    .contentType(MediaType.parseMediaType(
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(out.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("Lỗi xuất Excel: " + e.getMessage());
        }
    }
}
