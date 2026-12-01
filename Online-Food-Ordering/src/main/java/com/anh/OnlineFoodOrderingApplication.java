package com.anh;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.anh.model.Cart;
import com.anh.model.USER_ROLE;
import com.anh.model.User;
import com.anh.repository.CartRepository;
import com.anh.repository.UserRepository;

@SpringBootApplication
@EnableScheduling
public class OnlineFoodOrderingApplication {

	public static void main(String[] args) {
		SpringApplication.run(OnlineFoodOrderingApplication.class, args);
	}

	@Bean
	public CommandLineRunner initAdmin(
			UserRepository userRepository,
			CartRepository cartRepository,
			PasswordEncoder passwordEncoder,
			@Value("${app.admin.bootstrap-email:admin}") String adminEmail,
			@Value("${app.admin.bootstrap-password:}") String adminPassword) {
		return args -> {
			if (adminPassword == null || adminPassword.isBlank()) {
				return;
			}
			User admin = userRepository.findByEmail(adminEmail);
			if (admin == null) {
				admin = new User();
				admin.setEmail(adminEmail);
				admin.setFullName("Super Admin");
				admin.setPassword(passwordEncoder.encode(adminPassword));
				admin.setRole(USER_ROLE.ROLE_ADMIN);
				admin = userRepository.save(admin);

				Cart cart = new Cart();
				cart.setCustomer(admin);
				cartRepository.save(cart);
				System.out.println(">>> Đã khởi tạo tài khoản Super Admin từ biến môi trường cấu hình.");
			}
		};
	}

}
