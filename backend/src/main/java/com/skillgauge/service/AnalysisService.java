package com.skillgauge.service;

import com.skillgauge.dto.Records.AnalysisResponse;
import com.skillgauge.dto.Records.AnalysisSummary;
import com.skillgauge.exception.ApiException;
import com.skillgauge.model.Analysis;
import com.skillgauge.model.User;
import com.skillgauge.repository.AnalysisRepository;
import com.skillgauge.repository.UserRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class AnalysisService {

    private static final long MAX_PDF_BYTES = 5L * 1024 * 1024;
    private static final int MAX_RESUME_CHARS = 15_000;
    private static final int MAX_JOB_DESCRIPTION_CHARS = 10_000;
    private static final int MIN_RESUME_CHARS = 40;

    private final AnalysisRepository analyses;
    private final UserRepository users;
    private final GeminiService geminiService;

    public AnalysisService(AnalysisRepository analyses, UserRepository users,
                           GeminiService geminiService) {
        this.analyses = analyses;
        this.users = users;
        this.geminiService = geminiService;
    }

    public AnalysisResponse analyze(String username, MultipartFile resume, String jobDescription) {
        User user = findUser(username);
        String resumeText = readResume(resume);
        String jd = jobDescription == null ? "" : jobDescription.trim();

        if (jd.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please paste a job description");
        }
        if (jd.length() > MAX_JOB_DESCRIPTION_CHARS) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Job description is too long. The maximum is 10,000 characters");
        }

        GeminiService.GeminiResult result = geminiService.analyze(resumeText, jd);

        Analysis analysis = new Analysis(
                user, jd, result.readinessScore(),
                join(result.matchedSkills()), join(result.missingSkills()),
                join(result.skillsToLearn()), join(result.recommendations()));

        return toResponse(analyses.save(analysis));
    }

    public List<AnalysisSummary> history(String username) {
        User user = findUser(username);
        return analyses.findByOwnerIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(a -> new AnalysisSummary(a.getId(), a.getReadinessScore(),
                        preview(a.getJobDescription()), a.getCreatedAt()))
                .toList();
    }

    // findByIdAndOwnerId makes sure a user can only open their own analysis.
    public AnalysisResponse get(String username, Long id) {
        User user = findUser(username);
        Analysis analysis = analyses.findByIdAndOwnerId(id, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Analysis not found"));
        return toResponse(analysis);
    }

    private String readResume(MultipartFile resume) {
        if (resume == null || resume.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please choose a PDF resume");
        }
        if (resume.getSize() > MAX_PDF_BYTES) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "PDF is too large. The maximum size is 5 MB");
        }

        String filename = resume.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please upload a PDF file");
        }

        byte[] bytes;
        try {
            bytes = resume.getBytes();
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Could not read the uploaded file");
        }

        // A real PDF starts with "%PDF-". Checking the bytes rejects renamed files.
        String header = new String(bytes, 0, Math.min(bytes.length, 1024), StandardCharsets.ISO_8859_1);
        if (!header.contains("%PDF-")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please upload a valid PDF file");
        }

        String text;
        try (PDDocument document = Loader.loadPDF(bytes)) {
            text = new PDFTextStripper().getText(document);
        } catch (InvalidPasswordException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "This PDF is password protected. Please upload an unlocked PDF.");
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Could not read this PDF. Please upload a valid, text-based PDF.");
        }

        text = text.replaceAll("\\s+", " ").trim();
        if (text.length() < MIN_RESUME_CHARS) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Could not find enough text in this PDF. Scanned image PDFs are not supported.");
        }
        if (text.length() > MAX_RESUME_CHARS) {
            text = text.substring(0, MAX_RESUME_CHARS);
        }
        return text;
    }

    private User findUser(String username) {
        return users.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Please sign in again"));
    }

    // The lists are saved as one text value, with one item per line.
    private String join(List<String> items) {
        return String.join("\n", items);
    }

    private List<String> split(String text) {
        if (text == null || text.isBlank()) return List.of();
        return List.of(text.split("\n"));
    }

    private String preview(String text) {
        String clean = text.replaceAll("\\s+", " ").trim();
        return clean.length() <= 120 ? clean : clean.substring(0, 120) + "...";
    }

    private AnalysisResponse toResponse(Analysis a) {
        return new AnalysisResponse(
                a.getId(), a.getReadinessScore(),
                split(a.getMatchedSkills()), split(a.getMissingSkills()),
                split(a.getSkillsToLearn()), split(a.getRecommendations()),
                a.getJobDescription(), a.getCreatedAt());
    }
}
