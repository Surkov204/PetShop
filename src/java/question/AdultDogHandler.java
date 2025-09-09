//package question;
//
//import model.Toy;
//import service.ToyServiceAi;
//
//import java.sql.SQLException;
//import java.util.List;
//
//public class AdultDogHandler implements QuestionHandler {
//
//    @Override
//    public boolean canHandle(String question) {
//        return question.toLowerCase().contains("chó trưởng thành");
//    }
//
//    @Override
//    public String handle(String question, ToyServiceAi toyService) throws SQLException {
//        //List<Toy> toys = toyService.getRecommendedToysForAdultDogs(5);
//        StringBuilder sb = new StringBuilder("🐕‍🦺 GỢI Ý ĐỒ CHƠI CHO CHÓ TRƯỞNG THÀNH:\n\n");
//        for (Toy toy : toys) {
//            sb.append("⭐ ").append(toy.getName()).append("\n")
//              .append("💵 Giá: ").append(String.format("%,.0f VNĐ", toy.getPrice())).append("\n\n");
//        }
//        return sb.toString();
//    }
//}
