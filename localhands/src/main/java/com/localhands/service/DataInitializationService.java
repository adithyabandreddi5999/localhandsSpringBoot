package com.localhands.service;

import com.localhands.model.Partner;
import com.localhands.model.ServiceType;
import com.localhands.repository.PartnerRepository;
import com.localhands.repository.ServiceTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class DataInitializationService implements CommandLineRunner {

    @Autowired
    private ServiceTypeRepository serviceTypeRepository;
    
    @Autowired
    private PartnerRepository partnerRepository;

    @Override
    public void run(String... args) throws Exception {
        initializeServiceTypes();
        initializeSamplePartners();
    }

    private void initializeServiceTypes() {
        if (serviceTypeRepository.count() == 0) {
            System.out.println("Initializing service types...");
            
            ServiceType houseCleaning = new ServiceType();
            houseCleaning.setName("House Cleaning");
            serviceTypeRepository.save(houseCleaning);

            ServiceType plumbing = new ServiceType();
            plumbing.setName("Plumbing");
            serviceTypeRepository.save(plumbing);

            ServiceType electrician = new ServiceType();
            electrician.setName("Electrical Work");
            serviceTypeRepository.save(electrician);

            ServiceType gardening = new ServiceType();
            gardening.setName("Gardening");
            serviceTypeRepository.save(gardening);

            ServiceType carpentry = new ServiceType();
            carpentry.setName("Carpentry");
            serviceTypeRepository.save(carpentry);

            ServiceType painting = new ServiceType();
            painting.setName("Painting");
            serviceTypeRepository.save(painting);

            System.out.println("Service types initialized successfully.");
        }
    }

    @Transactional
    private void initializeSamplePartners() {
        List<ServiceType> services = serviceTypeRepository.findAll();
        if (services.isEmpty()) {
            System.out.println("No services found, skipping partner initialization");
            return;
        }

        System.out.println("Found " + services.size() + " services available");
        
        // Check if we already have partners with services
        List<Partner> existingPartners = partnerRepository.findAll();
        System.out.println("Found " + existingPartners.size() + " existing partners");
        
        for (Partner partner : existingPartners) {
            try {
                System.out.println("Processing partner: " + partner.getName() + " (ID: " + partner.getId() + ")");
                
                // Always assign services to partners, even if they might have some
                Set<ServiceType> partnerServices = new HashSet<>();
                
                // Assign 1-2 random services to each partner
                ServiceType firstService = services.get((int) (Math.random() * services.size()));
                partnerServices.add(firstService);
                
                if (Math.random() > 0.3) { // 70% chance of getting a second service
                    ServiceType secondService;
                    do {
                        secondService = services.get((int) (Math.random() * services.size()));
                    } while (secondService.equals(firstService) && services.size() > 1);
                    partnerServices.add(secondService);
                }
                
                partner.setServices(partnerServices);
                partner.setAvailable(true); // Make sure they're available
                
                Partner savedPartner = partnerRepository.save(partner);
                System.out.println("Successfully assigned services to partner: " + savedPartner.getName() + 
                                 " - Services: " + partnerServices.stream().map(ServiceType::getName).toList());
                
            } catch (Exception e) {
                System.err.println("Error processing partner: " + partner.getName() + " - " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        System.out.println("Partner service initialization completed");
    }
}