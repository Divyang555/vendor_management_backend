package vendor_management.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import vendor_management.dto.ChangePasswordRequestDTO;
import vendor_management.dto.ProfileResponseDTO;
import vendor_management.dto.UpdateProfileRequestDTO;
import vendor_management.entity.Employee;
import vendor_management.entity.Role;
import vendor_management.entity.User;
import vendor_management.entity.Vendor;
import vendor_management.repository.EmployeeRepository;
import vendor_management.repository.UserRepository;
import vendor_management.repository.VendorRepository;

@Service
public class ProfileService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private VendorRepository vendorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public ProfileResponseDTO getProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));

        ProfileResponseDTO response = new ProfileResponseDTO();
        response.setUsername(user.getUsername());
        response.setRole(user.getRole().name());

        if (user.getRole() == Role.ADMIN) {
            return response;
        } else if (user.getRole() == Role.VENDOR) {
            Vendor vendor = vendorRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Vendor profile not found for user: " + username));

            response.setVendorId(vendor.getId());
            response.setVendorCode(vendor.getVendorCode());
            response.setVendorName(vendor.getVendorName());
            response.setCompanyName(vendor.getCompany_name());
            response.setEmail(vendor.getEmail());
            response.setMobile(vendor.getMobile());
            response.setGstNumber(vendor.getGstNumber());
            response.setAddress(vendor.getAddress());
            response.setCreatedDate(vendor.getCreatedDate());
            response.setActive(vendor.getActive());

            return response;
        } else {
            // EMPLOYEE or USER role
            Employee employee = employeeRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Employee profile not found for user: " + username));

            response.setEmployeeId(employee.getId());
            response.setEmployeeCode(employee.getEmployeeCode());
            response.setFirstName(employee.getFirstName());
            response.setLastName(employee.getLastName());
            response.setEmail(employee.getEmail());
            response.setMobile(employee.getMobile());
            response.setDepartment(employee.getDepartment());
            response.setDesignation(employee.getDesignation());
            response.setJoiningDate(employee.getJoiningDate());
            response.setSalary(employee.getSalary());
            response.setProfileImageUrl(employee.getProfileImageUrl());
            response.setCreatedDate(employee.getCreatedDate());
            response.setActive(employee.getActive());

            return response;
        }
    }

    public ProfileResponseDTO updateProfile(String username, UpdateProfileRequestDTO request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));

        if (user.getRole() == Role.VENDOR) {
            Vendor vendor = vendorRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Vendor profile not found for user: " + username));

            if (request.getVendorName() != null && !request.getVendorName().isBlank()) {
                vendor.setVendorName(request.getVendorName());
            }
            if (request.getCompanyName() != null && !request.getCompanyName().isBlank()) {
                vendor.setCompany_name(request.getCompanyName());
            }
            if (request.getEmail() != null && !request.getEmail().isBlank()) {
                vendor.setEmail(request.getEmail());
            }
            if (request.getMobile() != null && !request.getMobile().isBlank()) {
                vendor.setMobile(request.getMobile());
            }
            if (request.getGstNumber() != null && !request.getGstNumber().isBlank()) {
                vendor.setGstNumber(request.getGstNumber());
            }
            if (request.getAddress() != null && !request.getAddress().isBlank()) {
                vendor.setAddress(request.getAddress());
            }

            vendorRepository.save(vendor);
        } else if (user.getRole() == Role.USER) {
            Employee employee = employeeRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Employee profile not found for user: " + username));

            if (request.getFirstName() != null && !request.getFirstName().isBlank()) {
                employee.setFirstName(request.getFirstName());
            }
            if (request.getLastName() != null && !request.getLastName().isBlank()) {
                employee.setLastName(request.getLastName());
            }
            if (request.getEmail() != null && !request.getEmail().isBlank()) {
                employee.setEmail(request.getEmail());
            }
            if (request.getMobile() != null && !request.getMobile().isBlank()) {
                employee.setMobile(request.getMobile());
            }
            if (request.getDepartment() != null && !request.getDepartment().isBlank()) {
                employee.setDepartment(request.getDepartment());
            }
            if (request.getDesignation() != null && !request.getDesignation().isBlank()) {
                employee.setDesignation(request.getDesignation());
            }
            if (request.getProfileImageUrl() != null && !request.getProfileImageUrl().isBlank()) {
                employee.setProfileImageUrl(request.getProfileImageUrl());
            }

            employeeRepository.save(employee);
        }

        return getProfile(username);
    }

    public void changePassword(String username, ChangePasswordRequestDTO request) {
        if (request.getCurrentPassword() == null || request.getCurrentPassword().isBlank()) {
            throw new IllegalArgumentException("Current password is required");
        }
        if (request.getNewPassword() == null || request.getNewPassword().isBlank()) {
            throw new IllegalArgumentException("New password is required");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}
