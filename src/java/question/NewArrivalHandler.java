package question;

import model.Toy;
import service.ToyServiceAi;
import utils.ChatResponseFormatter;

import java.sql.SQLException;
import java.util.List;

public class NewArrivalHandler implements QuestionHandler {

    @Override
    public boolean canHandle(String question) {
        String q = question.toLowerCase();
        return q.contains("mới về") || q.contains("sản phẩm mới") || q.contains("đồ chơi mới")
               || q.contains("vừa nhập") || q.contains("new arrival");
    }

    @Override
    public String handle(String question, ToyServiceAi toyService) throws SQLException {
        String q = question.toLowerCase();
        List<Toy> toys;
        if (q.contains("chó")) {
            toys = toyService.getToysByCategoryId(1);
        } else if (q.contains("mèo")) {
            toys = toyService.getToysByCategoryId(2);
        } else {
            toys = toyService.getAllToys();
        }
        // Lọc sản phẩm còn hàng và lấy 10 sản phẩm mới nhất
        toys.removeIf(t -> t.getStockQuantity() <= 0);
        toys.sort((a, b) -> Integer.compare(b.getToyId(), a.getToyId()));
        List<Toy> newest = toys.size() > 10 ? toys.subList(0, 10) : toys;
        return ChatResponseFormatter.formatToyList("ĐỒ CHƠI MỚI VỀ", newest);
    }

    @Override
    public java.util.List<model.Toy> getToys(String question, service.ToyServiceAi toyService) throws Exception {
        String q = question.toLowerCase();
        List<Toy> toys;
        if (q.contains("chó")) {
            toys = toyService.getToysByCategoryId(1);
        } else if (q.contains("mèo")) {
            toys = toyService.getToysByCategoryId(2);
        } else {
            toys = toyService.getAllToys();
        }
        toys.removeIf(t -> t.getStockQuantity() <= 0);
        toys.sort((a, b) -> Integer.compare(b.getToyId(), a.getToyId()));
        return toys.size() > 10 ? toys.subList(0, 10) : toys;
    }
}
