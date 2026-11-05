package vendor_management.dto;

public class AuthResponse {

    private String token;
    private String role;
    private Long id;
    private Long vendorId;
    private String name;
    private String email;

    public AuthResponse(
            String token,
            String role,
            Long id,
            Long vendorId,
            String name,
            String email) {

        this.token = token;
        this.role = role;
        this.id = id;
        this.vendorId = vendorId;
        this.name = name;
        this.email = email;
    }

    public String getToken() {
        return token;
    }

    public String getRole() {
        return role;
    }

    public Long getId() {
        return id;
    }

    public Long getVendorId() {
        return vendorId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}