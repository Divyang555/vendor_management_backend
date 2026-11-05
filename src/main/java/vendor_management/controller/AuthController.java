package vendor_management.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import vendor_management.dto.AuthResponse;
import vendor_management.dto.LoginRequest;
import vendor_management.dto.RegisterRequest;
import vendor_management.entity.Role;
import vendor_management.entity.User;
import vendor_management.entity.Vendor;
import vendor_management.repository.VendorRepository;
import vendor_management.security.JwtUtil;
import vendor_management.service.UserService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private VendorRepository vendorRepository;

    @PostMapping("/register")
    public User register(
            @Valid @RequestBody RegisterRequest request) {

        return userService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {

        User user = userService.login(
                request.getUsername(),
                request.getPassword());

        String token = jwtUtil.generateToken(user.getUsername());

        Long vendorId = null;
        String vendorName = null;
        String email = null;

        if (user.getRole() == Role.VENDOR) {

            Vendor vendor = vendorRepository
                    .findByUser(user)
                    .orElse(null);

            if (vendor != null) {
                vendorId = vendor.getId();
                vendorName = vendor.getVendorName();
                email = vendor.getEmail();
            }
        }

        return new AuthResponse(
                token,
                user.getRole().name(),
                user.getId(),
                vendorId,
                vendorName,
                email
        );
    }
}
