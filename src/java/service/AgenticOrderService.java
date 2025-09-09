package service;

import model.CartItem;
import model.Customer;
import utils.EmailUtils;

import jakarta.servlet.http.HttpSession;
import java.sql.SQLException;
import java.util.*;

public class AgenticOrderService {
    private static final Set<String> CONFIRM_KEYWORDS = new HashSet<>(Arrays.asList(
            "có", "ok", "rồi", "đúng", "đặt", "chốt", "yes", "let's go", "go", "đặt luôn", "chuẩn", "xong"
    ));
    private static final Set<String> CANCEL_KEYWORDS = new HashSet<>(Arrays.asList(
            "không", "chưa", "để sau", "no", "not now", "từ chối", "bỏ qua"
    ));
    private static final List<String> PAYMENT_METHODS = Arrays.asList("Tiền mặt", "Chuyển khoản", "Momo");

    public static String processAgenticOrder(String question, HttpSession session) {
        if (session == null) {
            return "⚠️ Không thể lấy thông tin phiên làm việc. Vui lòng thử lại.";
        }

        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            session.removeAttribute("agentic_order_step");
            return "🛒 Giỏ hàng của bạn đang trống. Hãy thêm sản phẩm trước khi đặt hàng!";
        }

        String agenticStep = (String) session.getAttribute("agentic_order_step");
        Boolean agenticPrompt = (Boolean) session.getAttribute("agentic_order_prompt_flag");
        System.out.println("DEBUG: AgenticOrderService - agentic_order_step: " + agenticStep);
        System.out.println("[LOG] --- AgenticOrderService: BẮT ĐẦU ---");
        System.out.println("[LOG] agentic_order_step: " + agenticStep);
        System.out.println("[LOG] agentic_order_prompt_flag: " + agenticPrompt);
        System.out.println("[LOG] cart: " + (cart != null ? cart.keySet() : "null"));
        System.out.println("[LOG] selectedItems (session): " + session.getAttribute("selectedItems"));
        System.out.println("[LOG] agentic_selected_items: " + session.getAttribute("agentic_selected_items"));
        if (agenticStep == null) {
            if (agenticPrompt != null && agenticPrompt) {
                // Bắt đầu flow đặt hàng mới - RESET trạng thái chọn sản phẩm
                session.setAttribute("agentic_order_step", "select_items");
                session.removeAttribute("agentic_order_prompt_flag");
                Set<Integer> selectedItems = new HashSet<>();
                session.setAttribute("agentic_selected_items", selectedItems);
                return renderSelectItems(cart, null, session);
            } else {
                return "🛒 Giỏ hàng của bạn vẫn còn sản phẩm. Nếu muốn đặt hàng tiếp, hãy bấm 'Đặt hàng' từ chatbox!";
            }
        }

        String q = question.trim().toLowerCase();
        
        // Bước 1: Xác nhận đặt hàng
        if ("awaiting_confirm".equals(agenticStep)) {
            System.out.println("[LOG] [awaiting_confirm] question: '" + question + "'");
            if (isConfirm(q)) {
                // Đọc danh sách sản phẩm được chọn từ session
                String selectedItemsJson = (String) session.getAttribute("selectedItems");
                Set<Integer> selectedItems = new HashSet<>();
                
                if (selectedItemsJson != null) {
                    try {
                        // Parse JSON array từ selectedItems
                        com.google.gson.JsonArray jsonArray = com.google.gson.JsonParser.parseString(selectedItemsJson).getAsJsonArray();
                        for (int i = 0; i < jsonArray.size(); i++) {
                            selectedItems.add(jsonArray.get(i).getAsInt());
                        }
                    } catch (Exception e) {
                        // Fallback: chọn tất cả sản phẩm
                        selectedItems = new HashSet<>(cart.keySet());
                    }
                } else {
                    // Fallback: chọn tất cả sản phẩm
                    selectedItems = new HashSet<>(cart.keySet());
                }
                
                session.setAttribute("agentic_order_step", "select_items");
                session.setAttribute("agentic_selected_items", selectedItems);
                session.removeAttribute("selectedItems"); // Xóa sau khi sử dụng
                return renderSelectItems(cart, null, session);
            } else if (isCancel(q)) {
                session.removeAttribute("agentic_order_step");
                session.removeAttribute("selectedItems");
                return "👍 Không sao! Bạn có thể tiếp tục mua sắm hoặc hỏi mình bất cứ lúc nào.";
            } else {
                return "🤖 Bạn có muốn đặt hàng không?<br/>" +
                       "<div style='margin: 10px 0;'>" +
                       "<strong>Vui lòng chọn một trong các tùy chọn sau:</strong>" +
                       "<div class='chat-action-buttons'>" +
                       "<button class='chat-action-btn primary' data-action='confirm'>✅ Có, đặt hàng</button>" +
                       "<button class='chat-action-btn secondary' data-action='cancel'>❌ Không, để sau</button>" +
                       "</div>" +
                       "</div>";
            }
        }

        // Bước 2: Chọn sản phẩm
        if ("select_items".equals(agenticStep)) {
            System.out.println("[LOG] [select_items] question: '" + question + "'");
            // Chỉ lấy selectedItemsJson ở bước này
            String selectedItemsJson = (String) session.getAttribute("selectedItems");
            Set<Integer> selected = (Set<Integer>) session.getAttribute("agentic_selected_items");
            // Nếu có selectedItems từ request, LUÔN cập nhật (kể cả mảng rỗng)
            if (selectedItemsJson != null) {
                selected = new HashSet<>();
                try {
                    com.google.gson.JsonArray jsonArray = com.google.gson.JsonParser.parseString(selectedItemsJson).getAsJsonArray();
                    for (int i = 0; i < jsonArray.size(); i++) {
                        selected.add(jsonArray.get(i).getAsInt());
                    }
                } catch (Exception e) {
                    // Nếu parse lỗi, để selected = rỗng
                    selected = new HashSet<>();
                }
                // Luôn cập nhật lại agentic_selected_items
                session.setAttribute("agentic_selected_items", selected);
                session.removeAttribute("selectedItems");
            }
            
            if (isConfirm(q)) {
                // Kiểm tra nếu không có sản phẩm nào được chọn
                if (selected == null || selected.isEmpty()) {
                    return "❗ Bạn chưa chọn sản phẩm nào. Vui lòng chọn ít nhất 1 sản phẩm.";
                }
                session.setAttribute("agentic_order_step", "confirm_address");
                session.removeAttribute("selectedItems"); // XÓA selectedItems sau khi qua bước này
                Customer customer = (Customer) session.getAttribute("currentUser");
                String address = customer != null ? customer.getAddressCustomer() : "";
                return "🏠 Địa chỉ giao hàng hiện tại: <b>" + address + "</b><br/>" +
                       "<div style='margin: 10px 0;'>" +
                       "<strong>Bạn muốn giao đến địa chỉ này không?</strong>" +
                       "<div class='chat-action-buttons'>" +
                       "<button class='chat-action-btn primary' data-action='confirm'>✅ Có, dùng địa chỉ này</button>" +
                       "<button class='chat-action-btn secondary' data-action='cancel'>❌ Không, nhập địa chỉ mới</button>" +
                       "</div>" +
                       "</div>";
            } else if (q.equals("select_all") || q.contains("chọn tất cả")) {
                // Xử lý nút "Chọn tất cả"
                selected = new HashSet<>(cart.keySet());
                session.setAttribute("agentic_selected_items", selected);
                return renderSelectItems(cart, "✅ Đã chọn tất cả sản phẩm!", session);
            } else {
                String msg = updateSelectedItems(q, cart, selected);
                return renderSelectItems(cart, msg, session);
            }
        }

        // Bước 3: Xác nhận địa chỉ
        if ("confirm_address".equals(agenticStep)) {
            System.out.println("[LOG] [confirm_address] question: '" + question + "'");
            String norm = null;
            try {
                norm = java.text.Normalizer.normalize(question, java.text.Normalizer.Form.NFC).toLowerCase().trim();
            } catch (Exception e) { norm = question; }
            System.out.println("DEBUG: [confirm_address] norm: '" + norm + "'");
            Set<Integer> selected = (Set<Integer>) session.getAttribute("agentic_selected_items");
            System.out.println("DEBUG: [confirm_address] selected: " + selected);
            System.out.println("DEBUG: [confirm_address] agentic_order_step: " + session.getAttribute("agentic_order_step"));
            System.out.println("DEBUG: [confirm_address] agentic_order_address: " + session.getAttribute("agentic_order_address"));
            System.out.println("DEBUG: [confirm_address] agentic_order_payment: " + session.getAttribute("agentic_order_payment"));
            Customer customer = (Customer) session.getAttribute("currentUser");
            if (isConfirm(q)) {
                session.setAttribute("agentic_order_address", customer != null ? customer.getAddressCustomer() : "");
                session.setAttribute("agentic_order_step", "choose_payment");
                return renderPaymentMethods();
            } else if (isCancel(q) && session.getAttribute("awaiting_new_address") == null) {
                // Nếu nhấn "Không" ở prompt xác nhận địa chỉ, chuyển sang form nhập địa chỉ mới
                session.setAttribute("awaiting_new_address", true);
                return "🏠 Vui lòng nhập địa chỉ giao hàng mới:<br/>" +
                       "<div style='margin: 10px 0;'>" +
                       "<input type='text' id='new_address' placeholder='Nhập địa chỉ giao hàng' style='width: 100%; padding: 8px; border: 1px solid #ddd; border-radius: 4px; margin-bottom: 10px;'>" +
                       "<div class='chat-action-buttons'>" +
                       "<button class='chat-action-btn primary' onclick='submitNewAddress()'>✅ Xác nhận địa chỉ</button>" +
                       "<button class='chat-action-btn secondary' data-action='cancel'>❌ Hủy</button>" +
                       "</div>" +
                       "</div>";
            } else if (isCancel(q) && session.getAttribute("awaiting_new_address") != null) {
                // Nếu đang ở form nhập địa chỉ mới và nhấn "Hủy", dùng lại địa chỉ cũ và tiếp tục flow
                session.setAttribute("agentic_order_address", customer != null ? customer.getAddressCustomer() : "");
                session.setAttribute("agentic_order_step", "choose_payment");
                session.removeAttribute("awaiting_new_address");
                return renderPaymentMethods();
            } else if (session.getAttribute("awaiting_new_address") != null) {
                // Chỉ cho phép nhập địa chỉ mới khi đã vào nhánh nhập địa chỉ mới
                String newAddress = question.trim();
                if (!newAddress.isEmpty()) {
                    if (customer != null) {
                        customer.setAddressCustomer(newAddress);
                        // TODO: Cập nhật địa chỉ vào database
                        session.setAttribute("currentUser", customer);
                    }
                    session.setAttribute("agentic_order_address", newAddress);
                    session.setAttribute("agentic_order_step", "choose_payment");
                    session.removeAttribute("awaiting_new_address");
                    return renderPaymentMethods();
                } else {
                    return "🏠 Vui lòng nhập địa chỉ giao hàng mới:<br/>" +
                           "<div style='margin: 10px 0;'>" +
                           "<input type='text' id='new_address' placeholder='Nhập địa chỉ giao hàng' style='width: 100%; padding: 8px; border: 1px solid #ddd; border-radius: 4px; margin-bottom: 10px;'>" +
                           "<div class='chat-action-buttons'>" +
                           "<button class='chat-action-btn primary' onclick='submitNewAddress()'>✅ Xác nhận địa chỉ</button>" +
                           "<button class='chat-action-btn secondary' data-action='cancel'>❌ Hủy</button>" +
                           "</div>" +
                           "</div>";
                }
            } else {
                // Nếu không phải xác nhận, không phải hủy, không phải đang nhập địa chỉ mới
                // => Nhắc lại prompt xác nhận địa chỉ
                return "🏠 Địa chỉ giao hàng hiện tại: <b>" + (customer != null ? customer.getAddressCustomer() : "") + "</b><br/>"
                    + "<div style='margin: 10px 0;'>"
                    + "<strong>Bạn muốn giao đến địa chỉ này không?</strong>"
                    + "<div class='chat-action-buttons'>"
                    + "<button class='chat-action-btn primary' data-action='confirm'>✅ Có, dùng địa chỉ này</button>"
                    + "<button class='chat-action-btn secondary' data-action='cancel'>❌ Không, nhập địa chỉ mới</button>"
                    + "</div>"
                    + "</div>";
            }
        }

        // Bước 4: Chọn phương thức thanh toán
        if ("choose_payment".equals(agenticStep)) {
            System.out.println("[LOG] [choose_payment] question: '" + question + "'");
            String method = matchPaymentMethod(q);
            if (method != null) {
                session.setAttribute("agentic_order_payment", method);
                session.setAttribute("agentic_order_step", "final_confirm");
                return renderFinalConfirm(cart, session);
            } else {
                return renderPaymentMethods();
            }
        }

        // Bước 5: Xác nhận cuối cùng
        if ("final_confirm".equals(agenticStep)) {
            System.out.println("[LOG] [final_confirm] question: '" + question + "'");
            String norm = null;
            try {
                norm = java.text.Normalizer.normalize(question, java.text.Normalizer.Form.NFC).toLowerCase().trim();
            } catch (Exception e) { norm = question; }
            System.out.println("DEBUG: [final_confirm] norm: '" + norm + "'");
            Set<Integer> selected = (Set<Integer>) session.getAttribute("agentic_selected_items");
            System.out.println("DEBUG: [final_confirm] selected: " + selected);
            System.out.println("DEBUG: [final_confirm] agentic_order_step: " + session.getAttribute("agentic_order_step"));
            System.out.println("DEBUG: [final_confirm] agentic_order_address: " + session.getAttribute("agentic_order_address"));
            System.out.println("DEBUG: [final_confirm] agentic_order_payment: " + session.getAttribute("agentic_order_payment"));
            if (isConfirm(q)) {
                Customer customer = (Customer) session.getAttribute("currentUser");
                String address = (String) session.getAttribute("agentic_order_address");
                String payment = (String) session.getAttribute("agentic_order_payment");
                Map<Integer, CartItem> selectedCart = filterCart(cart, selected);
                System.out.println("DEBUG: [final_confirm] selectedCart size: " + selectedCart.size());
                boolean orderSuccess = placeOrderAndSendMail(session, customer, selectedCart, address, payment);
                System.out.println("DEBUG: [final_confirm] orderSuccess: " + orderSuccess);
                if (orderSuccess) {
                    // Xóa các sản phẩm đã đặt khỏi giỏ hàng
                    if (cart != null && selected != null) {
                        for (Integer id : selected) {
                            cart.remove(id);
                        }
                        session.setAttribute("cart", cart);
                    }
                    // XÓA TOÀN BỘ BIẾN LIÊN QUAN ĐẾN FLOW AGENTIC ORDER
                    session.removeAttribute("agentic_order_step");
                    session.removeAttribute("agentic_selected_items");
                    session.removeAttribute("agentic_order_address");
                    session.removeAttribute("agentic_order_payment");
                    session.removeAttribute("selectedItems");
                    session.removeAttribute("awaiting_new_address");
                    System.out.println("DEBUG: [final_confirm] after order - agentic_order_step: " + session.getAttribute("agentic_order_step"));
                    return "🎉 Đặt hàng thành công! Đã gửi xác nhận về email của bạn. Cảm ơn bạn đã mua sắm tại Pet Toy Shop!";
                } else {
                    return "❌ Có lỗi khi đặt hàng. Vui lòng thử lại hoặc liên hệ hỗ trợ.";
                }
            } else if (isCancel(q)) {
                session.removeAttribute("agentic_order_step");
                session.removeAttribute("agentic_selected_items");
                session.removeAttribute("agentic_order_address");
                session.removeAttribute("agentic_order_payment");
                System.out.println("DEBUG: [final_confirm] CANCEL - agentic_order_step: " + session.getAttribute("agentic_order_step"));
                return "👍 Đã hủy đặt hàng. Bạn có thể tiếp tục mua sắm hoặc hỏi mình bất cứ lúc nào.";
            } else {
                // Hiển thị QR nếu là chuyển khoản
                String payment = (String) session.getAttribute("agentic_order_payment");
                StringBuilder sb = new StringBuilder();
                if ("Chuyển khoản".equalsIgnoreCase(payment)) {
                    Set<Integer> selected2 = (Set<Integer>) session.getAttribute("agentic_selected_items");
                    Map<Integer, CartItem> selectedCart = filterCart(cart, selected2);
                    double totalAmount = 0;
                    for (CartItem item : selectedCart.values()) {
                        totalAmount += item.getQuantity() * item.getToy().getPrice();
                    }
                    Customer customer = (Customer) session.getAttribute("currentUser");
                    String addInfo = customer != null ? (customer.getPhone() != null ? customer.getPhone() : customer.getName()) : "PETTOY";
                    sb.append(renderBankTransferQR(totalAmount, addInfo));
                }
                sb.append(renderFinalConfirm(cart, session));
                return sb.toString();
            }
        }

        return "🤖 Mình chưa hiểu ý bạn lắm, bạn có thể nói rõ hơn không?";
    }

    private static boolean isConfirm(String q) {
        try {
            String norm = java.text.Normalizer.normalize(q, java.text.Normalizer.Form.NFC).toLowerCase().trim();
            System.out.println("DEBUG: isConfirm - q: '" + q + "', norm: '" + norm + "'");
            for (String k : CONFIRM_KEYWORDS) {
                if (norm.contains(k)) return true;
            }
        } catch (Exception e) {
            System.out.println("DEBUG: isConfirm - Exception: " + e.getMessage());
        }
        return false;
    }

    private static boolean isCancel(String q) {
        try {
            String norm = java.text.Normalizer.normalize(q, java.text.Normalizer.Form.NFC).toLowerCase().trim();
            System.out.println("DEBUG: isCancel - q: '" + q + "', norm: '" + norm + "'");
            for (String k : CANCEL_KEYWORDS) {
                if (norm.contains(k)) return true;
            }
        } catch (Exception e) {
            System.out.println("DEBUG: isCancel - Exception: " + e.getMessage());
        }
        return false;
    }

    private static String renderOrderPrompt(Map<Integer, CartItem> cart) {
        StringBuilder sb = new StringBuilder();
        sb.append("🛒 Tôi thấy bạn vừa thêm một số sản phẩm vào giỏ hàng:<br/>");
        sb.append("<div style='max-height: 200px; overflow-y: auto; margin: 10px 0;'>");
        
        int index = 1;
        for (Map.Entry<Integer, CartItem> entry : cart.entrySet()) {
            CartItem item = entry.getValue();
            double itemTotal = item.getQuantity() * item.getToy().getPrice();
            
            sb.append("<div style='display: flex; align-items: center; padding: 8px; border-bottom: 1px solid #eee;'>");
            sb.append("<input type='checkbox' id='item_").append(entry.getKey()).append("' checked style='margin-right: 10px;'>");
            sb.append("<label for='item_").append(entry.getKey()).append("' style='flex: 1;'>");
            sb.append("<strong>").append(item.getToy().getName()).append("</strong><br/>");
            sb.append("<small>Số lượng: ").append(item.getQuantity()).append(" x ").append(String.format("%,.0f", item.getToy().getPrice())).append("₫ = ").append(String.format("%,.0f", itemTotal)).append("₫</small>");
            sb.append("</label>");
            sb.append("</div>");
            index++;
        }
        sb.append("</div>");
        
        sb.append("<div style='margin: 10px 0;'>");
        sb.append("<strong>🤖 Bạn có muốn đặt hàng không?</strong>");
        sb.append("<div class='chat-action-buttons'>");
        sb.append("<button class='chat-action-btn primary' data-action='confirm'>✅ Có, đặt hàng</button>");
        sb.append("<button class='chat-action-btn secondary' data-action='cancel'>❌ Không, để sau</button>");
        sb.append("</div>");
        sb.append("</div>");
        
        return sb.toString();
    }

    private static String renderSelectItems(Map<Integer, CartItem> cart, String msg, HttpSession session) {
        StringBuilder sb = new StringBuilder();
        sb.append("<b>Chọn sản phẩm muốn đặt:</b><br/>");
        if (msg != null) sb.append("<i>" + msg + "</i><br/>");
        Set<Integer> selected = (Set<Integer>) session.getAttribute("agentic_selected_items");
        
        sb.append("<div style='max-height: 200px; overflow-y: auto; margin: 10px 0;'>");
        int i = 1;
        for (Map.Entry<Integer, CartItem> entry : cart.entrySet()) {
            // Sửa logic: chỉ tick nếu sản phẩm thực sự được chọn (không phải null hoặc rỗng)
            boolean isSelected = selected != null && selected.contains(entry.getKey());
            CartItem item = entry.getValue();
            double itemTotal = item.getQuantity() * item.getToy().getPrice();
            
            sb.append("<div style='display: flex; align-items: center; padding: 8px; border-bottom: 1px solid #eee;'>");
            sb.append("<input type='checkbox' id='select_item_").append(entry.getKey()).append("' ").append(isSelected ? "checked" : "").append(" style='margin-right: 10px;'>");
            sb.append("<label for='select_item_").append(entry.getKey()).append("' style='flex: 1;'>");
            sb.append("<strong>").append(item.getToy().getName()).append("</strong><br/>");
            sb.append("<small>Số lượng: ").append(item.getQuantity()).append(" x ").append(String.format("%,.0f", item.getToy().getPrice())).append("₫ = ").append(String.format("%,.0f", itemTotal)).append("₫</small>");
            sb.append("</label>");
            sb.append("</div>");
            i++;
        }
        sb.append("</div>");
        
        sb.append("<div class='chat-action-buttons'>");
        sb.append("<button class='chat-action-btn primary' data-action='continue'>✅ Tiếp tục</button>");
        sb.append("<button class='chat-action-btn secondary' data-action='select_all'>📦 Chọn tất cả</button>");
        sb.append("<button class='chat-action-btn secondary' data-action='cancel'>❌ Hủy</button>");
        sb.append("</div>");
        return sb.toString();
    }

    private static String updateSelectedItems(String q, Map<Integer, CartItem> cart, Set<Integer> selected) {
        if (selected == null) return "";
        try {
            int idx = Integer.parseInt(q);
            if (idx >= 1 && idx <= cart.size()) {
                int i = 1;
                for (Integer key : cart.keySet()) {
                    if (i == idx) {
                        selected.remove(key);
                        return "Đã bỏ chọn sản phẩm: " + cart.get(key).getToy().getName();
                    }
                    i++;
                }
            }
        } catch (NumberFormatException ignore) {}
        
        for (Map.Entry<Integer, CartItem> entry : cart.entrySet()) {
            if (entry.getValue().getToy().getName().toLowerCase().contains(q)) {
                selected.remove(entry.getKey());
                return "Đã bỏ chọn sản phẩm: " + entry.getValue().getToy().getName();
            }
        }
        return "Không nhận diện được sản phẩm cần bỏ chọn.";
    }

    private static String renderCartList(Map<Integer, CartItem> cart, Set<Integer> selected) {
        StringBuilder sb = new StringBuilder();
        sb.append("<ul>");
        for (Map.Entry<Integer, CartItem> entry : cart.entrySet()) {
            if (selected == null || selected.contains(entry.getKey())) {
                sb.append("<li>")
                  .append(entry.getValue().getToy().getName())
                  .append(" - Số lượng: ")
                  .append(entry.getValue().getQuantity())
                  .append(" - Giá: ")
                  .append(String.format("%,.0f", entry.getValue().getToy().getPrice()))
                  .append("₫</li>");
            }
        }
        sb.append("</ul>");
        return sb.toString();
    }

    private static String renderPaymentMethods() {
        StringBuilder sb = new StringBuilder();
        sb.append("💳 Vui lòng chọn phương thức thanh toán:<br/>");
        sb.append("<div class='chat-action-buttons'>");
        for (String method : PAYMENT_METHODS) {
            sb.append("<button class='payment-method-btn' data-method='").append(method).append("'>")
              .append(method).append("</button>");
        }
        sb.append("</div>");
        return sb.toString();
    }

    private static String matchPaymentMethod(String q) {
        for (String method : PAYMENT_METHODS) {
            if (q.contains(method.toLowerCase()) || q.equalsIgnoreCase(method)) return method;
        }
        if (q.contains("momo")) return "Momo";
        if (q.contains("chuyển khoản") || q.contains("bank")) return "Chuyển khoản";
        if (q.contains("tiền mặt") || q.contains("cash")) return "Tiền mặt";
        return null;
    }

    private static String renderFinalConfirm(Map<Integer, CartItem> cart, HttpSession session) {
        Set<Integer> selected = (Set<Integer>) session.getAttribute("agentic_selected_items");
        String address = (String) session.getAttribute("agentic_order_address");
        String payment = (String) session.getAttribute("agentic_order_payment");
        StringBuilder sb = new StringBuilder();
        sb.append("<b>Vui lòng xác nhận lại thông tin đơn hàng:</b><br/>");
        sb.append(renderCartList(cart, selected));
        sb.append("Địa chỉ giao hàng: <b>").append(address).append("</b><br/>");
        sb.append("Phương thức thanh toán: <b>").append(payment).append("</b><br/>");
        // Nếu là chuyển khoản, chèn luôn QR và hướng dẫn
        if ("Chuyển khoản".equalsIgnoreCase(payment)) {
            Map<Integer, CartItem> selectedCart = filterCart(cart, selected);
            double totalAmount = 0;
            for (CartItem item : selectedCart.values()) {
                totalAmount += item.getQuantity() * item.getToy().getPrice();
            }
            Customer customer = (Customer) session.getAttribute("currentUser");
            String addInfo = customer != null ? (customer.getPhone() != null ? customer.getPhone() : customer.getName()) : "PETTOY";
            sb.append(renderBankTransferQR(totalAmount, addInfo));
            sb.append("<div style='color:#1976d2; margin-bottom:8px;'><b>Sau khi chuyển khoản, hãy bấm nút dưới đây để xác nhận.</b></div>");
            sb.append("<div class='chat-action-buttons'>" +
                "<button class='chat-action-btn primary' data-action='confirm'>✅ Tôi đã chuyển khoản, xác nhận đặt hàng</button>" +
                "<button class='chat-action-btn secondary' data-action='cancel'>❌ Hủy</button>" +
                "</div>");
        } else {
            sb.append("<div class='chat-action-buttons'>" +
                "<button class='chat-action-btn primary' data-action='confirm'>✅ Xác nhận đặt hàng</button>" +
                "<button class='chat-action-btn secondary' data-action='cancel'>❌ Hủy</button>" +
                "</div>");
        }
        return sb.toString();
    }

    private static String renderBankTransferQR(double totalAmount, String addInfo) {
        String qrUrl = "https://img.vietqr.io/image/VietinBank-0916134642-compact.png"
            + "?amount=" + ((int) totalAmount)
            + "&addInfo=" + addInfo;
        return "<div style='margin:16px 0;'>"
            + "<b>💸 Thông tin chuyển khoản:</b><br/>"
            + "Ngân hàng: <b>VietinBank</b><br/>"
            + "Số tài khoản: <b>0916134642</b><br/>"
            + "Chủ tài khoản: <b>LÊ VĨNH TIẾN</b><br/>"
            + "Nội dung: <b>" + addInfo + "</b><br/>"
            + "<br/><b>Quét mã QR để chuyển khoản nhanh:</b><br/>"
            + "<img src='" + qrUrl + "' alt='QR chuyển khoản' style='max-width:220px; margin:10px 0; border:1px solid #eee; border-radius:8px;'/>"
            + "</div>";
    }

    private static Map<Integer, CartItem> filterCart(Map<Integer, CartItem> cart, Set<Integer> selected) {
        if (selected == null) return cart;
        Map<Integer, CartItem> filtered = new LinkedHashMap<>();
        for (Integer id : selected) {
            if (cart.containsKey(id)) filtered.put(id, cart.get(id));
        }
        return filtered;
    }

    private static boolean placeOrderAndSendMail(HttpSession session, Customer customer, Map<Integer, CartItem> cart, String address, String paymentMethod) {
        try {
            // Lấy danh sách sản phẩm được chọn từ session
            Set<Integer> selected = (Set<Integer>) session.getAttribute("agentic_selected_items");
            Map<Integer, CartItem> selectedCart = filterCart(cart, selected);
            
            // Kiểm tra nếu không có sản phẩm nào được chọn
            if (selectedCart.isEmpty()) {
                return false;
            }
            
            // Thực hiện đặt hàng trực tiếp với selectedCart
            return performDirectOrder(customer, selectedCart, address, paymentMethod);
            
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private static boolean performDirectOrder(Customer customer, Map<Integer, CartItem> cart, String address, String paymentMethod) {
        try {
            // Debug: Log số lượng sản phẩm được chọn
            System.out.println("DEBUG: performDirectOrder - Số sản phẩm trong cart: " + cart.size());
            for (Map.Entry<Integer, CartItem> entry : cart.entrySet()) {
                System.out.println("DEBUG: Sản phẩm " + entry.getKey() + ": " + entry.getValue().getToy().getName());
            }
            
            // Thực hiện đặt hàng trực tiếp như trong OrderServlet
            com.google.gson.JsonArray itemsJson = new com.google.gson.JsonArray();
            for (CartItem item : cart.values()) {
                com.google.gson.JsonObject obj = new com.google.gson.JsonObject();
                obj.addProperty("toy_id", item.getToy().getToyId());
                obj.addProperty("quantity", item.getQuantity());
                obj.addProperty("unit_price", item.getToy().getPrice());
                itemsJson.add(obj);
            }

            try (java.sql.Connection conn = utils.DBConnection.getConnection()) {
                java.sql.CallableStatement cs = conn.prepareCall("{call AddOrder(?, ?, ?, ?)}");
                cs.setInt(1, customer.getCustomerId());
                cs.setInt(2, 1); // adminId mặc định
                cs.setString(3, paymentMethod);
                cs.setString(4, itemsJson.toString());

                boolean hasResult = cs.execute();
                int orderId = -1;

                if (hasResult) {
                    try (java.sql.ResultSet rs = cs.getResultSet()) {
                        if (rs.next()) {
                            orderId = rs.getInt("order_id");
                        }
                    }
                }

                if (orderId > 0) {
                    // Nếu là chuyển khoản thì xác nhận thanh toán luôn
                    if ("Chuyển khoản".equalsIgnoreCase(paymentMethod)) {
                        try (java.sql.CallableStatement cs2 = conn.prepareCall("{call ConfirmAndPayOrder(?, ?, ?)}")) {
                            cs2.setInt(1, orderId);
                            cs2.setString(2, "Đã thanh toán");
                            cs2.setTimestamp(3, new java.sql.Timestamp(System.currentTimeMillis()));
                            cs2.execute();
                        }
                    }
                    // Gửi email xác nhận
                    utils.EmailUtils.sendOrderConfirmation(customer.getEmail(), orderId);
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
} 