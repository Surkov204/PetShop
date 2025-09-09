package question;

import jakarta.servlet.http.HttpSession;
import model.Toy;
import service.ToyServiceAi;
import utils.ChatResponseFormatter;

import java.sql.SQLException;
import java.util.List;

public class RecommendationHandler implements QuestionHandler {

    @Override
    public boolean canHandle(String question) {
        String q = question.toLowerCase();
        
        return q.contains("gợi ý") || q.contains("tư vấn")
            || q.contains("nên chọn") || q.contains("phù hợp");
    }

    @Override
    public String handle(String question, ToyServiceAi toyService) throws SQLException {
      
        List<Toy> toys = toyService.getRandomToys(5);

        if (toys.isEmpty()) {
            return "😢 Hiện chưa có sản phẩm nào để gợi ý. Bạn thử lại sau nhé!";
        }

        return ChatResponseFormatter.formatToyList("GỢI Ý 5 MÓN ĐỒ CHƠI ĐA DẠNG", toys);
    }

    @Override
    public java.util.List<model.Toy> getToys(String question, service.ToyServiceAi toyService) throws Exception {
        return toyService.getRandomToys(10);
    }

    public String handle(String question, ToyServiceAi toyService, HttpSession session) throws Exception {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
