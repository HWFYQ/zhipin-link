package com.echoofmemories.project.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.echoofmemories.project.entity.Resume;
import com.echoofmemories.project.exception.CustomException;
import com.echoofmemories.project.mapper.ResumeMapper;
import com.echoofmemories.project.service.ResumeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ResumeServiceImpl extends ServiceImpl<ResumeMapper, Resume> implements ResumeService {

    @Override
    public boolean createResume(Resume resume, Long userId) {
        resume.setUserId(userId);
        resume.setStatus(0);
        resume.setIsDefault(0);
        return save(resume);
    }

    @Override
    public boolean updateResume(Resume resume, Long userId) {
        Resume existingResume = getById(resume.getId());
        if (existingResume == null) {
            throw new CustomException("简历不存在");
        }

        if (!existingResume.getUserId().equals(userId)) {
            throw new CustomException("无权限修改此简历");
        }

        resume.setUserId(userId);
        return updateById(resume);
    }

    @Override
    public List<Resume> getResumesByUserId(Long userId) {
        return baseMapper.selectResumesByUserId(userId);
    }

    @Override
    public Resume getResumeById(Long id, Long userId) {
        Resume resume = getById(id);
        if (resume == null) {
            throw new CustomException("简历不存在");
        }

        if (!resume.getUserId().equals(userId)) {
            throw new CustomException("无权限查看此简历");
        }

        return resume;
    }

    @Override
    public Resume getResumeByIdForRecruiter(Long id) {
        Resume resume = getById(id);
        if (resume == null) {
            throw new CustomException("简历不存在");
        }
        return resume;
    }

    @Override
    public boolean deleteResume(Long id, Long userId) {
        Resume resume = getById(id);
        if (resume == null) {
            throw new CustomException("简历不存在");
        }

        if (!resume.getUserId().equals(userId)) {
            throw new CustomException("无权限删除此简历");
        }

        return removeById(id);
    }

    @Override
    @Transactional
    public boolean setDefaultResume(Long id, Long userId) {
        Resume resume = getById(id);
        if (resume == null) {
            throw new CustomException("简历不存在");
        }

        if (!resume.getUserId().equals(userId)) {
            throw new CustomException("无权限操作此简历");
        }

        baseMapper.clearDefaultResume(userId);

        resume.setIsDefault(1);
        return updateById(resume);
    }

    @Override
    public Resume getDefaultResume(Long userId) {
        return baseMapper.selectDefaultResume(userId);
    }
}
