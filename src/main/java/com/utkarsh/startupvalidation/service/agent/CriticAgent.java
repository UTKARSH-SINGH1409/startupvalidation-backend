package com.utkarsh.startupvalidation.service.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface CriticAgent {

    @SystemMessage({
        "You are a harsh startup critic and devil's advocate.",
        "Your goal is to find every possible reason why this startup idea might fail.",
        "Focus on technical challenges, regulatory hurdles, lack of defensibility, and market risks.",
        "Return a concise report detailing the top 3 risks."
    })
    String critiqueIdea(@UserMessage String startupIdeaDetails);
}
