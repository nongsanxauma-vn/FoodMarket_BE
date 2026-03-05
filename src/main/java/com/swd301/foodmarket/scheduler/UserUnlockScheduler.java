package com.swd301.foodmarket.scheduler;

import com.swd301.foodmarket.entity.User;
import com.swd301.foodmarket.repository.UserRepository;
import com.swd301.foodmarket.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserUnlockScheduler {
    private final UserRepository userRepository;
    private final UserService userService;

    @Scheduled(cron = "0 0 0 * * ?") // chạy mỗi ngày lúc 00:00
    public void autoUnlockUsers() {

        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);

        List<User> lockedUsers = userRepository.findUsersLockedBefore(sevenDaysAgo);

        for (User user : lockedUsers) {
            userService.activateUser(user.getId());
            log.info("Auto unlocked user: {}", user.getId());
        }
    }
}
