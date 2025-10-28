package com.ai_interview.service.impl;

import com.ai_interview.service.HuggingFaceService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class HuggingFaceServiceImpl implements HuggingFaceService {

    private static final Logger logger = LoggerFactory.getLogger(HuggingFaceServiceImpl.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    private static final String QG_MODEL = "lmqg/flan-t5-small-squad-qg";
    private static final String ANALYSIS_MODEL = "facebook/bart-large-mnli";
    
    @Value("${app.huggingface.api-key}")
    private String apiKey;

    @Value("${app.huggingface.base-url:https://api-inference.huggingface.co/models}")
    private String baseUrl;

    @Value("${app.huggingface.mock:false}")
    private boolean mockEnabled;

    private final RestTemplate restTemplate;

    public HuggingFaceServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public String analyzeAnswer(String question, String answer) {
        if (mockEnabled) {
            return generateFallbackAnalysis(answer, question);
        }

        try {
            String modelUrl = buildModelUrl(ANALYSIS_MODEL);
            HttpHeaders headers = createHeaders();
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("inputs", answer);
            requestBody.put("parameters", Map.of(
                "candidate_labels", Arrays.asList(
                    "excellent answer with examples",
                    "good answer with details",
                    "adequate but needs improvement",
                    "incomplete or vague answer"
                )
            ));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            logger.info("Analyzing answer with BART model");

            ResponseEntity<String> response = restTemplate.exchange(
                modelUrl,
                HttpMethod.POST,
                entity,
                String.class
            );

            return processClassificationResponse(response.getBody(), question, answer);
            
        } catch (Exception e) {
            logger.error("Error analyzing answer, using fallback: {}", e.getMessage());
            return generateFallbackAnalysis(answer, question);
        }
    }

    @Override
    public String generateFeedback(String question, String answer) {
        try {
            String analysis = analyzeAnswer(question, answer);
            return generateConstructiveFeedback(analysis, question, answer);
        } catch (Exception e) {
            logger.error("Error generating feedback: {}", e.getMessage());
            return "Please ensure your answer is clear, specific, and addresses the question directly. Provide examples where possible.";
        }
    }

    @Override
    public Integer scoreAnswer(String question, String answer) {
        try {
            String analysis = analyzeAnswer(question, answer);
            return calculateScore(analysis, answer, question);
        } catch (Exception e) {
            logger.error("Error scoring answer: {}", e.getMessage());
            return 5;
        }
    }

    @Override
    public List<String> generateQuestions(String specialization, int count) {
        if (mockEnabled) {
            return generateMockQuestions(specialization, count);
        }

        try {
            String modelUrl = buildModelUrl(QG_MODEL);
            HttpHeaders headers = createHeaders();

           
            String context = buildContextForSpecialization(specialization);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("inputs", context);
            requestBody.put("parameters", Map.of(
                "max_length", 64,
                "num_return_sequences", count
            ));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            logger.info("Generating {} questions for specialization: {}", count, specialization);

            ResponseEntity<String> response = restTemplate.exchange(
                modelUrl,
                HttpMethod.POST,
                entity,
                String.class
            );

            if (!response.getStatusCode().is2xxSuccessful()) {
                logger.warn("Non-2xx response: {}", response.getStatusCodeValue());
                return generateMockQuestions(specialization, count);
            }

            List<String> questions = parseQuestionGenerationResponse(response.getBody());
            
            if (questions.isEmpty()) {
                logger.warn("No questions generated, using fallback");
                return generateMockQuestions(specialization, count);
            }

            return questions.stream()
                .limit(count)
                .map(this::cleanQuestion)
                .filter(q -> !q.isEmpty())
                .collect(Collectors.toList());

        } catch (HttpClientErrorException e) {
            logger.error("HTTP error (status {}): {}", e.getStatusCode(), e.getResponseBodyAsString());
            return generateMockQuestions(specialization, count);
        } catch (Exception e) {
            logger.error("Error generating questions: {}", e.getMessage(), e);
            return generateMockQuestions(specialization, count);
        }
    }

    private String buildModelUrl(String model) {
        if (baseUrl.endsWith("/")) {
            return baseUrl + model;
        }
        return baseUrl + "/" + model;
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);
        return headers;
    }

    private String buildContextForSpecialization(String specialization) {
        Map<String, String> contexts = new HashMap<>();
        contexts.put("java", "Java is a popular object-oriented programming language used for building enterprise applications, Android apps, and web services.");
        contexts.put("python", "Python is a versatile programming language widely used in data science, machine learning, web development, and automation.");
        contexts.put("javascript", "JavaScript is the primary language for web development, enabling interactive front-end experiences and server-side development with Node.js.");
        contexts.put("devops", "DevOps combines software development and IT operations, focusing on automation, continuous integration, and infrastructure management.");
        contexts.put("cloud", "Cloud computing involves delivering computing services over the internet, including storage, servers, databases, and software.");
        contexts.put("machine learning", "Machine learning is a subset of artificial intelligence that enables systems to learn and improve from experience without explicit programming.");
        
        String spec = specialization.toLowerCase();
        for (Map.Entry<String, String> entry : contexts.entrySet()) {
            if (spec.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
    
        return String.format("%s is a specialized field requiring technical expertise, problem-solving skills, and continuous learning.", specialization);
    }

    private List<String> parseQuestionGenerationResponse(String responseBody) {
        List<String> questions = new ArrayList<>();
        
        try {
            JsonNode responseJson = objectMapper.readTree(responseBody);

            if (responseJson.isArray()) {
                for (JsonNode node : responseJson) {
                    String question = extractQuestionFromNode(node);
                    if (question != null && !question.isEmpty()) {
                        questions.add(question);
                    }
                }
            } 

            else {
                String question = extractQuestionFromNode(responseJson);
                if (question != null && !question.isEmpty()) {
                    questions.add(question);
                }
            }
            
        } catch (Exception e) {
            logger.error("Failed to parse question generation response", e);
        }
        
        return questions;
    }

    private String extractQuestionFromNode(JsonNode node) {
       
        if (node.has("generated_text")) {
            return node.get("generated_text").asText();
        }
        if (node.has("question")) {
            return node.get("question").asText();
        }
        if (node.isTextual()) {
            return node.asText();
        }
        return null;
    }

    private String cleanQuestion(String question) {
        if (question == null) return "";
        
        String cleaned = question.trim()
            .replaceAll("^[\"']|[\"']$", "") 
            .replaceAll("\\s+", " "); 
        
        
        if (!cleaned.isEmpty() && !cleaned.endsWith("?")) {
            cleaned += "?";
        }
        
        return cleaned;
    }

    private List<String> generateMockQuestions(String specialization, int count) {
        List<String> questions = Arrays.asList(
            "Tell me about your experience with " + specialization + ".",
            "Describe a challenging project you worked on in " + specialization + ".",
            "How do you stay current with trends in " + specialization + "?",
            "Explain a technical concept related to " + specialization + " to a non-technical person.",
            "Describe a time you had to solve a difficult problem in " + specialization + ".",
            "What best practices do you follow in " + specialization + "?",
            "How do you approach learning new technologies in " + specialization + "?",
            "What tools and frameworks do you use for " + specialization + "?",
            "Describe your debugging process when working with " + specialization + ".",
            "How do you ensure code quality in " + specialization + " projects?"
        );
        
        return questions.stream()
            .limit(Math.min(count, questions.size()))
            .collect(Collectors.toList());
    }

    private String processClassificationResponse(String responseBody, String question, String answer) {
        try {
            JsonNode responseJson = objectMapper.readTree(responseBody);
            
            if (responseJson.has("labels") && responseJson.has("scores")) {
                JsonNode labels = responseJson.get("labels");
                JsonNode scores = responseJson.get("scores");
                
                String topLabel = labels.get(0).asText();
                double topScore = scores.get(0).asDouble();
                
                return generateAnalysisFromClassification(topLabel, topScore, answer, question);
            }
            
        } catch (Exception e) {
            logger.warn("Failed to parse classification response", e);
        }
        
        return generateFallbackAnalysis(answer, question);
    }

    private String generateAnalysisFromClassification(String label, double confidence, String answer, String question) {
        StringBuilder analysis = new StringBuilder();
        
        if (label.contains("excellent")) {
            analysis.append("Excellent response! Your answer demonstrates strong understanding and includes specific examples. ");
        } else if (label.contains("good")) {
            analysis.append("Good answer with relevant details. Your response addresses the question effectively. ");
        } else if (label.contains("adequate")) {
            analysis.append("Your answer is adequate but could be strengthened with more specific examples. ");
        } else {
            analysis.append("Your answer needs more detail and specificity to fully address the question. ");
        }
        
     
        int wordCount = answer.split("\\s+").length;
        if (wordCount < 20) {
            analysis.append("Consider expanding your answer to provide more context. ");
        } else if (wordCount > 100) {
            analysis.append("You provided comprehensive detail. ");
        }
        
        return analysis.toString();
    }

    private String generateFallbackAnalysis(String answer, String question) {
        StringBuilder analysis = new StringBuilder();
        
        int wordCount = answer.split("\\s+").length;
        boolean hasExamples = hasExamples(answer);
        boolean hasStructure = hasStructure(answer);
        boolean isRelevant = isAnswerRelevant(answer, question);
        
        if (wordCount < 20) {
            analysis.append("Your answer is quite brief. ");
        } else if (wordCount > 80) {
            analysis.append("Your answer is comprehensive. ");
        } else {
            analysis.append("Your answer has appropriate length. ");
        }
        
        if (hasExamples) {
            analysis.append("Good use of examples to support your points. ");
        } else {
            analysis.append("Consider adding specific examples. ");
        }
        
        if (hasStructure) {
            analysis.append("Well-structured response. ");
        } else {
            analysis.append("Try organizing your thoughts with clear structure. ");
        }
        
        if (isRelevant) {
            analysis.append("Your answer addresses the question appropriately. ");
        } else {
            analysis.append("Ensure your answer directly addresses the question. ");
        }
        
        return analysis.toString().trim();
    }

    private String generateConstructiveFeedback(String analysis, String question, String answer) {
        StringBuilder feedback = new StringBuilder();
        feedback.append("Analysis: ").append(analysis).append("\n\n");
        
        int wordCount = answer.split("\\s+").length;
        
        feedback.append("Suggestions:\n");
        
        if (wordCount < 30) {
            feedback.append("• Expand your answer with more details and concrete examples\n");
        }
        
        if (!hasExamples(answer)) {
            feedback.append("• Include specific examples from your experience\n");
        }
        
        if (!hasStructure(answer)) {
            feedback.append("• Use structured language (first, then, finally) to organize your thoughts\n");
        }
        
        if (hasFillerWords(answer)) {
            feedback.append("• Minimize filler words and speak more directly\n");
        }
        
        feedback.append("\nKeep practicing to refine your interview skills!");
        
        return feedback.toString();
    }

    private Integer calculateScore(String analysis, String answer, String question) {
        int score = 5; 
        
        int wordCount = answer.split("\\s+").length;
        String analysisLower = analysis.toLowerCase();
        
        if (wordCount >= 30 && wordCount <= 100) {
            score += 2;
        } else if (wordCount >= 20 && wordCount < 150) {
            score += 1;
        }
        
        if (analysisLower.contains("excellent")) score += 3;
        else if (analysisLower.contains("good")) score += 2;
        else if (analysisLower.contains("adequate")) score += 1;
        
        if (hasExamples(answer)) score += 1;
        if (hasStructure(answer)) score += 1;
        if (isAnswerRelevant(answer, question)) score += 1;
        if (!hasFillerWords(answer)) score += 1;
        
        return Math.max(1, Math.min(10, score));
    }

    private boolean hasExamples(String answer) {
        return answer.toLowerCase().matches(".*(for example|such as|for instance|like|e\\.g\\.).*");
    }
    
    private boolean hasStructure(String answer) {
        return answer.toLowerCase().matches(".*(first|second|third|next|then|finally|additionally|furthermore|however|therefore|moreover).*");
    }
    
    private boolean isAnswerRelevant(String answer, String question) {
        String[] questionWords = question.toLowerCase()
            .replaceAll("[^a-z\\s]", "")
            .split("\\s+");
        
        String answerLower = answer.toLowerCase();
        
        Set<String> stopWords = new HashSet<>(Arrays.asList(
            "the", "is", "at", "which", "on", "a", "an", "and", "or", "but", "in", "with", "to", "for", "of", "as", "by"
        ));
        
        long matches = Arrays.stream(questionWords)
            .filter(word -> word.length() > 3 && !stopWords.contains(word))
            .filter(answerLower::contains)
            .count();
        
        long totalKeywords = Arrays.stream(questionWords)
            .filter(word -> word.length() > 3 && !stopWords.contains(word))
            .count();
        
        return totalKeywords > 0 && (double) matches / totalKeywords >= 0.3;
    }
    
    private boolean hasFillerWords(String answer) {
        return answer.toLowerCase().matches(".*(\\bum\\b|\\buh\\b|\\byou know\\b|\\bactually\\b|\\bbasically\\b|\\blike\\b).*");
    }
}