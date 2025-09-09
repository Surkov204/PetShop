package question;

import service.ToyServiceAi;

import java.sql.SQLException;
import java.util.List;

public class CategoryHandler implements QuestionHandler {

    @Override
    public boolean canHandle(String question) {
        return question.toLowerCase().contains("loại") ||
               question.toLowerCase().contains("danh mục") ||
               question.toLowerCase().contains("kiểu") ||
               question.toLowerCase().contains("loại đồ chơi");
    }

    @Override
    public String handle(String question, ToyServiceAi toyService) throws SQLException {
        List<String> categories = toyService.getToyCategories();
        StringBuilder sb = new StringBuilder("📂 CÁC DANH MỤC/LOẠI ĐỒ CHƠI CÓ SẴN:\n\n");
        for (String c : categories) {
            sb.append("🔹 ").append(c).append("\n");
        }
        return sb.toString();
    }

    @Override
    public java.util.List<model.Toy> getToys(String question, service.ToyServiceAi toyService) throws Exception {
        String q = question.toLowerCase();
        if (q.contains("bông")) {
            // Giả sử categoryId 3 là đồ chơi bông
            return toyService.getToysByCategoryId(3);
        }
        // Có thể mở rộng thêm các danh mục khác
        return null;
    }
}
