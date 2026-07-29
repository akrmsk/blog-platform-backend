package com.akram.blogplatformv2.securityConfig;

import com.akram.blogplatformv2.entities.User;
import com.akram.blogplatformv2.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@Data
@AllArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserRepository repository;
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user=repository.findByEmail(email);
        if(user==null){
            throw new UsernameNotFoundException("User not found with mail:"+email);
        }
        return new MyUserDetails(user);
    }
}
