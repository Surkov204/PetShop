package question;

import model.Toy;
import service.ToyServiceAi;
import utils.ChatResponseFormatter;
import java.sql.SQLException;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.Arrays;

public class PetTypeHandler implements QuestionHandler {
    
    private static final Set<String> DOG_KEYWORDS = new HashSet<>(Arrays.asList("chó", "cún", "cún cưng", "cún con"));
    private static final Set<String> CAT_KEYWORDS = new HashSet<>(Arrays.asList("mèo", "mèo cưng", "cat"));

    @Override
    public boolean canHandle(String question) {
        String q = question.toLowerCase();
        // Chỉ xử lý câu hỏi đơn giản về loại thú cưng
        // Không xử lý câu hỏi phức tạp có thêm tiêu chí khác
        boolean hasDog = containsAny(q, DOG_KEYWORDS);
        boolean hasCat = containsAny(q, CAT_KEYWORDS);
        // Nếu có cả chó và mèo, hoặc có thêm tiêu chí khác, để SmartSearchHandler xử lý
        if ((hasDog && hasCat) || q.contains("rẻ") || q.contains("đắt") || q.contains("tầm trung")) {
            return false;
        }
        return hasDog || hasCat;
    }

    @Override
    public String handle(String question, ToyServiceAi toyService) throws SQLException {
        String q = question.toLowerCase().trim();
        List<Toy> toys;
        String title;
        
        if (q.equals("chó")) {
            toys = toyService.getToysByCategoryId(1); // 1 = categoryId cho chó
            title = "ĐỒ CHƠI CHO CHÓ";
        } else if (q.equals("mèo")) {
            toys = toyService.getToysByCategoryId(2); // 2 = categoryId cho mèo
            title = "ĐỒ CHƠI CHO MÈO";
        } else {
            return "❓ Không hiểu loại thú cưng bạn muốn tìm.";
        }
        
        return ChatResponseFormatter.formatToyList(title, toys);
    }
    
    private boolean containsAny(String text, Set<String> keywords) {
        for (String k : keywords) {
            if (text.contains(k)) return true;
        }
        return false;
    }
} 