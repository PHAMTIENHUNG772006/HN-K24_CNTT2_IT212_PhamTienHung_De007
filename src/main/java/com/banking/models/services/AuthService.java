package com.banking.models.services;

import com.banking.exceptions.BusinessException;
import com.banking.models.constant.CustomerStatus;
import com.banking.models.dto.AuthRequest;
import com.banking.models.dto.RegisterRequest;
import com.banking.models.entities.BankAccount;
import com.banking.models.entities.BankAccount.AccountStatus;
import com.banking.models.entities.BankAccount.AccountType;
import com.banking.models.entities.Customer;
import com.banking.models.repositories.BankAccountRepository;
import com.banking.models.repositories.CustomerRepository;
import com.banking.security.jwt.JwtUtil;
import com.banking.security.principal.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final CustomerRepository customerRepository;
    private final BankAccountRepository bankAccountRepository; // Đã thêm để lưu tài khoản
    private final PasswordEncoder passwordEncoder;

    public Map<String, String> login(AuthRequest authRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword()));
        } catch (Exception e) {
            throw new BusinessException(401, "Incorrect username or password");
        }

        final UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getEmail());
        final String jwt = jwtUtil.generateToken(userDetails);

        Map<String, String> data = new HashMap<>();
        data.put("token", jwt);
        return data;
    }

    @Transactional(rollbackFor = Exception.class) // Đảm bảo tính toàn vẹn dữ liệu (ACID) cho cả Customer và BankAccount
    public void register(RegisterRequest registerRequest) {
        Optional<Customer> existingUser = customerRepository.findByEmail(registerRequest.getEmail());
        if (existingUser.isPresent()) {
            throw new BusinessException(400, "Email already in use");
        }

        // 1. Khởi tạo và lưu thông tin Customer
        Customer customer = new Customer();
        customer.setFullName(registerRequest.getFullName());
        customer.setEmail(registerRequest.getEmail());
        customer.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        customer.setRole("CUSTOMER"); // Default role
        customer.setStatus(CustomerStatus.ACTIVE);
        customer.setAddress(registerRequest.getAddress());
        customer.setPhoneNumber(registerRequest.getPhoneNumber());
        customer.setIdentityNumber(registerRequest.getIdentityNumber());
        customer.setDateOfBirth(registerRequest.getDateOfBirth());

        // Lưu khách hàng trước để JPA sinh ra Customer ID
        Customer savedCustomer = customerRepository.save(customer);

        // 2. Tự động tạo BankAccount thanh toán mặc định cho Customer vừa đăng ký
        BankAccount bankAccount = BankAccount.builder()
                .accountNumber(generateUniqueAccountNumber()) // Hàm sinh số tài khoản tự động ngẫu nhiên
                .balance(new BigDecimal("500000.00"))        // Tặng sẵn số dư trải nghiệm ban đầu
                .dailyLimit(new BigDecimal("50000000.00"))   // Hạn mức chi tiêu ngày mặc định 50 triệu
                .currency("VND")
                .accountType(AccountType.CHECKING)            // Tài khoản thanh toán mặc định
                .status(AccountStatus.ACTIVE)                // Trạng thái hoạt động ngay
                .customer(savedCustomer)                     // Gắn liên kết với Customer vừa lưu
                .build();

        // Lưu tài khoản ngân hàng vào DB
        bankAccountRepository.save(bankAccount);
    }

    /**
     * Hàm hỗ trợ sinh số tài khoản ngẫu nhiên gồm 9 chữ số và kiểm tra trùng lặp dữ liệu
     */
    private String generateUniqueAccountNumber() {
        String number;
        do {
            long randomNum = (long) (Math.random() * 900000000L) + 100000000L;
            number = String.valueOf(randomNum);
        } while (bankAccountRepository.existsByAccountNumber(number)); // Đảm bảo phương thức này có trong BankAccountRepository

        return number;
    }
}