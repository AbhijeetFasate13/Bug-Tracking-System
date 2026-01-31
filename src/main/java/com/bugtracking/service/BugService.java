package com.bugtracking.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.bugtracking.dto.BugRequestDto;
import com.bugtracking.dto.BugResponseDto;
import com.bugtracking.entity.Bug;
import com.bugtracking.entity.Project;
import com.bugtracking.entity.User;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.mapper.EntityMapper;
import com.bugtracking.repository.IBugRepository;
import com.bugtracking.repository.IProjectRepository;
import com.bugtracking.repository.IUserRepository;
import com.bugtracking.util.BugStatus;
import com.bugtracking.util.Severity;

@Service
public class BugService implements IBugService {

    private static final Logger logger = LoggerFactory.getLogger(BugService.class);

    private final IUserRepository userRepository;
    private final IProjectRepository projectRepository;
    private final IBugRepository bugRepository;
    private final EntityMapper entityMapper;

    public BugService(IUserRepository userRepository, IProjectRepository projectRepository,
                     IBugRepository bugRepository, EntityMapper entityMapper) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.bugRepository = bugRepository;
        this.entityMapper = entityMapper;
    }

    private BugResponseDto convertToResponseDto(Bug bug) {
        logger.debug("Mapping Bug entity to BugResponse DTO");
        BugResponseDto dto = new BugResponseDto();
        dto.setBugId(bug.getBugId());
        dto.setBugTitle(bug.getBugTitle());
        dto.setStatus(bug.getStatus().name());
        dto.setSeverity(bug.getSeverity().name());
        dto.setProjectName(bug.getProject().getProjectName());
        dto.setAssignedTo(bug.getAssignedTo() != null ? bug.getAssignedTo().getUserId() : null);
        dto.setCreatedBy(bug.getCreatedBy().getUserId());
        return dto;
    }

    private List<BugResponseDto> convertToResponseList(List<Bug> bugs) {
        return bugs.stream().map(this::convertToResponseDto).collect(Collectors.toList());
    }

    @Override
    public BugResponseDto createBug(BugRequestDto bugDTO) throws BugTrackingException {
        logger.info("Creating new bug: {}", bugDTO.getBugTitle());

        Bug bug = entityMapper.map(bugDTO, Bug.class);

        User createdBy = userRepository.findById(bugDTO.getCreatedbyId()).orElseThrow(() -> {
            logger.error("CreatedBy user not found: {}", bugDTO.getCreatedbyId());
            return new BugTrackingException("CreatedBy user not found");
        });

        User assignedTo = userRepository.findById(bugDTO.getAssignedtoId()).orElseThrow(() -> {
            logger.error("AssignedTo user not found: {}", bugDTO.getAssignedtoId());
            return new BugTrackingException("AssignedTo user not found");
        });

        Project project = projectRepository.findById(bugDTO.getProjectId()).orElseThrow(() -> {
            logger.error("Project not found: {}", bugDTO.getProjectId());
            return new BugTrackingException("Project not found");
        });

        bug.setCreatedBy(createdBy);
        bug.setAssignedTo(assignedTo);
        bug.setProject(project);
        bug.setStartDate(LocalDate.now());
        bug.setLastUpdatedDate(LocalDate.now());

        Bug savedBug = bugRepository.save(bug);
        logger.debug("Bug created successfully with ID: {}", savedBug.getBugId());

        return convertToResponseDto(savedBug);
    }

    @Override
    public BugResponseDto updateBug(BugRequestDto bugDTO) throws BugTrackingException {
        logger.info("Updating bug with ID: {}", bugDTO.getBugId());

        Bug existingBug = bugRepository.findById(bugDTO.getBugId()).orElseThrow(() -> {
            logger.error("Bug not found: {}", bugDTO.getBugId());
            return new BugTrackingException("Bug not found");
        });

        Bug bug = entityMapper.map(bugDTO, Bug.class);
        bug.setBugId(existingBug.getBugId());
        bug.setStartDate(existingBug.getStartDate());
        bug.setLastUpdatedDate(LocalDate.now());

        User createdBy = userRepository.findById(bugDTO.getCreatedbyId()).orElseThrow(() -> {
            logger.error("CreatedBy user not found: {}", bugDTO.getCreatedbyId());
            return new BugTrackingException("CreatedBy user not found");
        });

        User assignedTo = userRepository.findById(bugDTO.getAssignedtoId()).orElseThrow(() -> {
            logger.error("AssignedTo user not found: {}", bugDTO.getAssignedtoId());
            return new BugTrackingException("AssignedTo user not found");
        });

        Project project = projectRepository.findById(bugDTO.getProjectId()).orElseThrow(() -> {
            logger.error("Project not found: {}", bugDTO.getProjectId());
            return new BugTrackingException("Project not found");
        });

        bug.setCreatedBy(createdBy);
        bug.setAssignedTo(assignedTo);
        bug.setProject(project);

        Bug updatedBug = bugRepository.save(bug);
        logger.debug("Bug updated successfully: {}", updatedBug.getBugId());

        return convertToResponseDto(updatedBug);
    }

    @Override
    public BugResponseDto findBugById(Integer bugId) throws BugTrackingException {
        logger.info("Fetching bug by ID: {}", bugId);
        return bugRepository.findById(bugId).map(this::convertToResponseDto).orElseThrow(() -> {
            logger.error("Bug not found: {}", bugId);
            return new BugTrackingException("Bug not found");
        });
    }

    @Override
    public List<BugResponseDto> findAllBugs() {
        logger.info("Fetching all bugs");
        return convertToResponseList(bugRepository.findAll());
   }

    @Override
    public List<BugResponseDto> findAllBugsByProjectId(Integer projectId) {
        logger.info("Fetching bugs for project ID: {}", projectId);
        return convertToResponseList(bugRepository.findByProject_ProjectId(projectId));
    }

    @Override
    public List<BugResponseDto> findBugsAssignedToDeveloper(Integer devId) {
        logger.info("Fetching bugs assigned to developer ID: {}", devId);
        return convertToResponseList(bugRepository.findByAssignedTo_UserId(devId));
    }

    @Override
    public List<BugResponseDto> findBugsAssignedToDeveloperByStatus(Integer devId, String status) {
        logger.info("Fetching bugs for developer ID {} with status {}", devId, status);
        return convertToResponseList(
                bugRepository.findByAssignedTo_UserIdAndStatus(devId, BugStatus.valueOf(status.toUpperCase())));
    }

    @Override
    public List<BugResponseDto> findBugsByStatus(String status) {
        logger.info("Fetching bugs by status: {}", status);
        return convertToResponseList(bugRepository.findByStatus(BugStatus.valueOf(status.toUpperCase())));
    }

    @Override
    public List<BugResponseDto> findBugsBySeverity(String severity) {
        logger.info("Fetching bugs by severity: {}", severity);
        return convertToResponseList(bugRepository.findBySeverity(Severity.valueOf(severity.toUpperCase())));
    }

    @Override
    public List<BugResponseDto> findBugsByDate(LocalDate date) {
        logger.info("Fetching bugs by start date: {}", date);
        return convertToResponseList(bugRepository.findByStartDate(date));
    }

    @Override
    public List<BugResponseDto> findBugsByDevIdAndDate(Integer devId, LocalDate startDate, LocalDate endDate) {
        logger.info("Fetching bugs for developer ID {} between {} and {}", devId, startDate, endDate);
        return convertToResponseList(bugRepository.findByAssignedTo_UserIdAndStartDateBetween(devId, startDate, endDate));
    }

    @Override
    public List<BugResponseDto> findBugsCreatedByTestEngineer(Integer testEngId) {
        logger.info("Fetching bugs created by test engineer ID: {}", testEngId);
        return convertToResponseList(bugRepository.findByCreatedBy_UserId(testEngId));
    }

    @Override
    public List<BugResponseDto> findBugsByProjectIdAndDevId(Integer projectId, Integer devId) {
        logger.info("Fetching bugs for project ID {} assigned to developer ID {}", projectId, devId);
        return convertToResponseList(bugRepository.findByProject_ProjectIdAndAssignedTo_UserId(projectId, devId));
    }

    @Override
    public List<BugResponseDto> findBugsByProjectIdAndTestEngId(Integer projectId, Integer testEngId) {
        logger.info("Fetching bugs for project ID {} created by test engineer ID {}", projectId, testEngId);
        return convertToResponseList(bugRepository.findByProject_ProjectIdAndCreatedBy_UserId(projectId, testEngId));
    }

    @Override
    public BugResponseDto updateBugStatus(BugRequestDto bugDto) {
        logger.info("Updating status for bug ID: {}", bugDto.getBugId());

        Bug bug = bugRepository.findById(bugDto.getBugId()).orElseThrow(() -> {
            logger.error("Bug not found with ID: {}", bugDto.getBugId());
            return new RuntimeException("Bug not found with ID: " + bugDto.getBugId());
        });

        BugStatus newStatus = BugStatus.valueOf(bugDto.getStatus());
        bug.setStatus(newStatus);
        bug.setLastUpdatedDate(LocalDate.now());

        Bug updatedBug = bugRepository.save(bug);
        logger.debug("Bug status updated to '{}' for bug ID: {}", newStatus, updatedBug.getBugId());

        return convertToResponseDto(updatedBug);
    }
}