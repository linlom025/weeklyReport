package com.linlom.coms.security;

import com.linlom.coms.domain.RoleType;
import com.linlom.coms.domain.User;
import java.util.Collection;
import java.util.Collections;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Getter
public class UserPrincipal implements UserDetails {

  private final User user;
  private final Collection<? extends GrantedAuthority> authorities;

  public UserPrincipal(User user) {
    this.user = user;
    this.authorities =
        Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().getName()));
  }

  public RoleType getRole() {
    return user.getRole().getName();
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return authorities;
  }

  @Override
  public String getPassword() {
    return user.getPassword();
  }

  @Override
  public String getUsername() {
    return user.getAccount();
  }

  @Override
  public boolean isAccountNonExpired() {
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return true;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }

  @Override
  public boolean isEnabled() {
    return user.isEnabled() && user.getRole().getName() != RoleType.QUIT;
  }
}
