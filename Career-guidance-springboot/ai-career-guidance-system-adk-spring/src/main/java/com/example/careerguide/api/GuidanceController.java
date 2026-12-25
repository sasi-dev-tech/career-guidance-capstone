package com.example.careerguide.api;

import com.example.careerguide.agent.OrchestratorAgent;
import com.example.careerguide.llm.GeminiClient;
import com.example.careerguide.llm.RealGeminiClient;
import com.example.careerguide.memory.InMemorySessionStore;
import com.example.careerguide.memory.StudentMemoryBank;
import com.example.careerguide.model.GuidanceResult;
import com.example.careerguide.tools.CourseCatalogTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Paths;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class GuidanceController {

    private static final Logger log = LoggerFactory.getLogger(GuidanceController.class);

    private final OrchestratorAgent orchestrator;
    private final String provider;

    public GuidanceController(
            @Value("${gemini.api.key:}") String apiKey,
            @Value("${gemini.api.model:gemini-2.5-flash}") String model) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("GEMINI_API_KEY is required; mock mode is disabled");
        }

        RealGeminiClient realGeminiClient = new RealGeminiClient(apiKey, model);
        String probe = realGeminiClient.generateJson("Reply with only: OK");
        if (probe.isBlank() || "{}".equals(probe.trim())) {
            throw new IllegalStateException("Gemini API probe failed; check GEMINI_API_KEY and access to " + model);
        }

        log.info("Using RealGeminiClient (Gemini HTTP API, model {})", model);
        GeminiClient geminiClient = realGeminiClient;
        provider = "gemini";

        CourseCatalogTool courseCatalogTool = new CourseCatalogTool();
        InMemorySessionStore sessionStore = new InMemorySessionStore();
        StudentMemoryBank memoryBank = new StudentMemoryBank(Paths.get("student-memory.json"));

        this.orchestrator = OrchestratorAgent.build(
                geminiClient,
                courseCatalogTool,
                sessionStore,
                memoryBank
        );
    }

    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of(
                "status", "ok",
                "provider", provider,
                "apiConnected", "gemini".equals(provider)
        );
    }

    @PostMapping("/full-session")
    public GuidanceResult runFullSession(@RequestBody Map<String, Object> request) {
        String studentIdValue = request.get("studentId") == null ? "" : String.valueOf(request.get("studentId"));
        String questionnaireValue = request.get("questionnaire") == null ? "" : String.valueOf(request.get("questionnaire"));
        String resumeValue = request.get("resume") == null ? "" : String.valueOf(request.get("resume"));

        String studentId = (studentIdValue.isBlank())
                ? "student-" + System.currentTimeMillis()
                : studentIdValue;

        String questionnaire = questionnaireValue;
        String resume = resumeValue;

        log.info("Received full-session request for studentId={}", studentId);

        return orchestrator.runGuidanceSession(studentId, questionnaire, resume);
    }
}
