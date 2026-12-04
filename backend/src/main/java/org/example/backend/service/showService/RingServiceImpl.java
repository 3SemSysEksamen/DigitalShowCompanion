package org.example.backend.service.showService;

import jakarta.transaction.Transactional;
import org.example.backend.model.dto.showDTO.RingViewDTO;
import org.example.backend.model.dto.showDTO.RingViewMapper;
import org.example.backend.model.show.ShowDay;
import org.example.backend.exceptions.RingNotFoundException;
import org.example.backend.model.dto.ringDTO.RingMapper;
import org.example.backend.model.dto.ringDTO.RingOverviewDTO;
import org.example.backend.model.dto.staff.JudgeDTO;
import org.example.backend.model.dto.staff.StaffMapper;
import org.example.backend.model.enums.StaffRole;
import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.Ring;
import org.example.backend.repository.DogShowingRepository;
import org.example.backend.repository.RingRepository;
import org.example.backend.repository.StaffAssignmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RingServiceImpl implements RingService {
    private final RingRepository ringRepo;
    private final DogShowingRepository showingRepo;
    private final StaffAssignmentRepository staffAssignmentRepo;
    private final RingMapper ringMapper;
    private final StaffMapper staffMapper;

    private final ShowDayService showDayService;
    private final RingViewMapper ringViewMapper;

    public RingServiceImpl(
            ShowDayService showDayService,
            RingViewMapper ringViewMapper) {

        this.showDayService = showDayService;
        this.ringViewMapper = ringViewMapper;
    public RingServiceImpl(RingRepository ringRepo,
                           DogShowingRepository showingRepo,
                           StaffAssignmentRepository staffAssignmentRepo,
                           RingMapper mapper,
                           StaffMapper staffMapper) {
        this.ringRepo = ringRepo;
        this.showingRepo = showingRepo;
        this.staffAssignmentRepo = staffAssignmentRepo;
        this.ringMapper = mapper;
        this.staffMapper = staffMapper;
    }

    @Override
    @Transactional
    public RingViewDTO findRingViewByShowDayId(int showDayId) {

        ShowDay foundShowDay = showDayService.findShowDayById(showDayId);

        return ringViewMapper.showDayToRingViewDTO(foundShowDay);
    @Transactional(readOnly = true)
    public RingOverviewDTO getRingOverview(int ringId) {
        Ring ring = ringRepo.findById(ringId)
                .orElseThrow(() -> new RingNotFoundException("Ring " + ringId));
        List<DogShowing> showings = showingRepo.findByJudgingBlockRing_Id(ringId);
        List<JudgeDTO> judges = staffAssignmentRepo
                .findByJudgingBlock_Ring_IdAndRole(ringId, StaffRole.dommer)
                .stream()
                .map(staffMapper::toJudgeDTO)
                .toList();
        return ringMapper.mapRingOverviewDTO(ring, showings, judges);
    }
}

