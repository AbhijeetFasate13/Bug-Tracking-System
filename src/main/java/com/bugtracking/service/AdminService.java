package com.bugtracking.service;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.bugtracking.dto.ProjectAssignmentRequestDto;
import com.bugtracking.dto.ProjectAssignmentResponseDto;
import com.bugtracking.entity.Bug;
import com.bugtracking.entity.Project;
import com.bugtracking.entity.TestEngineer;
import com.bugtracking.entity.User;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.repository.IBugRepository;
import com.bugtracking.repository.IProjectRepository;
import com.bugtracking.repository.ITestEngineerRepository;
import com.bugtracking.repository.IUserRepository;
import com.bugtracking.util.BugStatus;
import com.bugtracking.util.UserRole;

import jakarta.transaction.Transactional;

@Service
public class AdminService implements IAdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);

    private final IUserRepository userRepository;
    private final IProjectRepository projectRepository;
    private final IBugRepository bugRepository;
    private final ITestEngineerRepository testEngineerRepository;

    public AdminService(IUserRepository userRepository, IProjectRepository projectRepository,
                       IBugRepository bugRepository, ITestEngineerRepository testEngineerRepository) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.bugRepository = bugRepository;
        this.testEngineerRepository = testEngineerRepository;
    }

    @Override
    public List<Project> getAllProjects() {
        logger.info("Fetching all projects");
        List<Project> projects = projectRepository.findAll();
        logger.debug("Total projects found: {}", projects.size());
        return projects;
    }

    @Override
    public Project getProjectById(Integer projectId) throws BugTrackingException {
        logger.info("Fetching project by ID: {}", projectId);
        return projectRepository.findById(projectId).orElseThrow(() -> {
            logger.error("Project not found with ID: {}", projectId);
            return new BugTrackingException("Project not found");
        });
    }

    @Override
    public User getDeveloperById(Integer userId) throws BugTrackingException {
        logger.info("Fetching developer by user ID: {}", userId);
        User user = userRepository.findById(userId).orElseThrow(() -> {
            logger.error("User not found with ID: {}", userId);
            return new BugTrackingException("User not found");
        });

        if (!user.getUserRole().equalsIgnoreCase(UserRole.DEVELOPER.getValue())) {
            logger.warn("User ID {} is not a Developer", userId);
            throw new BugTrackingException("User is not a Developer");
        }

        logger.debug("Developer found: {}", user.getUserName());
        return user;
    }

    @Override
    public User getTesterById(Integer userId) throws BugTrackingException {
        logger.info("Fetching tester by user ID: {}", userId);
        TestEngineer tester = testEngineerRepository.findById(userId).orElseThrow(() -> {
            logger.error("Tester not found with ID: {}", userId);
            return new BugTrackingException("Tester not found");
        });

        return tester;
    }

    @Override
    public String updateDeveloper(Integer userId, String newName) throws BugTrackingException {
        logger.info("Updating developer name for user ID: {}", userId);
        User developer = userRepository.findById(userId).orElseThrow(() -> {
            logger.error("Developer not found with ID: {}", userId);
            return new BugTrackingException("Developer not found");
        });

        if (!developer.getUserRole().equalsIgnoreCase(UserRole.DEVELOPER.getValue())) {
            logger.warn("User ID {} is not a Developer", userId);
            throw new BugTrackingException("User is not a Developer");
        }

        developer.setUserName(newName);
        userRepository.save(developer);
        logger.debug("Developer name updated to '{}' for user ID: {}", newName, userId);
        return "Developer updated successfully";
    }

    @Override
    public String updateTester(Integer userId, String newName) throws BugTrackingException {
        logger.info("Updating tester name for user ID: {}", userId);

        TestEngineer tester = testEngineerRepository.findById(userId).orElseThrow(() -> {
            logger.error("Tester not found with ID: {}", userId);
            return new BugTrackingException("Tester not found");
        });

        tester.setUserName(newName);
        testEngineerRepository.save(tester);

        logger.debug("Tester name updated to '{}' for user ID: {}", newName, userId);
        return "Tester updated successfully";
    }

    @Override
    @Transactional
    public String deleteProject(Integer projectId) throws BugTrackingException {
        logger.info("Deleting project with ID: {}", projectId);
        Project project = projectRepository.findById(projectId).orElseThrow(() -> {
            logger.error("Project not found with ID: {}", projectId);
            return new BugTrackingException("Project not found");
        });

        if (project.getAssignedUsers() != null) {
            project.getAssignedUsers().forEach(user -> {
                if (user.getAssignedProjects() != null) {
                    user.getAssignedProjects().remove(project);
                }
            });
            project.getAssignedUsers().clear();
        }

        if (project.getDeveloperList() != null) {
            project.getDeveloperList().forEach(dev -> {
                if (dev.getDeveloperProjects() != null) {
                    dev.getDeveloperProjects().remove(project);
                }
            });
            project.getDeveloperList().clear();
        }

        if (project.getTestEngineerList() != null) {
            project.getTestEngineerList().forEach(tester -> {
                if (tester.getProjects() != null) {
                    tester.getProjects().remove(project);
                }
            });
            project.getTestEngineerList().clear();
        }

        projectRepository.delete(project);
        logger.debug("Project deleted successfully: {}", projectId);
        return "Project deleted successfully";
    }

    @Override
    public ProjectAssignmentResponseDto assignProject(ProjectAssignmentRequestDto dto) throws BugTrackingException {
        logger.info("Assigning project ID {} by admin ID {}", dto.getProjectId(), dto.getAdminId());

        User admin = userRepository.findById(dto.getAdminId()).orElseThrow(() -> {
            logger.error("Admin not found with ID: {}", dto.getAdminId());
            return new BugTrackingException("Admin not found");
        });

        Project project = projectRepository.findById(dto.getProjectId()).orElseThrow(() -> {
            logger.error("Project not found with ID: {}", dto.getProjectId());
            return new BugTrackingException("Project not found");
        });

        List<User> developers = userRepository.findAllById(dto.getDeveloperIds());
        if (developers.isEmpty()) {
            logger.warn("No valid developers found for assignment");
            throw new BugTrackingException("No valid developer found");
        }

        List<TestEngineer> testers = testEngineerRepository.findAllById(dto.getTestEngineerIds());
        if (testers.isEmpty()) {
            logger.warn("No valid test engineers found for assignment");
            throw new BugTrackingException("No valid test engineer found");
        }

        project.setDeveloperList(developers);
        project.setTestEngineerList(testers);

        List<User> assignedUsers = developers.stream().collect(Collectors.toList());
        assignedUsers.addAll(testers);
        project.setAssignedUsers(assignedUsers);

        project.setCreatedBy(admin);
        Project updatedProject = projectRepository.save(project);
        logger.debug("Project assignment updated successfully for project ID: {}", updatedProject.getProjectId());

        ProjectAssignmentResponseDto response = new ProjectAssignmentResponseDto();
        response.setProjectId(updatedProject.getProjectId());
        response.setStatus(updatedProject.getStatus());
        response.setCreatedByAdminId(admin.getUserId());
        response.setDeveloperIds(developers.stream().map(User::getUserId).collect(Collectors.toList()));
        response.setTestEngineerIds(testers.stream().map(TestEngineer::getUserId).collect(Collectors.toList()));

        return response;
    }

    @Override
    @Transactional
    public String deleteDeveloper(Integer developerId) throws BugTrackingException {
        logger.info("Attempting to delete developer with ID: {}", developerId);

        User developer = userRepository.findById(developerId).orElseThrow(() -> {
            logger.error("Developer not found with ID: {}", developerId);
            return new BugTrackingException("Developer not found");
        });

        if (!developer.getUserRole().equalsIgnoreCase(UserRole.DEVELOPER.getValue())) {
            logger.warn("User ID {} is not a Developer", developerId);
            throw new BugTrackingException("User is not a Developer");
        }

        List<Bug> assignedBugs = bugRepository.findByAssignedTo_UserId(developerId);
        for (Bug bug : assignedBugs) {
            BugStatus status = bug.getStatus();
            if (!(status == BugStatus.IN_PROGRESS || status == BugStatus.DEVDONE)) {
                logger.warn("Bug ID {} blocks deletion due to status: {}", bug.getBugId(), status);
                throw new BugTrackingException("Cannot delete developer: Bug ID " + bug.getBugId() + " is not resolved or in progress");
            }
        }

        if (developer.getDeveloperProjects() != null) {
            developer.getDeveloperProjects().forEach(project -> project.getDeveloperList().remove(developer));
            developer.getDeveloperProjects().clear();
        }

        if (developer.getAssignedProjects() != null) {
            developer.getAssignedProjects().forEach(project -> project.getAssignedUsers().remove(developer));
            developer.getAssignedProjects().clear();
        }

        userRepository.delete(developer);
        logger.info("Developer with ID {} deleted successfully", developerId);
        return "Developer deleted successfully";
    }

    @Override
    @Transactional
    public String deleteTester(Integer testerId) throws BugTrackingException {
        logger.info("Attempting to delete tester with ID: {}", testerId);

        TestEngineer tester = testEngineerRepository.findById(testerId).orElseThrow(() -> {
            logger.error("Tester not found with ID: {}", testerId);
            return new BugTrackingException("Tester not found");
        });

        if (!tester.getUserRole().equalsIgnoreCase(UserRole.TEST_ENGINEER.getValue())) {
            logger.warn("User ID {} is not a Tester", testerId);
            throw new BugTrackingException("User is not a Tester");
        }

        List<Bug> createdBugs = bugRepository.findByCreatedBy_UserId(testerId);
        for (Bug bug : createdBugs) {
            BugStatus status = bug.getStatus();
            if (status != BugStatus.CLOSED) {
                logger.warn("Bug ID {} blocks deletion due to status: {}", bug.getBugId(), status);
                throw new BugTrackingException("Cannot delete tester: Bug ID " + bug.getBugId() + " is not closed");
            }
        }

        if (tester.getAssignedProjects() != null) {
            tester.getAssignedProjects().forEach(project -> project.getAssignedUsers().remove(tester));
            tester.getAssignedProjects().clear();
        }

        if (tester.getProjects() != null) {
            tester.getProjects().forEach(project -> project.getTestEngineerList().remove(tester));
            tester.getProjects().clear();
        }

        testEngineerRepository.delete(tester);
        logger.info("Tester with ID {} deleted successfully", testerId);
        return "Tester deleted successfully";
    }
}