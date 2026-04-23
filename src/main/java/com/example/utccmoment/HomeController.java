package com.example.utccmoment;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

@Controller
public class HomeController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private ActivityRegistrationRepository registrationRepository;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String loginProcess(@RequestParam String studentId,
                               @RequestParam String password,
                               HttpSession session) {
        studentId = (studentId != null) ? studentId.trim() : "";  //ถ้า studentId ไม่ใช่ null → ตัดช่องว่างหน้า/หลัง
        password = (password != null) ? password.trim() : "";
        Optional<User> userOpt = userRepository.findByStudentId(studentId); //ค้นหา user จาก database ด้วย studentId
        if (userOpt.isPresent()) {
            User user = userOpt.get();            // เอา user ออกมาจาก Optional
            if (user.getPassword().trim().equals(password)) {
                // เก็บ studentId ลง session
                session.setAttribute("studentId", studentId);
                return "redirect:/menu";
            }
        }
        return "redirect:/login?error";
    }

    @GetMapping("/menu")
    public String menuPage()
    {
        return "menu";
    }

    @GetMapping("/calendar")
    public String calendarPage(Model model, HttpSession session) {
        String studentId = (String) session.getAttribute("studentId");
        if (studentId == null) {
            return "redirect:/login";
        }
        List<ActivityRegistration> regs = registrationRepository.findByStudentId(studentId);
        model.addAttribute("users", regs);
        return "calendar";
    }

    @GetMapping("/activity")
    public String activityPage(Model model, HttpSession session) {
        String studentId = (String) session.getAttribute("studentId");
        List<String> registeredNames = new java.util.ArrayList<>();
        if (studentId != null) {
            List<ActivityRegistration> myRegistered = registrationRepository.findByStudentId(studentId);
            registeredNames = myRegistered.stream()
                    .map(ActivityRegistration::getActivityName)
                    .toList();
        }
        model.addAttribute("registeredNames", registeredNames);
        return "activity";
    }

    @GetMapping("/register")
    public String showRegisterPage(
            @RequestParam(required = false) String activityName,
            @RequestParam(required = false) String activityTime,
            @RequestParam(required = false) String activityDate,
            @RequestParam(required = false) String activityLocation,
            Model model) {
        User user = new User();
        user.setActivityName(activityName);
        user.setActivityTime(activityTime);
        user.setActivityDate(activityDate);
        user.setActivityLocation(activityLocation);
        model.addAttribute("user", user);
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user) {
        Optional<User> existingUser = userRepository.findByStudentId(user.getStudentId());
        if (existingUser.isPresent()) {
            User oldUser = existingUser.get();
            oldUser.setActivityName(user.getActivityName());
            oldUser.setActivityTime(user.getActivityTime());
            oldUser.setActivityDate(user.getActivityDate());
            oldUser.setActivityLocation(user.getActivityLocation());

            userRepository.save(oldUser);
        } else {
            userRepository.save(user);
        }
        ActivityRegistration newReg = new ActivityRegistration();
        newReg.setStudentId(user.getStudentId());
        newReg.setActivityName(user.getActivityName());
        newReg.setActivityTime(user.getActivityTime());
        newReg.setActivityDate(user.getActivityDate());
        newReg.setActivityLocation(user.getActivityLocation());
        registrationRepository.save(newReg);
        return "redirect:/qrcode";
    }

    @GetMapping("/qrcode")
    public String showQRCode() {
        return "qrcode";
    }

    @GetMapping("/review")
    public String reviewForm(@RequestParam(required = false) String activityName, Model model) {
        if (activityName == null || activityName.isEmpty()) {
            return "redirect:/menu";
        }
        model.addAttribute("activityName", activityName);
        return "review";
    }

    @PostMapping("/review")
    public String saveReview(@RequestParam String studentId,
                             @RequestParam int rating,
                             @RequestParam String comment,
                             @RequestParam String activityName) {
        Review r = new Review();  // สร้าง object review
        r.setStudentId(studentId.trim());
        r.setRating(rating);
        r.setComment(comment);
        String finalName = activityName.trim();
        if (finalName.contains(",")) {
            finalName = finalName.split(",")[0].trim();
        }
        r.setActivityName(finalName);
        reviewRepository.save(r);

        String encodedName = URLEncoder.encode(finalName, StandardCharsets.UTF_8);
        return "redirect:/reviews?activityName=" + encodedName + "&success=true";
    }

    @GetMapping("/reviews")
    public String reviewList(@RequestParam(required = false) String activityName, Model model) {
        if (activityName == null || activityName.trim().isEmpty()) {
            return "redirect:/menu";
        }
        String cleanName = activityName.trim();
        List<Review> reviews = reviewRepository.findByActivityName(cleanName);
        model.addAttribute("reviews", reviews);
        model.addAttribute("activityName", cleanName);
        model.addAttribute("reviewCount", reviews.size());
        return "review-list";
    }

    @GetMapping("/all-reviews")
    public String showAllReviews(Model model) {
        List<Review> reviews = reviewRepository.findAll();// ดึงรีวิวทั้งหมด
        model.addAttribute("reviews", reviews);
        model.addAttribute("activityName", "รวมรีวิวทุกลูกกิจกรรม");
        model.addAttribute("reviewCount", reviews.size());
        return "review-list";
    }
}