package com.github.ferencewithu.galaxy_mob_web.service;

import com.github.ferencewithu.galaxy_mob_web.dao.AccountRepository;
import com.github.ferencewithu.galaxy_mob_web.dao.SubscribeStatusRepository;
import com.github.ferencewithu.galaxy_mob_web.dao.TeacherApplicationRepository;
import com.github.ferencewithu.galaxy_mob_web.dto.LoginRequest;
import com.github.ferencewithu.galaxy_mob_web.dto.LoginResponse;
import com.github.ferencewithu.galaxy_mob_web.dto.UpdateProfileRequest;
import com.github.ferencewithu.galaxy_mob_web.dto.UserProfileResponse;
import com.github.ferencewithu.galaxy_mob_web.entity.Account;
import com.github.ferencewithu.galaxy_mob_web.entity.SubscribeStatus;
import com.github.ferencewithu.galaxy_mob_web.entity.TeacherApplication;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
public class AuthService {

    private final AccountRepository accountRepo;
    private final SubscribeStatusRepository subscribeStatusRepo;
    private final TeacherApplicationRepository teacherApplicationRepo;

    public AuthService(AccountRepository accountRepo, SubscribeStatusRepository subscribeStatusRepo,
                       TeacherApplicationRepository teacherApplicationRepo) {
        this.accountRepo = accountRepo;
        this.subscribeStatusRepo = subscribeStatusRepo;
        this.teacherApplicationRepo = teacherApplicationRepo;
    }

    public LoginResponse login(LoginRequest req) {
        String hashedPwd = hashPassword(req.getUserPwd());
        Account account = accountRepo.findByUserName(req.getUserName()).orElse(null);

        if (account == null) {
            // auto-register: use placeholder userNo to satisfy NOT NULL constraint on first save
            int role = Boolean.TRUE.equals(req.getIsAdmin()) ? 2 : 0;
            Account newAccount = new Account(null, "00000000", req.getUserName(), hashedPwd, role);
            newAccount = accountRepo.save(newAccount);
            // update userNo to zero-padded userId
            String userNo = String.format("%08d", newAccount.getUserId());
            newAccount.setUserNo(userNo);
            newAccount = accountRepo.save(newAccount);

            // init subscribeStatus (teacher will be set to -1 on approval; admin treated same as student here)
            subscribeStatusRepo.save(new SubscribeStatus(newAccount.getUserId(), 0, 0));

            String token = TokenUtil.generate(newAccount.getUserId(), newAccount.getUserRole());
            return new LoginResponse(token, newAccount.getUserId(), userNo, newAccount.getUserName(), newAccount.getUserRole());
        }

        // verify password
        if (!account.getUserPwd().equals(hashedPwd)) {
            throw new IllegalArgumentException("Wrong password");
        }
        if (Boolean.TRUE.equals(req.getIsAdmin()) && account.getUserRole() != 2) {
            throw new IllegalArgumentException("Not an admin");
        }

        String token = TokenUtil.generate(account.getUserId(), account.getUserRole());
        return new LoginResponse(token, account.getUserId(), account.getUserNo(), account.getUserName(), account.getUserRole());
    }

    public UserProfileResponse updateProfile(String authHeader, UpdateProfileRequest req) {
        long userId = resolveUserId(authHeader);
        Account account = accountRepo.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        account.setUserName(req.getUserName());
        accountRepo.save(account);
        return new UserProfileResponse(account.getUserId(), account.getUserNo(), account.getUserName(), account.getUserRole());
    }

    public void applyForTeacher(String authHeader, com.github.ferencewithu.galaxy_mob_web.dto.ApplyForTeacherRequest req) {
        long userId = resolveUserId(authHeader);
        int userRole = resolveUserRole(authHeader);
        if (userRole == 1) throw new IllegalArgumentException("Already a teacher");
        if (userRole == 2) throw new IllegalArgumentException("Admin cannot apply");
        if (teacherApplicationRepo.findByUserId(userId).isPresent()) {
            throw new IllegalArgumentException("Application already submitted");
        }
        teacherApplicationRepo.save(new TeacherApplication(null, userId, 0, req.getSubject(), req.getDescription()));
    }

    public long resolveUserId(String authHeader) {
        return TokenUtil.resolveUserId(stripBearer(authHeader));
    }

    public int resolveUserRole(String authHeader) {
        return TokenUtil.resolveUserRole(stripBearer(authHeader));
    }

    private String stripBearer(String header) {
        if (header != null && header.startsWith("Bearer ")) return header.substring(7);
        return header;
    }

    private String hashPassword(String pwd) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(pwd.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
