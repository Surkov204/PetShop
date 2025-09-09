package question;

import model.Toy;
import service.ToyServiceAi;
import utils.ChatResponseFormatter;

import java.sql.SQLException;
import java.util.List;

public class PopularHandler implements QuestionHandler {

    @Override
    public boolean canHandle(String question) {
        String q = question.toLowerCase();
        return q.contains("bán chạy nhất") || q.contains("phổ biến nhất") || q.contains("được ưa chuộng nhất")
            || q.contains("phổ biến") || q.contains("bán chạy") || q.contains("được ưa chuộng");
    }

    @Override
    public String handle(String question, ToyServiceAi toyService) throws SQLException {
        List<Toy> toys = toyService.getPopularDogToys(5);
        return ChatResponseFormatter.formatToyList("CÁC ĐỒ CHƠI PHỔ BIẾN NHẤT", toys);
    }

    @Override
    public java.util.List<model.Toy> getToys(String question, service.ToyServiceAi toyService) throws Exception {
        // Trả về nhiều sản phẩm bán chạy nhất
        return toyService.getTopRatedToys(10);
    }
}
