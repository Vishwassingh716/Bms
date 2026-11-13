package com.vishwas.bms.entity;


import com.vishwas.bms.types.AuthProviderType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.util.*;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "bms_user" , schema = "public")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id" , foreignKey = @ForeignKey(name = "fk_user_tenant_id"))
    private Tenant tenant ;

    @Column(nullable = false , unique = true)
    @NotBlank
    @Email
    private String username;

    @Column(nullable = false)
    private String password;

    private boolean enabled;

    @CreationTimestamp
    @Column(nullable = false , updatable = false)
    private LocalDate createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuthProviderType authProvider = AuthProviderType.LOCAL;


    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Otp> otps = new ArrayList<>();


    @ManyToMany
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();



    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> authorities = new HashSet<>();

        for (Role role : roles){
            authorities.add(
                    new SimpleGrantedAuthority(
                            "ROLE_" + role.getName()
                    )
            );
        }
        return authorities;

    }

    @Override
    public @Nullable String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public UUID getTenant() {
        if(this.tenant!=null){
            return this.tenant.getTenantid();
        }
        return null;
    }

    public String getTenantName(){
        if(this.tenant!=null){
            return this.tenant.getName();
        }
        return null;
    }

    public String getTenantStatus() {
        if (this.tenant != null) {
            return this.tenant.getStatus().toString();
        }
        return null;
    }
    public UUID getId() {
        return id;
    }


    public Set<Role> getRoles() {
        return roles;
    }

    public LocalDate getCreatedAt(){
        return createdAt;
    }
}
