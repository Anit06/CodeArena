package com.codearena.service;

import com.codearena.algorithms.UniqueTagManager;
import com.codearena.dto.PageResponse;
import com.codearena.dto.ProblemRequest;
import com.codearena.dto.ProblemResponse;
import com.codearena.entity.Problem;
import com.codearena.exception.DuplicateResourceException;
import com.codearena.exception.ResourceNotFoundException;
import com.codearena.repository.ProblemRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class ProblemService {
    private static final Pattern NON_SLUG_CHARACTERS = Pattern.compile("[^a-z0-9]+");
    private final ProblemRepository problemRepository;

    public ProblemService(ProblemRepository problemRepository) {
        this.problemRepository = problemRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProblemResponse> list(String difficulty, String search, int page, int size) {
        Specification<Problem> specification = (root, query, builder) -> builder.conjunction();
        if (difficulty != null && !difficulty.isBlank()) {
            String normalizedDifficulty = difficulty.toUpperCase(Locale.ROOT);
            specification = specification.and((root, query, builder) ->
                    builder.equal(builder.upper(root.get("difficulty")), normalizedDifficulty));
        }
        if (search != null && !search.isBlank()) {
            String normalizedSearch = "%" + escapeLike(search.trim().toLowerCase(Locale.ROOT)) + "%";
            specification = specification.and((root, query, builder) ->
                    builder.like(builder.lower(root.get("title")), normalizedSearch, '\\'));
        }
        var results = problemRepository.findAll(specification, PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.ASC, "id"))));
        return PageResponse.from(results, ProblemResponse::from);
    }

    @Transactional(readOnly = true)
    public ProblemResponse get(long id) {
        return ProblemResponse.from(findProblem(id));
    }

    @Transactional
    public ProblemResponse create(ProblemRequest request) {
        Problem problem = new Problem();
        apply(problem, request);
        ensureUniqueSlug(problem.getSlug(), null);
        return ProblemResponse.from(problemRepository.saveAndFlush(problem));
    }

    @Transactional
    public ProblemResponse update(long id, ProblemRequest request) {
        Problem problem = findProblem(id);
        apply(problem, request);
        ensureUniqueSlug(problem.getSlug(), id);
        return ProblemResponse.from(problemRepository.saveAndFlush(problem));
    }

    @Transactional
    public void delete(long id) {
        problemRepository.delete(findProblem(id));
    }

    private Problem findProblem(long id) {
        return problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Problem " + id + " was not found"));
    }

    private void apply(Problem problem, ProblemRequest request) {
        problem.setTitle(request.title().trim());
        problem.setSlug(slugFrom(request.title()));
        problem.setDescription(request.description().trim());
        problem.setDifficulty(request.difficulty().toUpperCase(Locale.ROOT));
        problem.setCategory(request.category().trim());
        problem.setConstraints(request.constraints().trim());
        problem.setSampleInput(request.sampleInput().trim());
        problem.setSampleOutput(request.sampleOutput().trim());
        problem.setExpectedExplanation(request.expectedExplanation().trim());
        problem.setTags(UniqueTagManager.normalize(request.tags()));
    }

    private void ensureUniqueSlug(String slug, Long currentId) {
        boolean exists = currentId == null ? problemRepository.existsBySlug(slug)
                : problemRepository.existsBySlugAndIdNot(slug, currentId);
        if (exists) throw new DuplicateResourceException("A problem with this title already exists");
    }

    private String slugFrom(String title) {
        String ascii = Normalizer.normalize(title, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
        String slug = NON_SLUG_CHARACTERS.matcher(ascii).replaceAll("-").replaceAll("^-|-$", "");
        if (slug.isBlank()) slug = "problem";
        return slug.length() <= 180 ? slug : slug.substring(0, 180).replaceAll("-$", "");
    }

    private String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
