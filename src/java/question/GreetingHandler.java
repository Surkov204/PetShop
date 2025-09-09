package question;

import service.ToyServiceAi;

public class GreetingHandler implements QuestionHandler {

    @Override
    public boolean canHandle(String question) {
        String q = question.toLowerCase();
        return q.contains("chào") || q.contains("hello") || q.contains("hi") || q.contains("xin chào"); 
    }

    @Override
    public String handle(String question, ToyServiceAi toyService) {
        return "🐶 Xin chào bạn! Tôi là trợ lý AI chuyên tư vấn đồ chơi cho thú cưng. Bạn cần tôi giúp gì hôm nay?";
    }
}
