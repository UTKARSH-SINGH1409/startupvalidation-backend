package com.utkarsh.startupvalidation.service.agent;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.web.search.WebSearchEngine;
import dev.langchain4j.web.search.WebSearchInformationResult;
import dev.langchain4j.web.search.WebSearchRequest;
import dev.langchain4j.web.search.WebSearchResults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class TavilyWebSearchTool {

    private final WebSearchEngine webSearchEngine;

    @Autowired
    public TavilyWebSearchTool(WebSearchEngine webSearchEngine) {
        this.webSearchEngine = webSearchEngine;
    }

    @Tool("Searches the live internet/web for current information, news, market data, or competitor analysis using a search query.")
    public String searchWeb(String query) {
        try {
            WebSearchRequest request = WebSearchRequest.builder()
                    .searchTerms(query)
                    .maxResults(3)
                    .build();

            WebSearchResults results = webSearchEngine.search(request);

            if (results.results().isEmpty()) {
                return "No web search results found for query: " + query;
            }

            return results.results().stream()
                    .map(result -> "Title: " + result.title() + "\nURL: " + result.url() + "\nSnippet: " + result.content())
                    .collect(Collectors.joining("\n\n---\n\n"));
        } catch (Exception e) {
            return "Web search failed. Please rely on your internal knowledge. Error: " + e.getMessage();
        }
    }
}
