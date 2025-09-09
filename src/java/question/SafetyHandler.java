package question;

import jakarta.servlet.http.HttpSession;
import model.Toy;
import service.ToyServiceAi;
import utils.ChatResponseFormatter;
import java.sql.SQLException;
import java.util.List;

public class SafetyHandler implements QuestionHandler {

    @Override
    public boolean canHandle(String question) {
        String q = question.toLowerCase();
        // Chỉ xử lý các câu hỏi đơn giản về an toàn
        // Không xử lý câu hỏi phức tạp có thêm tiêu chí khác
        if (q.contains("cho chó") || q.contains("cho mèo") || q.contains("có") || q.contains("mà")) {
            return false; // Để SmartSearchHandler xử lý
        }
        return q.contains("an toàn");
    }

    @Override
    public String handle(String question, ToyServiceAi toyService) throws SQLException {
        List<Toy> toys = toyService.getSafeDogToys(5);
        return ChatResponseFormatter.formatToyList("ĐỒ CHƠI AN TOÀN CHO CÚN YÊU", toys);
    }

    @Override
    public java.util.List<model.Toy> getToys(String question, service.ToyServiceAi toyService) throws Exception {
        return toyService.getSafeDogToys(10);
    }
}
