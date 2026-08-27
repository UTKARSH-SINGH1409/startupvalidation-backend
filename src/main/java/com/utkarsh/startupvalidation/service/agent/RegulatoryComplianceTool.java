package com.utkarsh.startupvalidation.service.agent;

import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

@Component
public class RegulatoryComplianceTool {

    @Tool("Checks the regulatory compliance risk level and rules for a specific industry (e.g., 'Finance', 'Healthcare', 'AI')")
    public String checkRegulatoryRisk(String industry) {
        if (industry == null) return "LOW RISK: Standard business compliance required.";
        
        String ind = industry.toLowerCase();
        if (ind.contains("finance") || ind.contains("fintech") || ind.contains("crypto")) {
            return "HIGH RISK: Requires strict compliance with financial regulations, SEC, and anti-money laundering (AML) laws.";
        } else if (ind.contains("health") || ind.contains("med") || ind.contains("biotech")) {
            return "HIGH RISK: HIPAA compliance required. Strict data privacy laws apply.";
        } else if (ind.contains("ai") || ind.contains("artificial intelligence")) {
            return "MEDIUM RISK: Evolving regulations (e.g., EU AI Act). Copyright issues and data privacy concerns are prevalent.";
        } else if (ind.contains("edtech") || ind.contains("education")) {
            return "MEDIUM RISK: Must comply with student privacy laws like FERPA or COPPA (if targeting children).";
        }
        return "LOW RISK: Standard business compliance required.";
    }
}
