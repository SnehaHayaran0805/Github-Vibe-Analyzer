package com.analyzer.githubvibe;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommitLogRepository extends JpaRepository<CommitLog, Long> {
}