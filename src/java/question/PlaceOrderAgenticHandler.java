package question;

import model.CartItem;
import model.Customer;
import service.ToyServiceAi;
import service.AgenticOrderService;
import utils.ChatResponseFormatter;
import utils.EmailUtils;

import java.sql.SQLException;
import java.util.*;

public class PlaceOrderAgenticHandler implements QuestionHandler {
    private static final Set<String> CONFIRM_KEYWORDS = new HashSet<>(Arrays.asList(
            "có", "ok", "rồi", "đúng", "đặt", "chốt", "yes", "let's go", "go", "đặt luôn", "chuẩn", "xong"
    ));
    private static final Set<String> CANCEL_KEYWORDS = new HashSet<>(Arrays.asList(
            "không", "chưa", "để sau", "no", "not now", "từ chối", "bỏ qua"
    ));

    @Override
    public boolean canHandle(String question) {
        String q = question.trim().toLowerCase();
        // Nếu là câu trả lời ngắn 'có' hoặc 'không' thì luôn canHandle (ưu tiên agentic flow)
        if (q.equals("có") || q.equals("không")) return true;
        return q.contains("đặt") || q.contains("mua") || q.contains("thanh toán") || q.contains("chốt");
    }

    @Override
    public String handle(String question, ToyServiceAi toyService) throws Exception {
        String q = question.trim().toLowerCase();
        if (q.equals("không")) {
            return "👍 Không sao! Bạn có thể tiếp tục mua sắm hoặc hỏi mình bất cứ lúc nào.";
        }
        if (q.equals("có")) {
            return "🛒 Để đặt hàng, bạn hãy vào giỏ hàng và nhấn 'Đặt hàng', hoặc nói rõ sản phẩm bạn muốn mua nhé!";
        }
        
        // Kiểm tra các từ khóa đặt hàng
        if (q.contains("đặt hàng") || q.contains("muốn đặt") || q.contains("đặt") || 
            q.contains("mua") || q.contains("chốt") || q.contains("thanh toán")) {
            
            return "🛒 Tôi thấy bạn muốn đặt hàng! Để đặt hàng, bạn có thể:\n\n" +
                   "1️⃣ **Sử dụng giỏ hàng**: Nhấn vào nút '🛒 Thêm vào giỏ' bên cạnh sản phẩm\n" +
                   "2️⃣ **Xem giỏ hàng**: Nhấn vào biểu tượng giỏ hàng ở góc trên bên phải\n" +
                   "3️⃣ **Thanh toán**: Vào giỏ hàng và nhấn 'Đặt hàng'\n\n" +
                   "💡 **Gợi ý**: Bạn có thể hỏi tôi về sản phẩm trước khi đặt hàng, ví dụ:\n" +
                   "• 'Đồ chơi rẻ nhất'\n" +
                   "• 'Sản phẩm mới về'\n" +
                   "• 'Đồ chơi cho chó con'";
        }
        
        return "🛒 Bạn có muốn đặt hàng không? Hãy cho tôi biết bạn muốn mua sản phẩm gì nhé!";
    }
} 