package question;

import service.ToyServiceAi;

public class SelfIntroductionHandler implements QuestionHandler {

    @Override
    public boolean canHandle(String question) {
        return question.toLowerCase().contains("bạn là ai") || question.toLowerCase().contains("giới thiệu");
    }

    @Override
    public String handle(String question, ToyServiceAi toyService) {
        return "🤖 Tôi là trợ lý ảo AI của Pet Toy Advisor. Tôi có thể gợi ý đồ chơi phù hợp cho chó theo độ tuổi, mục đích và ngân sách của bạn.";
    }
}
