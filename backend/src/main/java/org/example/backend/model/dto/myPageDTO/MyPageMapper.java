package org.example.backend.model.dto.myPageDTO;

import org.example.backend.model.Dog;
import org.example.backend.model.Judging;
import org.example.backend.model.dto.judgingDTO.JudgingDTO;
import org.example.backend.model.dto.judgingDTO.JudgingMapper;
import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.Entry;
import org.example.backend.model.show.Ring;
import org.example.backend.model.show.ShowDay;
import org.example.backend.utils.timeEstimation.dto.QueuePosition;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MyPageMapper {
    private final JudgingMapper judgingMapper;

    public MyPageMapper(JudgingMapper judgingMapper) {
        this.judgingMapper = judgingMapper;
    }

    /**
     * @param showing  hundens visning i dag (null, hvis den ikke er sat i en ring)
     * @param position hundens plads i køen (null, hvis bedømt eller uden tidsplan)
     * @param current  tilmeldingen, der bedømmes nu i ringen (null, hvis ukendt)
     */
    public TodayDogDTO toTodayDTO(Entry entry, DogShowing showing, QueuePosition position, Entry current) {
        Dog dog = entry.getDog();
        ShowDay day = entry.getShowDay();
        Ring ring = showing != null ? showing.getJudgingBlock().getRing() : null;
        Judging judging = showing != null ? showing.getJudging() : null;
        JudgingDTO result = judging != null ? judgingMapper.toDTO(judging) : null;

        return new TodayDogDTO(
                dog.getId(),
                dog.getName(),
                dog.getBreed().getName(),
                day.getId(),
                day.getDogShow() != null ? day.getDogShow().getName() : null,
                ring != null ? ring.getId() : null,
                ring != null ? ring.getRingName() : null,
                entry.getCatalogueNumber(),
                entry.getDogClass() != null ? entry.getDogClass().name() : null,
                judging != null,
                current != null ? current.getCatalogueNumber() : null,
                current != null ? current.getDog().getName() : null,
                position != null ? position.dogsAhead() : null,
                position != null ? position.estimatedWait().toMinutes() : null,
                position != null ? position.estimatedStart() : null,
                result
        );
    }

    public DogHistoryDTO toHistoryDTO(Dog dog, List<DogShowing> judgedShowings) {
        List<HistoryJudgingDTO> judgings = judgedShowings.stream()
                .map(this::toHistoryJudgingDTO)
                .toList();
        return new DogHistoryDTO(dog.getId(), dog.getName(), dog.getBreed().getName(), judgings);
    }

    private HistoryJudgingDTO toHistoryJudgingDTO(DogShowing showing) {
        ShowDay day = showing.getEntry().getShowDay();
        Judging judging = showing.getJudging();
        JudgingDTO dto = judgingMapper.toDTO(judging);
        String judgeName = judging.getJudge() != null && judging.getJudge().getStaff() != null
                ? judging.getJudge().getStaff().getStaffName()
                : null;

        return new HistoryJudgingDTO(
                day.getId(),
                day.getDogShow() != null ? day.getDogShow().getName() : null,
                day.getShowDate(),
                showing.getJudgingBlock().getRing().getRingName(),
                judgeName,
                dto.grade(),
                dto.awards(),
                dto.classPlacement(),
                dto.hasCk(),
                dto.critique(),
                dto.judgedAt()
        );
    }
}
