package com.hansolutions.ms_ia_validacion.presentacion.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.impl.JobRoleService;
import com.hansolutions.ms_ia_validacion.infraestructura.jpa.JobRoleJPA;
import com.hansolutions.ms_ia_validacion.presentacion.dtos.ApiResponseDto;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/job-roles")
@RequiredArgsConstructor
public class JobRoleController {

    private final JobRoleService jobRoleService;

    @PostMapping
    public ApiResponseDto<JobRoleJPA> createJobRole(@RequestBody JobRoleJPA jobRole) {
        JobRoleJPA saved = jobRoleService.createRole(jobRole);
        return ApiResponseDto.ok(saved, "/api/job-roles");
    }

    @PutMapping("/{id}")
    public ApiResponseDto<JobRoleJPA> updateJobRole(
            @PathVariable Long id,
            @RequestBody JobRoleJPA jobRole) {
        JobRoleJPA updated = jobRoleService.updateRole(id, jobRole);
        return ApiResponseDto.ok(updated, "/api/job-roles/" + id);
    }

    @PatchMapping("/{id}/status")
    public ApiResponseDto<JobRoleJPA> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        JobRoleJPA updated = jobRoleService.updateStatus(id, status);
        return ApiResponseDto.ok(updated, "/api/job-roles/" + id + "/status");
    }

    @GetMapping
    public ApiResponseDto<List<JobRoleJPA>> findAll() {
        return ApiResponseDto.ok(jobRoleService.findAll(), "/api/job-roles");
    }

    @GetMapping("/byuser")
    public ApiResponseDto<List<JobRoleJPA>> findAllByUser() {
        return ApiResponseDto.ok(jobRoleService.findAllByUser(), "/api/job-roles/byuser");
    }

    @GetMapping("/active")
    public ApiResponseDto<List<JobRoleJPA>> findActiveRoles() {
        return ApiResponseDto.ok(jobRoleService.findActiveRoles(), "/api/job-roles/active");
    }

    @GetMapping("/{id}")
    public ApiResponseDto<JobRoleJPA> findById(@PathVariable Long id) {
        return ApiResponseDto.ok(jobRoleService.findById(id), "/api/job-roles/" + id);
    }

    @PutMapping("/{id}/close")
    public ApiResponseDto<JobRoleJPA> closeRole(@PathVariable Long id) {
        return ApiResponseDto.ok(jobRoleService.closeRole(id), "/api/job-roles/" + id + "/close");
    }
}