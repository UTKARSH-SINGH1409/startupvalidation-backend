package com.utkarsh.startupvalidation.service.agent;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.utkarsh.startupvalidation.dto.ValidationResponse;
import com.utkarsh.startupvalidation.entity.StartupIdea;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrchestratorService {

    private final MarketResearchAgent marketAgent;
    private final CriticAgent criticAgent;
    private final ChatLanguageModel chatModel;
    private final ObjectMapper mapper = new ObjectMapper();

    @Autowired
    public OrchestratorService(ChatLanguageModel chatModel, ContentRetriever contentRetriever, RegulatoryComplianceTool regulatoryTool, TavilyWebSearchTool webSearchTool) {
        this.chatModel = chatModel;

        this.marketAgent = AiServices.builder(MarketResearchAgent.class)
                .chatLanguageModel(chatModel)
                .contentRetriever(contentRetriever)
                .tools(webSearchTool)
                .build();

        this.criticAgent = AiServices.builder(CriticAgent.class)
                .chatLanguageModel(chatModel)
                .tools(regulatoryTool, webSearchTool)
                .build();
    }

    public ValidationResponse runValidation(StartupIdea idea) {
        String ideaDetails = "Title: " + idea.getTitle() +
                "\nIndustry: " + idea.getIndustry() +
                "\nProblem: " + idea.getProblem() +
                "\nSolution: " + idea.getSolution();

        // 1 & 2. Run Market Agent and Critic Agent in parallel
        java.util.concurrent.CompletableFuture<String> marketFuture = java.util.concurrent.CompletableFuture
                .supplyAsync(() -> marketAgent.analyzeMarket(ideaDetails));
        java.util.concurrent.CompletableFuture<String> criticFuture = java.util.concurrent.CompletableFuture
                .supplyAsync(() -> criticAgent.critiqueIdea(ideaDetails));

        java.util.concurrent.CompletableFuture.allOf(marketFuture, criticFuture).join();

        String marketReport = marketFuture.join();
        String criticReport = criticFuture.join();

        // 3. Final synthesis
        String finalPrompt = "You are the final judge. You have been provided with a startup idea and two expert reports.\n\n"
                +
                "Idea:\n" + ideaDetails + "\n\n" +
                "Market Report:\n" + marketReport + "\n\n" +
                "Critic Report:\n" + criticReport + "\n\n" +
                "Synthesize this into a final validation. Return ONLY a raw JSON object with keys: " +
                "marketScore (0-100 integer), competitionScore (0-100 integer), riskScore (0-100 integer), verdict (String), and feedback (String, 50-60 words). No markdown, no extra text.";

        String jsonResponse = chatModel.generate(finalPrompt).replace("```json", "").replace("```", "").trim();

        try {
            ValidationResponse response = mapper.readValue(jsonResponse, ValidationResponse.class);
            response.setMarketReport(marketReport);
            response.setCriticReport(criticReport);
            return response;
        } catch (Exception e) {
            System.err.println("Failed to parse agent response: " + e.getMessage());
            // Fallback
            return new ValidationResponse(50, 50, 50, "Needs Review",
                    "The AI agents failed to generate a valid JSON report. " + e.getMessage(), true, marketReport,
                    criticReport);
        }
    }
}
