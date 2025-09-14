package bookingdemo.service;

import bookingdemo.dto.UserDto;
import bookingdemo.entity.Role;
import bookingdemo.entity.User;
import bookingdemo.repository.RoleRepository;
import bookingdemo.repository.UserRepository;
import bookingdemo.security.JwtService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Transactional
    public void register(UserDto userDto) throws Exception {
        User existingUser = this.userRepository.findByName(userDto.getName());
        if (existingUser != null) {
            throw new Exception("user already existed");
        } else {
            User user = new User();
            user.setName(userDto.getName());
            user.setEmail(userDto.getEmail());
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));

            Role role1 = new Role();
            role1.setRole("ROLE_USER");
            this.roleRepository.save(role1);
            Set<Role> roles = new HashSet<Role>();
            roles.add(role1);
            user.setRoles(roles);

            this.userRepository.save(user);
            boolean ok = emailService.sendVerifyEmail(user.getEmail());
            if (!ok) {
                throw new Exception("Failed to send verification email");
            }
            userDto.setPassword(user.getPassword());
        }
    }

    public String login(UserDto userDto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(userDto.getEmail(),
                        userDto.getPassword())
        );

        User u = userRepository.findUserByEmail(userDto.getEmail());
        return jwtService.generateToken(u);
    }
}
