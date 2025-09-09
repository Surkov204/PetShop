
package question;

public interface QuestionHandler {
    boolean canHandle(String question);
    String handle(String question, service.ToyServiceAi toyService) throws Exception;
    default java.util.List<model.Toy> getToys(String question, service.ToyServiceAi toyService) throws Exception {
        return null;
    }
}

