package com.careerconnect.controller;

import com.careerconnect.entity.Application;
import com.careerconnect.entity.Job;
import com.careerconnect.entity.User;
import com.careerconnect.enums.AppStatus;
import com.careerconnect.service.ApplicationService;
import com.careerconnect.service.JobService;
import com.careerconnect.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/applicant")
@RequiredArgsConstructor
public class ApplicantController {

    private final UserService userService;
    private final JobService jobService;
    private final ApplicationService applicationService;

    private User getCurrentUser(UserDetails userDetails) {
        return userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getCurrentUser(userDetails);
        List<Application> applications = applicationService.findByApplicant(user);
        long pending     = applicationService.countByApplicantAndStatus(user, AppStatus.PENDING);
        long shortlisted = applicationService.countByApplicantAndStatus(user, AppStatus.SHORTLISTED);
        long rejected    = applicationService.countByApplicantAndStatus(user, AppStatus.REJECTED);

        // profile strength (0-100)
        int strength = 20; // base for having account
        if (user.getPhone()    != null && !user.getPhone().isEmpty())     strength += 15;
        if (user.getSkills()   != null && !user.getSkills().isEmpty())    strength += 20;
        if (user.getEducation()!= null && !user.getEducation().isEmpty()) strength += 20;
        if (user.getExperience()!=null && !user.getExperience().isEmpty())strength += 15;
        if (user.getResumePath()!=null && !user.getResumePath().isEmpty())strength += 10;

        // 5 latest open jobs for "Explore Opportunities" section
        List<Job> recentJobs = jobService.searchJobs(null, null, null, null)
                .stream().limit(6).toList();

        model.addAttribute("user", user);
        model.addAttribute("applications", applications.stream().limit(5).toList());
        model.addAttribute("totalApplied", applications.size());
        model.addAttribute("pending", pending);
        model.addAttribute("shortlisted", shortlisted);
        model.addAttribute("rejected", rejected);
        model.addAttribute("profileStrength", strength);
        model.addAttribute("recentJobs", recentJobs);
        return "applicant/dashboard";
    }

    @GetMapping("/profile")
    public String profilePage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("user", getCurrentUser(userDetails));
        return "applicant/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam String name,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String skills,
                                @RequestParam(required = false) String education,
                                @RequestParam(required = false) String experience,
                                @RequestParam(value = "resume", required = false) MultipartFile resume,
                                RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(userDetails);
        user.setName(name);
        user.setPhone(phone);
        user.setSkills(skills);
        user.setEducation(education);
        user.setExperience(experience);

        if (resume != null && !resume.isEmpty()) {
            try {
                String path = userService.saveResume(resume, user.getId());
                user.setResumePath(path);
            } catch (IOException e) {
                redirectAttributes.addFlashAttribute("errorMsg", "Resume upload failed.");
                return "redirect:/applicant/profile";
            }
        }
        userService.updateProfile(user);
        redirectAttributes.addFlashAttribute("successMsg", "Profile updated successfully!");
        return "redirect:/applicant/profile";
    }

    @GetMapping("/jobs")
    public String browseJobs(@AuthenticationPrincipal UserDetails userDetails,
                             @RequestParam(required = false) String keyword,
                             @RequestParam(required = false) String location,
                             @RequestParam(required = false) String type,
                             @RequestParam(required = false) String category,
                             Model model) {
        User user = getCurrentUser(userDetails);
        List<Job> jobs = jobService.searchJobs(keyword, location, type, category);
        model.addAttribute("jobs", jobs);
        model.addAttribute("user", user);
        model.addAttribute("keyword", keyword);
        model.addAttribute("location", location);
        model.addAttribute("type", type);
        model.addAttribute("category", category);
        return "applicant/browse-jobs";
    }

    @GetMapping("/jobs/{jobId}")
    public String viewJob(@AuthenticationPrincipal UserDetails userDetails,
                          @PathVariable Long jobId, Model model) {
        User user = getCurrentUser(userDetails);
        Job job = jobService.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found"));
        boolean alreadyApplied = applicationService.hasApplied(user, job);
        model.addAttribute("job", job);
        model.addAttribute("user", user);
        model.addAttribute("alreadyApplied", alreadyApplied);
        return "applicant/job-detail";
    }

    @PostMapping("/apply/{jobId}")
    public String apply(@AuthenticationPrincipal UserDetails userDetails,
                        @PathVariable Long jobId,
                        @RequestParam(required = false) String coverLetter,
                        RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(userDetails);
        Job job = jobService.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found"));
        try {
            applicationService.apply(user, job, coverLetter);
            redirectAttributes.addFlashAttribute("successMsg", "Application submitted successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/applicant/applications";
    }

    @GetMapping("/applications")
    public String myApplications(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getCurrentUser(userDetails);
        List<Application> applications = applicationService.findByApplicant(user);
        model.addAttribute("applications", applications);
        model.addAttribute("user", user);
        return "applicant/my-applications";
    }
}
