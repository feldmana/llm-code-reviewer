public class Main {
    public static void main(String[] args) {
        LLMService service = new LLMService("http://localhost:11434");

        String response = service.generate("llama3", "Explain Kafka in simple terms");

        System.out.println(response);
    }
}