package bt.fintrack.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final Path FILE = Paths.get("data", "users.csv");
    private static final int ITERATIONS = 120_000;
    private static final int KEY_LENGTH = 256;

    public record AuthRequest(String name, String email, String password) {}
    public record Profile(String name, String email, String joined, String photo) {}
    public record ProfileUpdate(String name, String photo) {}
    public record PhotoUpdate(String photo) {}
    public record PasswordChange(String currentPassword, String newPassword, String confirmPassword) {}
    private record User(String name, String email, String salt, String hash, String joined, String photo) {}

    @PostMapping("/signup")
    public Profile signup(@RequestBody AuthRequest request, HttpSession session) {
        String name = clean(request.name());
        String email = clean(request.email()).toLowerCase(Locale.ROOT);
        String password = request.password() == null ? "" : request.password();
        if (name.isBlank() || email.isBlank() || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter your name and a valid email address.");
        if (password.length() < 8)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must contain at least 8 characters.");
        synchronized (this) {
            List<User> users = readUsers();
            if (users.stream().anyMatch(u -> u.email.equalsIgnoreCase(email)))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists. Log in instead.");
            String salt = randomSalt();
            User user = new User(name, email, salt, hash(password, salt), java.time.LocalDate.now().toString(), "");
            users.add(user);
            writeUsers(users);
            // Sign-up creates the account only. The user must log in separately.
            return profile(user);
        }
    }

    @PostMapping("/login")
    public Profile login(@RequestBody AuthRequest request, HttpSession session) {
        String email = clean(request.email()).toLowerCase(Locale.ROOT);
        String password = request.password() == null ? "" : request.password();
        User user = readUsers().stream().filter(u -> u.email.equalsIgnoreCase(email)).findFirst().orElse(null);
        if (user == null || !MessageDigest.isEqual(hash(password, user.salt).getBytes(StandardCharsets.UTF_8), user.hash.getBytes(StandardCharsets.UTF_8)))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect.");
        session.setAttribute("fintrackEmail", user.email);
        return profile(user);
    }

    @GetMapping("/me")
    public Profile me(HttpSession session) { return profile(requireUser(session)); }

    @PutMapping("/profile")
    public Profile updateProfile(@RequestBody ProfileUpdate request, HttpSession session) {
        User current = requireUser(session);
        String name = clean(request.name());
        String photo = request.photo() == null ? "" : request.photo().trim();
        if (name.isBlank() || name.length() > 80)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name must be between 1 and 80 characters.");
        if (!photo.isEmpty() && (!photo.startsWith("data:image/") || !photo.contains(";base64,") || photo.length() > 700_000))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please choose a smaller photo and try again.");
        synchronized (this) {
            List<User> users = readUsers();
            List<User> updated = new ArrayList<>();
            User saved = null;
            for (User u : users) {
                if (u.email.equalsIgnoreCase(current.email)) {
                    saved = new User(name, u.email, u.salt, u.hash, u.joined, photo);
                    updated.add(saved);
                } else updated.add(u);
            }
            if (saved == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found.");
            writeUsers(updated);
            return profile(saved);
        }
    }

    @PutMapping("/photo")
    public Profile updatePhoto(@RequestBody PhotoUpdate request, HttpSession session) {
        User current = requireUser(session);
        String photo = request.photo() == null ? "" : request.photo().trim();
        if (!photo.isEmpty() && (!photo.startsWith("data:image/") || !photo.contains(";base64,") || photo.length() > 700_000))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please choose a smaller photo and try again.");
        synchronized (this) {
            List<User> users = readUsers();
            List<User> updated = new ArrayList<>();
            User saved = null;
            for (User u : users) {
                if (u.email.equalsIgnoreCase(current.email)) {
                    saved = new User(u.name, u.email, u.salt, u.hash, u.joined, photo);
                    updated.add(saved);
                } else updated.add(u);
            }
            if (saved == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found.");
            writeUsers(updated);
            return profile(saved);
        }
    }

    @PutMapping("/password")
    public Map<String, String> changePassword(@RequestBody PasswordChange request, HttpSession session) {
        User current = requireUser(session);
        String currentPassword = request.currentPassword() == null ? "" : request.currentPassword();
        String newPassword = request.newPassword() == null ? "" : request.newPassword();
        String confirmPassword = request.confirmPassword() == null ? "" : request.confirmPassword();
        if (!MessageDigest.isEqual(hash(currentPassword, current.salt).getBytes(StandardCharsets.UTF_8), current.hash.getBytes(StandardCharsets.UTF_8)))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Your current password is incorrect.");
        if (newPassword.length() < 8)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Your new password must contain at least 8 characters.");
        if (!newPassword.equals(confirmPassword))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The new passwords do not match.");
        if (newPassword.equals(currentPassword))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a password different from your current password.");
        synchronized (this) {
            List<User> users = readUsers();
            List<User> updated = new ArrayList<>();
            boolean found = false;
            for (User u : users) {
                if (u.email.equalsIgnoreCase(current.email)) {
                    String salt = randomSalt();
                    updated.add(new User(u.name, u.email, salt, hash(newPassword, salt), u.joined, u.photo));
                    found = true;
                } else updated.add(u);
            }
            if (!found) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found.");
            writeUsers(updated);
        }
        return Map.of("message", "Password changed successfully.");
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpSession session) {
        session.invalidate();
        return Map.of("message", "Logged out successfully.");
    }

    private User requireUser(HttpSession session) {
        Object email = session.getAttribute("fintrackEmail");
        if (email == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in to continue.");
        return readUsers().stream().filter(u -> u.email.equals(email.toString())).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account not found. Please log in again."));
    }
    private Profile profile(User u) { return new Profile(u.name, u.email, u.joined, u.photo == null ? "" : u.photo); }
    private String clean(String s) { return s == null ? "" : s.trim(); }
    private String randomSalt() { byte[] b = new byte[16]; new SecureRandom().nextBytes(b); return Base64.getEncoder().encodeToString(b); }
    private String hash(String password, String salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), Base64.getDecoder().decode(salt), ITERATIONS, KEY_LENGTH);
            byte[] encoded = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword(); return Base64.getEncoder().encodeToString(encoded);
        } catch (Exception e) { throw new IllegalStateException("Password hashing is unavailable.", e); }
    }
    private List<User> readUsers() {
        try {
            if (!Files.exists(FILE)) return new ArrayList<>();
            List<User> result = new ArrayList<>();
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] p = line.split(",", -1);
                if (p.length >= 5) result.add(new User(decode(p[0]), decode(p[1]), p[2], p[3], p[4], p.length >= 6 ? decode(p[5]) : ""));
            }
            return result;
        } catch (IOException e) { throw new IllegalStateException("Could not read account storage.", e); }
    }
    private void writeUsers(List<User> users) {
        try {
            Files.createDirectories(FILE.getParent());
            List<String> lines = users.stream().map(u -> encode(u.name)+","+encode(u.email)+","+u.salt+","+u.hash+","+u.joined+","+encode(u.photo == null ? "" : u.photo)).toList();
            Files.write(FILE, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) { throw new IllegalStateException("Could not save account.", e); }
    }
    private String encode(String s) { return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8)); }
    private String decode(String s) { return new String(Base64.getDecoder().decode(s), StandardCharsets.UTF_8); }
}
