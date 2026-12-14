//package org.example.backend.demo;
//
//import jakarta.persistence.EntityManager;
//import jakarta.persistence.PersistenceContext;
//import org.example.backend.model.Judging;
//import org.example.backend.model.enums.Grade;
//import org.example.backend.model.show.DogShowing;
//import org.example.backend.model.show.JudgingBlock;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.boot.context.event.ApplicationReadyEvent;
//import org.springframework.context.event.EventListener;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.Duration;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.concurrent.ThreadLocalRandom;
//
///**
// * Dev-only "live" simulator. Flytter planen så "nu" ligger et par minutter inde i
// * ringens dag, og drysser derefter Judging-rækker ind i takt med at tiden går.
// * Frontend poller allerede /api/delays/..., så det ser live ud uden andre ændringer.
// */
//@Component
//@ConditionalOnProperty(name = "demo.live-simulation.enabled", havingValue = "true")
//public class LiveScheduleSimulator {
//
//    private static final Logger log = LoggerFactory.getLogger(LiveScheduleSimulator.class);
//    private static final Duration PRE_ROLL = Duration.ofMinutes(70);
//    private static final int MAX_JITTER_SECONDS = 150;
//
//    @PersistenceContext
//    private EntityManager em;
//
//    @EventListener(ApplicationReadyEvent.class)
//    @Transactional
//    public void shiftAndPreJudge() {
//        List<JudgingBlock> blocks = em.createQuery(
//                "select b from JudgingBlock b where b.plannedStart is not null order by b.plannedStart",
//                JudgingBlock.class).getResultList();
//        if (blocks.isEmpty()) {
//            log.warn("LiveScheduleSimulator: ingen blokke at simulere");
//            return;
//        }
//
//        LocalDate showDay = blocks.get(0).getRing().getShowDay().getShowDate();
//        LocalDateTime ringStart = LocalDateTime.of(showDay, blocks.get(0).getPlannedStart());
//        LocalDateTime target    = LocalDateTime.now().minus(PRE_ROLL);
//        Duration delta          = Duration.between(ringStart, target);
//
//        log.info("LiveScheduleSimulator: skyder dagen {} min ({} -> {})",
//                delta.toMinutes(), ringStart, target);
//
//        for (JudgingBlock b : blocks) {
//            b.setPlannedStart(b.getPlannedStart().plus(delta));
//            if (b.getActualStart() != null) b.setActualStart(b.getActualStart().plus(delta));
//        }
//        for (DogShowing s : em.createQuery("select s from DogShowing s", DogShowing.class).getResultList()) {
//            if (s.getPlannedEntrance() != null) s.setPlannedEntrance(s.getPlannedEntrance().plus(delta));
//            if (s.getActualEntrance() != null) s.setActualEntrance(s.getActualEntrance().plus(delta));
//        }
//        for (Judging j : em.createQuery("select j from Judging j", Judging.class).getResultList()) {
//            if (j.getJudgedAt() != null) j.setJudgedAt(j.getJudgedAt().plus(delta));
//        }
//        em.flush();
//
//        advance(); // bedøm alt der allerede er "fortid" efter forskydningen
//    }
//
//    @Scheduled(fixedDelay = 15_000)
//    @Transactional
//    public void advance() {
//        LocalDateTime now = LocalDateTime.now();
//        List<DogShowing> due = em.createQuery("""
//                select s from DogShowing s
//                where not exists (select 1 from Judging j where j.dogShowing = s)
//                  and s.absent = false
//                order by s.plannedEntrance
//                """, DogShowing.class).getResultList();
//
//        int judged = 0;
//        for (DogShowing s : due) {
//            LocalDate day = s.getJudgingBlock().getRing().getShowDay().getShowDate();
//            LocalDateTime planned = LocalDateTime.of(day, s.getPlannedEntrance());
//            if (planned.isAfter(now)) break;
//
//            Judging j = new Judging();
//            j.setDogShowing(s);
//            j.setGrade(Grade.EXCELLENT);
//            j.setJudgedAt(planned.plusSeconds(ThreadLocalRandom.current().nextInt(MAX_JITTER_SECONDS)));
//            // hvis Judging kræver en dommer: sæt fra blokkens StaffAssignment(dommer)
//            em.persist(j);
//            judged++;
//        }
//        if (judged > 0) log.info("LiveScheduleSimulator: bedømte {} hund(e)", judged);
//    }
//}