package com.codearena.repository;
import com.codearena.entity.Problem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
public interface ProblemRepository extends JpaRepository<Problem, Long>, JpaSpecificationExecutor<Problem> {
    Optional<Problem> findBySlug(String slug);
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Long id);

    @Query("select p.difficulty as difficulty, count(p.id) as problemCount from Problem p group by p.difficulty")
    List<DifficultyCountView> findDifficultyDistribution();

    @Query(value = "select p.id as problemId, p.title as title, p.difficulty as difficulty, " +
            "count(s.id) as submissionCount, count(case when s.status = 'ACCEPTED' then s.id end) as acceptedSubmissionCount " +
            "from problems p join submissions s on s.problem_id = p.id group by p.id, p.title, p.difficulty " +
            "order by submissionCount desc, p.id asc", nativeQuery = true)
    List<ProblemAttemptView> findMostAttempted(Pageable pageable);

    interface DifficultyCountView {
        String getDifficulty();
        Long getProblemCount();
    }

    interface ProblemAttemptView {
        Long getProblemId();
        String getTitle();
        String getDifficulty();
        Long getSubmissionCount();
        Long getAcceptedSubmissionCount();
    }
}
