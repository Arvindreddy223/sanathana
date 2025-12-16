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

    // New profile fields
    private String firstName;
    private String lastName;
    private Integer age;
    private String profession;
    private String location;



    // For Google or display name
    private String name;

    private String profileImage;

    @Enumerated(EnumType.STRING)
    private ERole role;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(unique = true)
    private String phone;

    public User() {
        // required by JPA
    }

    public User(String username, String email, String password, ERole role) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.enabled = true;
    }

    // ------------ GETTERS & SETTERS --------------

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

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getProfileImage() { return profileImage; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    // New fields getters/setters
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getProfession() { return profession; }
    public void setProfession(String profession) { this.profession = profession; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}
