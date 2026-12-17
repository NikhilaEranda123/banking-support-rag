package com.nikhila.bankassistant.web;

import com.nikhila.bankassistant.retrieval.RetrievalService;
import com.nikhila.bankassistant.retrieval.RetrievedChunk;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
public class RetrievalController {

    private static final int MAX_QUESTION_CHARS = 500;

    public record RetrievalResponse(
            String question,
            boolean answerable,
            String message,
            List<RetrievedChunk> matches,
            List<RetrievedChunk> candidates) {
    }

    private final RetrievalService retrievalService;

    public RetrievalController(RetrievalService retrievalService) {
        this.retrievalService = retrievalService;
    }

    @GetMapping("/api/retrieve")
    public RetrievalResponse retrieve(@RequestParam("q") String question) {
        if (question.length() > MAX_QUESTION_CHARS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question is too long");
        }
        RetrievalService.Result result = retrievalService.retrieve(question);
        boolean answerable = result.hasRelevantContent();
        String message = answerable ? "Relevant FAQ content found." : RetrievalService.FALLBACK_MESSAGE;
        return new RetrievalResponse(question, answerable, message, result.relevant(), result.candidates());
    }
}
