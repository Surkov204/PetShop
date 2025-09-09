package utils;

import model.Toy;
import java.util.List;

public class ChatResponseFormatter {
    public static String formatToyList(String title, List<Toy> toys) {
        if (toys == null || toys.isEmpty()) {
            return "😔 Không tìm thấy sản phẩm nào phù hợp.";
        }
        StringBuilder response = new StringBuilder();
        response.append("<b>").append(title).append("</b><br/>");
        for (Toy toy : toys) {
            response.append("<div style='margin-bottom:12px;'>");
            response.append("<b>").append(toy.getName()).append("</b><br/>");
            response.append("Giá: <b>").append(String.format("%,.0f", toy.getPrice())).append("₫</b><br/>");
            if (toy.getDescription() != null && !toy.getDescription().trim().isEmpty()) {
                response.append("<span style='color:#636e72;'>").append(toy.getDescription()).append("</span><br/>");
            }
            response.append("Kho: ").append(toy.getStockQuantity()).append("<br/>");
            response.append("<button class='chat-add-cart-btn' onclick='addToCartFromChat(")
                .append(toy.getToyId()).append(",").append(toy.getPrice()).append(")'>🛒 Thêm vào giỏ</button> ");
            response.append("<button class='chat-view-btn' data-toy-id='")
                .append(toy.getToyId()).append("'>👁️ Xem chi tiết</button>");
            response.append("</div>");
        }
        return response.toString();
    }
} 