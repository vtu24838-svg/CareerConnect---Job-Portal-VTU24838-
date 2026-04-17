package com.careerconnect.service;

import com.careerconnect.config.SseEmitterRegistry;
import com.careerconnect.dto.JobDto;
import com.careerconnect.entity.Job;
import com.careerconnect.entity.User;
import com.careerconnect.enums.JobStatus;
import com.careerconnect.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class JobService {


    private final JobRepository jobRepository;
    private final SseEmitterRegistry sseRegistry;

    @Transactional
    public Job createJob(JobDto dto, User employer) {
        Job job = new Job();
        job.setTitle(dto.getTitle());
        job.setCategory(dto.getCategory());
        job.setCompany(employer.getCompany() != null ? employer.getCompany() : employer.getName());
        job.setLocation(dto.getLocation());
        job.setType(dto.getType());
        job.setDescription(dto.getDescription());
        job.setRequirements(dto.getRequirements());
        job.setSalary(dto.getSalary());
        job.setStatus(JobStatus.OPEN);
        job.setEmployer(employer);
        Job saved = jobRepository.save(job);
        sseRegistry.broadcastJobUpdate("refresh");  // notify all live browsers
        return saved;
    }

    @Transactional
    public Job updateJob(Long jobId, JobDto dto, User employer) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        if (!job.getEmployer().getId().equals(employer.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        job.setTitle(dto.getTitle());
        job.setCategory(dto.getCategory());
        job.setLocation(dto.getLocation());
        job.setType(dto.getType());
        job.setDescription(dto.getDescription());
        job.setRequirements(dto.getRequirements());
        job.setSalary(dto.getSalary());
        Job saved = jobRepository.save(job);
        sseRegistry.broadcastJobUpdate("refresh");  // notify live browsers
        return saved;
    }

    @Transactional
    public void deleteJob(Long jobId, User employer) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        if (!job.getEmployer().getId().equals(employer.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        jobRepository.delete(job);
        sseRegistry.broadcastJobUpdate("refresh");  // notify live browsers
    }

    @Transactional
    public void toggleJobStatus(Long jobId, User employer) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        if (!job.getEmployer().getId().equals(employer.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        job.setStatus(job.getStatus() == JobStatus.OPEN ? JobStatus.CLOSED : JobStatus.OPEN);
        jobRepository.save(job);
        sseRegistry.broadcastJobUpdate("refresh");  // notify live browsers
    }

    public Optional<Job> findById(Long id) {
        return jobRepository.findById(id);
    }

    public List<Job> findAll() {
        return jobRepository.findAll();
    }

    public List<Job> findOpenJobs() {
        return jobRepository.findByStatus(JobStatus.OPEN);
    }

    public List<Job> findByEmployer(User employer) {
        return jobRepository.findByEmployer(employer);
    }

    public List<Job> searchJobs(String keyword, String location, String type, String category) {
        return jobRepository.searchJobs(keyword, location, type, category);
    }

    public long countAll() {
        return jobRepository.count();
    }

    @Transactional
    public void adminDeleteJob(Long jobId) {
        jobRepository.deleteById(jobId);
    }
}
