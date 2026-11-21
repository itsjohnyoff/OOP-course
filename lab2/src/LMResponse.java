// Keep the reply with its token counts and request time
public record LMResponse(String content, int promptTokens, int completionTokens, double elapsedSeconds) { }
