package com.swd301.foodmarket.config;

import com.swd301.foodmarket.entity.Role;
import com.swd301.foodmarket.entity.User;
import com.swd301.foodmarket.enums.RoleName;
import com.swd301.foodmarket.enums.UserStatus;
import com.swd301.foodmarket.repository.RoleRepository;
import com.swd301.foodmarket.repository.UserRepository;
import com.swd301.foodmarket.service.impl.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtService jwtService;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        String email = oAuth2User.getAttribute("email");
        String fullName = oAuth2User.getAttribute("name");
        String avatar = oAuth2User.getAttribute("picture");

        //  Lấy role từ query param
        String roleParam = request.getParameter("role");

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {

            // ===== XỬ LÝ ROLE =====
            RoleName roleName;

            try {
                if (roleParam == null || roleParam.isBlank()) {
                    roleName = RoleName.BUYER; //  Mặc định BUYER
                } else {
                    roleName = RoleName.valueOf(roleParam.toUpperCase());
                }
            } catch (IllegalArgumentException e) {
                roleName = RoleName.BUYER; // Nếu truyền sai → fallback BUYER
            }

            //  Không cho đăng ký ADMIN
            if (roleName == RoleName.ADMIN) {
                roleName = RoleName.BUYER;
            }

            Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new RuntimeException("Role not found in DB"));

            // ===== TẠO USER =====
            user = new User();
            user.setEmail(email);
            user.setFullName(fullName);
            user.setLogoUrl(avatar);
            user.setStatus(UserStatus.ACTIVE);
            user.setRole(role);

            user = userRepository.save(user);
        }

        // ===== GENERATE JWT =====
        String token = jwtService.generateToken(user);

        // ===== REDIRECT VỀ FRONTEND =====
        response.sendRedirect(
                "http://localhost:3000/oauth-success?token=" + token
        );
    }
}