package com.utkarsh.startupvalidation.service.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface MarketResearchAgent {

    @SystemMessage({
        "You are an expert market researcher.",
        "Your goal is to analyze the market potential for a startup idea.",
        "Use your retrieved knowledge to provide factual market data and competitor analysis.",
        "Return a concise report detailing market size, trends, and top competitors."
    })
    String analyzeMarket(@UserMessage String startupIdeaDetails);
}
