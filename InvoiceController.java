package main.java.controller;

import main.java.database.OrderDAO;
import main.java.model.Order;
import main.java.database.InvoicePrinter;
import java.nio.file.Path;
import java.util.Optional;

// Controller buat urusan invoice: nyari order lalu bikin atau nge-print struk HTML-nya.
public class InvoiceController {
    // DAO yang dipakai buat nyari order di database.
    private final OrderDAO orderDAO = new OrderDAO();

    // Bikin file HTML invoice dari kode order, lalu balikin lokasi filenya.
    public Path generateInvoice(String orderCode) throws Exception {
        // Cari order berdasarkan kode. Optional dipakai karena ordernya bisa aja nggak ada.
        Optional<Order> order = orderDAO.findByCode(orderCode);
        // Kalau order nggak ketemu, lempar error dengan pesan yang jelas.
        if (order.isEmpty()) {
            throw new IllegalArgumentException("Order tidak ditemukan: " + orderCode);
        }
        // Kalau ketemu, minta InvoicePrinter bikin file HTML-nya.
        return InvoicePrinter.createHtml(order.get());
    }

    // Sama seperti di atas, tapi sekalian dibuka buat dicetak.
    public void printInvoice(String orderCode) throws Exception {
        Optional<Order> order = orderDAO.findByCode(orderCode);
        if (order.isEmpty()) {
            throw new IllegalArgumentException("Order tidak ditemukan: " + orderCode);
        }
        // Bikin file HTML lalu buka lewat aplikasi bawaan komputer.
        InvoicePrinter.print(order.get());
    }
}
