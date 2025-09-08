package com.ecommerce.UserManagementService.service;

import com.ecommerce.UserManagementService.model.UserPrincipal;
import com.ecommerce.UserManagementService.model.Users;
import com.ecommerce.UserManagementService.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class EComUserDetailService implements UserDetailsService {
    @Autowired
    private UserRepository repo;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Users user = repo.findByEmail(email);
        if(user == null){
            throw new UsernameNotFoundException("User Not found");
        }
        return new UserPrincipal(user);
    }
}
