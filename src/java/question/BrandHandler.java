package question;

import service.ToyServiceAi;
import java.sql.SQLException;
import java.util.List;

public class BrandHandler implements QuestionHandler {

    @Override
    public boolean canHandle(String question) {
        String q = question.toLowerCase();
        return q.contains("thương hiệu") || q.contains("hãng") || q.contains("brand");
    }

    @Override
    public String handle(String question, ToyServiceAi toyService) throws SQLException {
        List<String> brands = toyService.getPopularBrands();
        StringBuilder sb = new StringBuilder("🏷️ CÁC THƯƠNG HIỆU ĐỒ CHƠI PHỔ BIẾN:\n\n");
        for (String brand : brands) {
            sb.append("🔸 ").append(brand).append("\n");
        }
        return sb.toString();
    }

    @Override
    public java.util.List<model.Toy> getToys(String question, service.ToyServiceAi toyService) throws Exception {
        // Nếu có logic lọc theo brand, trả về danh sách phù hợp, nếu không thì null
        return null;
    }
}
