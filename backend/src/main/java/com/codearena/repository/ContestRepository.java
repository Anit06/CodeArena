package com.codearena.repository;
import com.codearena.entity.Contest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
public interface ContestRepository extends JpaRepository<Contest, Long>, JpaSpecificationExecutor<Contest> {
    @Query(value = "select c.id as contestId, c.title as title, count(distinct cp.id) as participantCount, " +
            "count(distinct s.id) as submissionCount, " +
            "count(distinct case when s.status = 'ACCEPTED' then s.id end) as acceptedSubmissionCount " +
            "from contests c left join contest_participants cp on cp.contest_id = c.id " +
            "left join submissions s on s.contest_id = c.id group by c.id, c.title, c.starts_at " +
            "order by c.starts_at desc, c.id desc", nativeQuery = true)
    List<ContestAnalyticsView> findContestAnalytics(Pageable pageable);

    interface ContestAnalyticsView {
        Long getContestId();
        String getTitle();
        Long getParticipantCount();
        Long getSubmissionCount();
        Long getAcceptedSubmissionCount();
    }
}
