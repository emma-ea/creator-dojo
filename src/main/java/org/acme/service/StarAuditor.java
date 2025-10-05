package org.acme.service;

import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.acme.entity.Commitment;
import org.acme.entity.User;
import org.acme.entity.UserCommitment;
import org.acme.entity.enums.Frequency;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class StarAuditor {

    private final Logger logger = LoggerFactory.getLogger(StarAuditor.class);

    // frequency - daily, weekly, ...

    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void runDailyAudit() {

        logger.info("Running daily audit {}", LocalDate.now());

        List<UserCommitment> dailyCommits = UserCommitment.findByFrequency(Frequency.DAILY);
        List<UserCommitment> todayCommits = dailyCommits.stream().filter((t) -> t.getLastPostedDate().equals(LocalDate.now())).toList();
        List<UserCommitment> failedCommits = dailyCommits.stream().filter((t) -> !t.getLastPostedDate().equals(LocalDate.now())).toList();

        logger.info("Total commits daily: {} today: {} failed: {}", dailyCommits.size(), todayCommits.size(), failedCommits.size());

        todayCommits.forEach((c) -> {
            c.setStarsEarned(c.getStarsEarned() + 1);
            c.persist();
            User user = c.getUser();
            user.setStars(user.getStars() + 1);
            user.persist();
        });

        failedCommits.forEach((c) -> {
            c.setMissedCount(c.getMissedCount() + 1);
            c.persist();
        });

        logger.info("Daily audit completed");
    }

    public void runWeekyAudit() {}

    public void runBiWeekyAudit() {}

}
