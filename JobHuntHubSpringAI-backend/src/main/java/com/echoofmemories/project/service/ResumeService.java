package com.echoofmemories.project.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.echoofmemories.project.entity.Resume;

import java.util.List;

public interface ResumeService extends IService<Resume> {

    boolean createResume(Resume resume, Long userId);

    boolean updateResume(Resume resume, Long userId);

    List<Resume> getResumesByUserId(Long userId);

    Resume getResumeById(Long id, Long userId);

    Resume getResumeByIdForRecruiter(Long id);

    boolean deleteResume(Long id, Long userId);

    boolean setDefaultResume(Long id, Long userId);

    Resume getDefaultResume(Long userId);
}
