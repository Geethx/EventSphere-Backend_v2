package com.eventsphere.tenantadmin.faculties.application.command;

import com.eventsphere.publicapi.tenants.entity.Faculty;
import com.eventsphere.publicapi.tenants.repository.FacultyRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/**
 * CQRS Command: Soft-deactivates (or hard-deletes) a faculty entry.
 * Uses soft deactivation (active = false) so historical data referencing
 * the faculty name is not orphaned.
 */
@Service
public class DeleteFacultyCommandHandler {

    private final FacultyRepository facultyRepository;

    public DeleteFacultyCommandHandler(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
    }

    @Transactional
    public void handle(UUID facultyId, UUID tenantId) {
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Faculty not found"));

        // Enforce tenant isolation
        if (!tenantId.equals(faculty.getTenant().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "This faculty does not belong to your institution");
        }

        // Soft delete: mark inactive instead of physically removing
        faculty.setActive(false);
        facultyRepository.save(faculty);
    }
}
