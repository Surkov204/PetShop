package question;

import model.Toy;
import service.ToyServiceAi;
import utils.ChatResponseFormatter;
import java.sql.SQLException;
import java.util.List;

public class PuppyToyHandler implements QuestionHandler {

    @Override
    public boolean canHandle(String question) {
        String q = question.toLowerCase();
        if (q.equals("có") || q.equals("không") || q.equals("yes") || q.equals("no")) return false;
        // Chỉ xử lý các câu hỏi đơn giản về chó
        // Không xử lý câu hỏi phức tạp có thêm tiêu chí khác
        if (q.contains("rẻ") || q.contains("đắt") || q.contains("an toàn") || q.contains("có") || q.contains("mà")) {
            System.out.println("[PuppyToyHandler] Rejecting complex question: " + q);
            return false; // Để SmartSearchHandler xử lý
        }
        boolean result = q.contains("chó");
        System.out.println("[PuppyToyHandler] canHandle(" + q + ") = " + result);
        return result;
    }

    @Override
    public String handle(String question, ToyServiceAi toyService) throws SQLException {
        List<Toy> toys = toyService.getRandomDogToys(5);

        if (toys.isEmpty()) {
            return "😢 Hiện chưa có sản phẩm nào để gợi ý. Bạn thử lại sau nhé!";
        }

        return ChatResponseFormatter.formatToyList("GỢI Ý ĐỒ CHƠI CHO CHÓ", toys);
    }

    @Override
    public java.util.List<model.Toy> getToys(String question, service.ToyServiceAi toyService) throws Exception {
        return toyService.getRandomDogToys(10);
    }
}
