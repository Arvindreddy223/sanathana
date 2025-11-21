package swadharmasetu.sanathana.entity;

import jakarta.persistence.*;
import swadharmasetu.sanathana.security.ERole;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    private String password;

    private String name;

    private String profileImage;

    @Enumerated(EnumType.STRING)
    private ERole role;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(unique = true)
    private String phone;

    public User() {}

    public User(String username, String email, String password, ERole role) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.enabled = true; // default enabled
    }

    // GETTERS & SETTERS

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }

    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }

    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }

    public void setPassword(String password) { this.password = password; }

    public ERole getRole() { return role; }

    public void setRole(ERole role) { this.role = role; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getProfileImage() { return profileImage; }

    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }

    public boolean isEnabled() { return enabled; }  // <--- ADD THIS

    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
