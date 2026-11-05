package vendor_management.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import vendor_management.entity.Role;
import vendor_management.entity.User;
import vendor_management.entity.Vendor;
import vendor_management.repository.UserRepository;
import vendor_management.repository.VendorRepository;

@Service
public class SecurityService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VendorRepository vendorRepository;

    public User getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new AccessDeniedException("User is not authenticated");
        }
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new AccessDeniedException("User not found: " + auth.getName()));
    }

    public Vendor getAuthenticatedVendor() {
        User user = getAuthenticatedUser();
        if (user.getRole() != Role.VENDOR) {
            throw new AccessDeniedException("Authenticated user does not have VENDOR role");
        }
        return vendorRepository.findByUser(user)
                .orElseThrow(() -> new AccessDeniedException("Vendor profile not found for user: " + user.getUsername()));
    }

    public void validateVendorAccess(Long requestedVendorId) {
        User user = getAuthenticatedUser();
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        if (user.getRole() == Role.VENDOR) {
            Vendor vendor = vendorRepository.findByUser(user)
                    .orElseThrow(() -> new AccessDeniedException("Vendor profile not found"));
            if (requestedVendorId == null || !vendor.getId().equals(requestedVendorId)) {
                throw new AccessDeniedException("Access denied: You do not have permission to access another vendor's records");
            }
            return;
        }
        throw new AccessDeniedException("Access denied");
    }
}
