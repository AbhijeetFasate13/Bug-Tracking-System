package com.bugtracking.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bugtracking.dto.BugRequestDto;
import com.bugtracking.dto.BugResponseDto;
import com.bugtracking.entity.Bug;
import com.bugtracking.entity.Project;
import com.bugtracking.entity.User;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.repository.IBugRepository;
import com.bugtracking.repository.IProjectRepository;
import com.bugtracking.repository.IUserRepository;
import com.bugtracking.util.BugStatus;
import com.bugtracking.util.Severity;

@Service
public class BugService implements IBugService {

	private static final Logger logger = LoggerFactory.getLogger(BugService.class);

//	private final IUserRepository userRepo ;
//	private final IProjectRepository projectRepo;
//	private final IBugRepository bugRepo;
//	private final ModelMapper modelMapper;

//	public BugService(IUserRepository userRepo, IProjectRepository projectRepo, IBugRepository bugRepo,
//			ModelMapper modelMapper) {
//		this.userRepo = userRepo;
//		this.projectRepo = projectRepo;
//		this.bugRepo = bugRepo;
//		this.modelMapper = modelMapper;
//	}

	
	@Autowired
	private IUserRepository userRepo;

	@Autowired
	private IProjectRepository projectRepo;

	@Autowired
	private IBugRepository bugRepo;

	@Autowired
	private ModelMapper modelMapper;
	// Converts BugRequestDto to Bug entity
	private Bug convertToEntity(BugRequestDto bugDto) {
		logger.debug("Mapping BugRequestDto to Bug entity");
		return modelMapper.map(bugDto, Bug.class);
	}

	// Converts Bug entity to BugResponseDto
	private BugResponseDto convertToResponseDto(Bug bug) {
		logger.debug("Mapping Bug entity to BugResponseDto");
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

	// Converts a list of Bug entities to a list of BugResponseDto
	private List<BugResponseDto> convertToResponseList(List<Bug> bugs) {
		logger.debug("Converting list of Bug entities to BugResponseDto list");
		return bugs.stream().map(this::convertToResponseDto).collect(Collectors.toList());
	}

	// Creates a new bug entry
	@Override
	public BugResponseDto createBug(BugRequestDto bugDTO) throws BugTrackingException {
		logger.info("Creating new bug: {}", bugDTO.getBugTitle());

		Bug bug = convertToEntity(bugDTO);

		User createdBy = userRepo.findById(bugDTO.getCreatedbyId()).orElseThrow(() -> {
			logger.error("CreatedBy user not found: {}", bugDTO.getCreatedbyId());
			return new BugTrackingException("CreatedBy user not found");
		});

		User assignedTo = userRepo.findById(bugDTO.getAssignedtoId()).orElseThrow(() -> {
			logger.error("AssignedTo user not found: {}", bugDTO.getAssignedtoId());
			return new BugTrackingException("AssignedTo user not found");
		});

		Project project = projectRepo.findById(bugDTO.getProjectId()).orElseThrow(() -> {
			logger.error("Project not found: {}", bugDTO.getProjectId());
			return new BugTrackingException("Project not found");
		});

		bug.setCreatedBy(createdBy);
		bug.setAssignedTo(assignedTo);
		bug.setProject(project);
		bug.setStartDate(LocalDate.now());
		bug.setLastUpdatedDate(LocalDate.now());

		Bug savedBug = bugRepo.save(bug);
		logger.debug("Bug created successfully with ID: {}", savedBug.getBugId());

		return convertToResponseDto(savedBug);
	}

	// Updates an existing bug entry
	@Override
	public BugResponseDto updateBug(BugRequestDto bugDTO) throws BugTrackingException {
		logger.info("Updating bug with ID: {}", bugDTO.getBugId());

		Bug existingBug = bugRepo.findById(bugDTO.getBugId()).orElseThrow(() -> {
			logger.error("Bug not found: {}", bugDTO.getBugId());
			return new BugTrackingException("Bug not found");
		});

		Bug bug = convertToEntity(bugDTO);
		bug.setBugId(existingBug.getBugId());
		bug.setStartDate(existingBug.getStartDate());
		bug.setLastUpdatedDate(LocalDate.now());

		User createdBy = userRepo.findById(bugDTO.getCreatedbyId()).orElseThrow(() -> {
			logger.error("CreatedBy user not found: {}", bugDTO.getCreatedbyId());
			return new BugTrackingException("CreatedBy user not found");
		});

		User assignedTo = userRepo.findById(bugDTO.getAssignedtoId()).orElseThrow(() -> {
			logger.error("AssignedTo user not found: {}", bugDTO.getAssignedtoId());
			return new BugTrackingException("AssignedTo user not found");
		});

		Project project = projectRepo.findById(bugDTO.getProjectId()).orElseThrow(() -> {
			logger.error("Project not found: {}", bugDTO.getProjectId());
			return new BugTrackingException("Project not found");
		});

		bug.setCreatedBy(createdBy);
		bug.setAssignedTo(assignedTo);
		bug.setProject(project);

		Bug updatedBug = bugRepo.save(bug);
		logger.debug("Bug updated successfully: {}", updatedBug.getBugId());

		return convertToResponseDto(updatedBug);
	}

	// Retrieves a bug by its ID
	@Override
	public BugResponseDto findBugById(Integer bugId) throws BugTrackingException {
		logger.info("Fetching bug by ID: {}", bugId);
		return bugRepo.findById(bugId).map(this::convertToResponseDto).orElseThrow(() -> {
			logger.error("Bug not found: {}", bugId);
			return new BugTrackingException("Bug not found");
		});
	}

	// Retrieves all bugs
	@Override
	public List<BugResponseDto> findAllBugs() {
		logger.info("Fetching all bugs");
		return convertToResponseList(bugRepo.findAll());
	}

	// Retrieves all bugs for a specific project
	@Override
	public List<BugResponseDto> findAllBugsByProjectId(Integer projectId) {
		logger.info("Fetching bugs for project ID: {}", projectId);
		return convertToResponseList(bugRepo.findByProject_ProjectId(projectId));
	}

	// Retrieves bugs assigned to a specific developer
	@Override
	public List<BugResponseDto> findBugsAssignedToDeveloper(Integer devId) {
		logger.info("Fetching bugs assigned to developer ID: {}", devId);
		return convertToResponseList(bugRepo.findByAssignedTo_UserId(devId));
	}

	// Retrieves bugs assigned to a developer filtered by status
	@Override
	public List<BugResponseDto> findBugsAssignedToDeveloperByStatus(Integer devId, String status) {
		logger.info("Fetching bugs for developer ID {} with status {}", devId, status);
		return convertToResponseList(
				bugRepo.findByAssignedTo_UserIdAndStatus(devId, BugStatus.valueOf(status.toUpperCase())));
	}

	// Retrieves bugs filtered by status
	@Override
	public List<BugResponseDto> findBugsByStatus(String status) {
		logger.info("Fetching bugs by status: {}", status);
		return convertToResponseList(bugRepo.findByStatus(BugStatus.valueOf(status.toUpperCase())));
	}

	// Retrieves bugs filtered by severity
	@Override
	public List<BugResponseDto> findBugsBySeverity(String severity) {
		logger.info("Fetching bugs by severity: {}", severity);
		return convertToResponseList(bugRepo.findBySeverity(Severity.valueOf(severity.toUpperCase())));
	}

	// Retrieves bugs by their start date
	@Override
	public List<BugResponseDto> findBugsByDate(LocalDate date) {
		logger.info("Fetching bugs by start date: {}", date);
		return convertToResponseList(bugRepo.findByStartDate(date));
	}

	// Retrieves bugs assigned to a developer within a date range
	@Override
	public List<BugResponseDto> findBugsByDevIdAndDate(Integer devId, LocalDate startDate, LocalDate endDate) {
		logger.info("Fetching bugs for developer ID {} between {} and {}", devId, startDate, endDate);
		return convertToResponseList(bugRepo.findByAssignedTo_UserIdAndStartDateBetween(devId, startDate, endDate));
	}

	// Retrieves bugs created by a specific test engineer
	@Override
	public List<BugResponseDto> findBugsCreatedByTestEngineer(Integer testEngId) {
		logger.info("Fetching bugs created by test engineer ID: {}", testEngId);
		return convertToResponseList(bugRepo.findByCreatedBy_UserId(testEngId));
	}

	// Retrieves bugs for a project assigned to a specific developer
	@Override
	public List<BugResponseDto> findBugsByProjectIdAndDevId(Integer projectId, Integer devId) {
		logger.info("Fetching bugs for project ID {} assigned to developer ID {}", projectId, devId);
		return convertToResponseList(bugRepo.findByProject_ProjectIdAndAssignedTo_UserId(projectId, devId));
	}

	// Retrieves bugs for a project created by a specific test engineer
	@Override
	public List<BugResponseDto> findBugsByProjectIdAndTestEngId(Integer projectId, Integer testEngId) {
		logger.info("Fetching bugs for project ID {} created by test engineer ID {}", projectId, testEngId);
		return convertToResponseList(bugRepo.findByProject_ProjectIdAndCreatedBy_UserId(projectId, testEngId));
	}

	// Updates the status of a bug and records the last updated date
	@Override
	public BugResponseDto updateBugStatus(BugRequestDto bugDto) {
		logger.info("Updating status for bug ID: {}", bugDto.getBugId());

		Bug bug = bugRepo.findById(bugDto.getBugId()).orElseThrow(() -> {
			logger.error("Bug not found with ID: {}", bugDto.getBugId());
			return new RuntimeException("Bug not found with ID: " + bugDto.getBugId());
		});

		BugStatus newStatus = BugStatus.valueOf(bugDto.getStatus());
		bug.setStatus(newStatus);
		bug.setLastUpdatedDate(LocalDate.now());

		Bug updatedBug = bugRepo.save(bug);
		logger.debug("Bug status updated to '{}' for bug ID: {}", newStatus, updatedBug.getBugId());

		return convertToResponseDto(updatedBug);
	}

}