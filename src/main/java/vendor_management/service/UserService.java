package vendor_management.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import vendor_management.dto.RegisterRequest;
import vendor_management.entity.Role;
import vendor_management.entity.User;
import vendor_management.entity.Vendor;
import vendor_management.repository.UserRepository;
import vendor_management.repository.VendorRepository;

import java.time.LocalDate;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VendorRepository vendorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User register(RegisterRequest request) {
        if (userRepository.findByUsername(
                request.getUsername()).isPresent()) {

            throw new RuntimeException(
                    "Username Already Exists");
        }

        User user = new User();

        user.setUsername(request.getUsername());

        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        // Security Rule: Public self-registration creates VENDOR accounts only.
        // Privileged roles (such as ADMIN or EMPLOYEE) are strictly ignored.
        user.setRole(Role.VENDOR);

        user = userRepository.save(user);

        // Initialize Vendor record for the newly registered vendor account
        Vendor vendor = new Vendor();
        vendor.setUser(user);
        vendor.setVendorName(user.getUsername());
        vendor.setActive(true);
        vendor.setCreatedDate(LocalDate.now());
        vendorRepository.save(vendor);

        return user;
    }

    public User login(String username, String password) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User Not Found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid Password");
        }

        return user;
    }

    public String getUserRole(String username) {

        User user = userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User Not Found"));

        return user.getRole().name();
    }
}
