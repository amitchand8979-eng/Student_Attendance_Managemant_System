package com.attendance.service;

import com.attendance.entity.Subject;
import com.attendance.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SubjectService {
    private final SubjectRepository subjectRepository;

    public SubjectService(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    public List<Subject> getAll() {
        return subjectRepository.findAll();
    }

    public Subject getByCode(String code) {
        return subjectRepository.findBySubjectCode(code).orElseThrow(() -> new RuntimeException("Subject not found"));
    }
}

