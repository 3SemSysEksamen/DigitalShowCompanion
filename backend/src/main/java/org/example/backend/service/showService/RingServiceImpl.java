package org.example.backend.service.showService;

import org.example.backend.model.dto.ringDTO.RingListDTO;
import org.example.backend.model.show.ShowDay;
import org.example.backend.exceptions.RingNotFoundException;
import org.example.backend.model.dto.ringDTO.RingMapper;
import org.example.backend.model.dto.ringDTO.RingDetailsDTO;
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

    public RingServiceImpl(RingRepository ringRepo,
                           DogShowingRepository showingRepo,
                           StaffAssignmentRepository staffAssignmentRepo,
                           RingMapper mapper,
                           StaffMapper staffMapper,
                           ShowDayService showDayService
                           ) {
        this.ringRepo = ringRepo;
        this.showingRepo = showingRepo;
        this.staffAssignmentRepo = staffAssignmentRepo;
        this.ringMapper = mapper;
        this.staffMapper = staffMapper;
        this.showDayService = showDayService;
    }

    @Override
    @Transactional
    public RingListDTO getRingList(int showDayId){

            ShowDay foundShowDay = showDayService.findShowDayById(showDayId);

            return ringMapper.toList(foundShowDay);

    }

    @Transactional(readOnly = true)
    public RingDetailsDTO getRingDetails(int ringId) {
        Ring ring = ringRepo.findById(ringId)
                .orElseThrow(() -> new RingNotFoundException("Ring " + ringId));
        List<DogShowing> showings = showingRepo.findByJudgingBlockRing_Id(ringId);
        List<JudgeDTO> judges = staffAssignmentRepo
                .findByJudgingBlock_Ring_IdAndRole(ringId, StaffRole.dommer)
                .stream()
                .map(staffMapper::toJudgeDTO)
                .distinct()
                .toList();
        return ringMapper.toDetails(ring, showings, judges);
    }

    @Override
    @Transactional(readOnly = true)
    public Ring getRingEntityById(int ringId) {
        return ringRepo.findById(ringId)
                .orElseThrow(() -> new RingNotFoundException("Ring " + ringId));
    }
}

