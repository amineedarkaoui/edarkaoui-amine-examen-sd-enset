package ma.enset.banking.chatbot.controller;

import ma.enset.banking.chatbot.agent.BankingChatAgent;
import ma.enset.banking.chatbot.dto.ChatRequest;
import ma.enset.banking.chatbot.dto.ChatResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chat")
public class ChatBotController {

    private final BankingChatAgent agent;

    public ChatBotController(BankingChatAgent agent) {
        this.agent = agent;
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('USER', 'ADMIN')")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        String answer = agent.ask(request.question());
        return new ChatResponse(request.question(), answer);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('USER', 'ADMIN')")
    public ChatResponse chatGet(@RequestParam String question) {
        String answer = agent.ask(question);
        return new ChatResponse(question, answer);
    }

    @GetMapping("/tools")
    @PreAuthorize("hasAnyAuthority('USER', 'ADMIN')")
    public List<Map<String, String>> listTools() {
        return agent.getAvailableTools();
    }
}
