package rw.auca.terra_trust.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import rw.auca.terra_trust.domain.PlotApplication;
import rw.auca.terra_trust.domain.PlotApplicationStatus;
import rw.auca.terra_trust.repository.PlotApplicationRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.time.LocalDate;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlotApplicationService {
    private final PlotApplicationRepository repository;

    public PlotApplicationService(PlotApplicationRepository repository) {
        this.repository = repository;
    }

    public PlotApplication save(PlotApplication app) { 
        return repository.save(app); 
    }
    public List<PlotApplication> findAll() { 
        return repository.findAll(); 
    }
    public Optional<PlotApplication> findById(UUID id) { 
        return repository.findById(id); 
    }
    public void delete(UUID id) { 
        repository.deleteById(id); 
    }

    public List<PlotApplication> findByStatus (PlotApplicationStatus status) {
        return repository.findByStatusOrderByApplicationDateAsc(status);
    }

    public List<PlotApplication> findBetween(LocalDate start, LocalDate  end) {
        return repository.findByApplicationDateBetweenOrderByApplicationDateAsc(start, end);
    }

    public String saveSafe(PlotApplication app) {
        if (app.getApplicationDate() == null) return "PAST_DATE_ERROR";
        if (app.getApplicationDate().isBefore(LocalDate.now())) return "PAST_DATE_ERROR";
        if (app.getLandOfficer() == null) return "OFFICER_BUSY_ERROR";

        if(repository.existsByLandOfficerAndApplicationDateAndStatusNot(
                app.getLandOfficer(), 
                app.getApplicationDate(), 
                PlotApplicationStatus.REJECTED)) {
            return "OFFICER_BUSY_ERROR";
        }

        app.setStatus(PlotApplicationStatus.SUBMITTED);
        repository.save(app);
        return "SUCCESS";
    }

    public Page<PlotApplication> findPage(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public List<Object[]> countApplicationsByStatus() {
        return repository.countApplicationsByStatus();
    }

    @Transactional
    public int cancelDay(UUID officerId, LocalDate date) {
        return repository.cancelApplications(officerId, date);
    }
}