package rw.auca.terra_trust.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rw.auca.terra_trust.domain.PlotApplicationStatus;
import rw.auca.terra_trust.repository.BuyerRepository;
import rw.auca.terra_trust.repository.LandOfficeRepository;
import rw.auca.terra_trust.repository.LandOfficerRepository;
import rw.auca.terra_trust.repository.PlotApplicationRepository;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final BuyerRepository buyers;
    private final LandOfficerRepository officers;
    private final LandOfficeRepository offices;
    private final PlotApplicationRepository apps;

    public DashboardController(BuyerRepository buyers, LandOfficerRepository officers,
                               LandOfficeRepository offices, PlotApplicationRepository apps) {
        this.buyers = buyers;
        this.officers = officers;
        this.offices = offices;
        this.apps = apps;
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("totalBuyers", buyers.count());
        m.put("totalOfficers", officers.count());
        m.put("freeOffices", offices.findFreeOffices().size());
        m.put("totalApplications", apps.count());
        
        for (PlotApplicationStatus s : PlotApplicationStatus.values()) {
            long count = apps.countByStatus(s);
            m.put(s.name().toLowerCase() + "Applications", count);
        }
        return m;
    }
}