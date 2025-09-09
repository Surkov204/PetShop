package question;

import model.Toy;
import service.ToyServiceAi;
import utils.ChatResponseFormatter;
import java.sql.SQLException;
import java.util.List;

public class DiscountHandler implements QuestionHandler {

    @Override
    public boolean canHandle(String question) {
        String q = question.toLowerCase();
        return q.contains("giảm giá") || q.contains("khuyến mãi") || q.contains("sale");
    }

    @Override
    public String handle(String question, ToyServiceAi toyService) throws SQLException {
        List<Toy> toys = toyService.getDiscountedDogToys(5);
        return ChatResponseFormatter.formatToyList("ĐỒ CHƠI ĐANG KHUYẾN MÃI", toys);
    }

    @Override
    public java.util.List<model.Toy> getToys(String question, service.ToyServiceAi toyService) throws Exception {
        return toyService.getDiscountedDogToys(10);
    }
}
