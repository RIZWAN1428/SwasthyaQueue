package com.swasthyaqueue.backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.swasthyaqueue.backend.entity.Role;
import com.swasthyaqueue.backend.entity.Staff;
import com.swasthyaqueue.backend.repository.StaffRepository;

@Component 
public class DataSeeder implements CommandLineRunner{
    
    @Autowired 
    private StaffRepository staffRepository;

    @Autowired 
    private PasswordEncoder passwordEncoder;

    @Value("${admin.username:admin}")
    private String adminUsername;

    @Value("${admin.password:admin123}")
    private String adminPassword;

    @Value("${admin.hospital-id:1}")
    private Long adminHospitalId;

    public DataSeeder(StaffRepository staffRepository, PasswordEncoder passwordEncoder) {
        this.staffRepository = staffRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args){
        if(!staffRepository.existsByUserName("admin")){
            Staff admin = new Staff("admin", passwordEncoder.encode("admin123"), 1L);
            admin.setRole(Role.ADMIN);
            staffRepository.save(admin);
            System.out.println(">>> Seed admin created: admin / admin123");
        }
    } 

}
