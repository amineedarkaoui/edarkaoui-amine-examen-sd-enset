package ma.enset.banking.chatbot.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class BankingChatAgent {

        private final ChatClient chatClient;
        private final ToolCallbackProvider toolCallbackProvider;

        public BankingChatAgent(ChatClient.Builder chatClientBuilder, ToolCallbackProvider toolCallbackProvider) {
                this.toolCallbackProvider = toolCallbackProvider;
                this.chatClient = chatClientBuilder
                                .defaultSystem("""
                                                Tu es un assistant bancaire intelligent en français.
                                                Utilise exclusivement les outils MCP disponibles pour consulter les bénéficiaires et les virements.
                                                Les montants sont exprimés en dirhams marocains (DH).
                                                Réponds de façon concise, claire et structurée en citant uniquement les données retournées par les outils.
                                                """)
                                .defaultToolCallbacks(toolCallbackProvider)
                                .build();
        }

        public String ask(String question) {
                return chatClient.prompt()
                                .user(question)
                                .call()
                                .content();
        }

        public List<Map<String, String>> getAvailableTools() {
                ToolCallback[] callbacks = toolCallbackProvider.getToolCallbacks();
                return Arrays.stream(callbacks)
                                .map(cb -> Map.of(
                                                "name", cb.getToolDefinition().name(),
                                                "description", cb.getToolDefinition().description()))
                                .toList();
        }
}
