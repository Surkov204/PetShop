package question;

import jakarta.servlet.http.HttpSession;
import service.ToyServiceAi;

public class UnrelatedQuestionHandler implements QuestionHandler {

    @Override
    public boolean canHandle(String question) {
        // Chỉ xử lý khi câu hỏi quá ngắn hoặc không có từ khóa có nghĩa
        String[] words = question.toLowerCase().split("\\s+");
        int meaningfulWords = 0;
        
        for (String word : words) {
            if (word.length() >= 2) {
                meaningfulWords++;
            }
        }
        
        return meaningfulWords < 2; // Chỉ xử lý khi có ít hơn 2 từ có nghĩa
    }

    @Override
    public String handle(String question, ToyServiceAi toyService) throws Exception {
        return "🤖 Xin lỗi bạn, tôi là trợ lý AI chuyên tư vấn đồ chơi cho thú cưng. " +
               "Bạn có thể hỏi tôi về:\n\n" +
               "🐕 **Đồ chơi cho chó**: 'đồ chơi cho chó', 'xương gặm', 'bóng tennis'\n" +
               "🐱 **Đồ chơi cho mèo**: 'đồ chơi cho mèo', 'cần câu mèo', 'chuột đồ chơi'\n" +
               "💰 **Giá cả**: 'đồ chơi rẻ nhất', 'sản phẩm cao cấp'\n" +
               "🆕 **Sản phẩm mới**: 'sản phẩm mới về', 'hàng mới'\n" +
               "🛒 **Đặt hàng**: 'tôi muốn đặt hàng', 'mua sản phẩm'\n\n" +
               "Bạn cần tôi giúp gì về thú cưng nhé? 😊";
    }

    public String handle(String question, ToyServiceAi toyService, HttpSession session) throws Exception {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
