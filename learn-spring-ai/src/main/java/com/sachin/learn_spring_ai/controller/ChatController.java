package com.sachin.learn_spring_ai.controller;

import com.sachin.learn_spring_ai.tool.FlightBookingTools;
import com.sachin.learn_spring_ai.tool.TravellingTools;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final ChatClient chatClient;
    private final TravellingTools travellingTools;
    private final FlightBookingTools flightBookingTools;
    private final ChatMemory chatMemory;

    @PostMapping("/chat")
    public String chat(@RequestBody String message, @RequestParam String userId) {

        String systemPrompt = String.format("""
            You are a friendly flight booking assistant.
            Use the available tools to create, view, or update bookings.
            Always confirm actions with the user when possible.
            
            IMPORTANT: The current user's ID is "%s".
            When calling tools that require a userId, ALWAYS use this exact value.
            """, userId);

        return  chatClient.prompt()
                .system(systemPrompt)
                .user(message)
                .tools(travellingTools, flightBookingTools)
                .advisors(
                        MessageChatMemoryAdvisor.builder(chatMemory)
                                .conversationId(userId)
                                .build()
                )
                .call()
                .content();
    }
}
/*
ChatClient is a high-level API in Spring AI used to interact with LLMs.
It acts as a wrapper around ChatModel and simplifies prompt creation, parameter
 substitution, conversation handling, advisor integration, and RAG workflows.
  While ChatModel directly communicates with the LLM, ChatClient provides a fluent
   API that makes application development easier and cleaner.
 */

/*
             User
               │
               ▼
POST /chat?userId=101
Body:
"Book a flight to Delhi tomorrow"
               │
               ▼
        ChatController.chat()
               │
               ▼
Build System Prompt
(with userId)
               │
               ▼
Attach User Message
               │
               ▼
Expose Tools
(travelling + booking)
               │
               ▼
Attach Chat Memory
(conversationId = 101)
               │
               ▼
        ChatClient.call()
               │
               ▼
             LLM
               │
        Needs booking?
               │
             Yes
               ▼
Calls createBooking(...)
               │
               ▼
FlightBookingTools Java Method
               │
               ▼
Booking Created
               │
               ▼
Result sent back to LLM
               │
               ▼
Natural Language Response
               │
               ▼
Returned to User
 */
