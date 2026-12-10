package vn.iotstar;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

@SpringBootApplication
public class Bt1Vd3Application {

    public static void main(String[] args) {
        SpringApplication.run(Bt1Vd3Application.class, args);
    }

    @Bean
    CommandLineRunner initData(RoleRepository roleRepository,
                               UserRepository userRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            Role roleUser = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));

            Role roleAdmin = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_ADMIN").build()));

            if (userRepository.findByUsername("admin").isEmpty()) {
                userRepository.save(User.builder()
                    .username("admin")
                    .email("admin@hcmute.edu.vn")
                    .password(passwordEncoder.encode("123456"))
                    .fullName("Quản trị viên")
                    .enabled(true)
                    .role(roleAdmin)
                    .build());
            }

            if (userRepository.findByUsername("user01").isEmpty()) {
                userRepository.save(User.builder()
                    .username("user01")
                    .email("user01@gmail.com")
                    .password(passwordEncoder.encode("123456"))
                    .fullName("Trần Phong Đăng Khoa")
                    .enabled(true)
                    .role(roleUser)
                    .build());
            }
        };
    }
}
