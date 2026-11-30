package com.example.project.sms.service;


import com.example.project.sms.dto.StudentProjectionDto;
import com.example.project.sms.dto.StudentRequestDto;
import com.example.project.sms.dto.StudentResponseDto;
import com.example.project.sms.entity.Student;

import com.example.project.sms.projection.StudentProjection;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

//up-3
public interface StudentService {
 StudentResponseDto getId(Long id);

    List<StudentResponseDto> getAll();

   StudentResponseDto saveStud(StudentRequestDto dto);

 StudentResponseDto updateStud(Long id, StudentRequestDto dto);

    void deleteById(Long id);

 StudentResponseDto partUpdate(StudentRequestDto dto,Long id);
 StudentResponseDto getStudentByEmail(String email);
 Long getStudentCountByCourse(String courseName);
 List<StudentResponseDto> getStudentByFirstNameAndCourse(String firstName,String course);
 StudentResponseDto getStudentByEmailNative(String email);
 List<StudentResponseDto> getAllStudentSortByFirstName();
// Page<StudentResponseDto> getStudent(int page, int size);
Page<StudentResponseDto> getStudent(Pageable pageable);

List<StudentProjection> getStudentProjection();

List<StudentProjectionDto> getProjectionDto();


  List<StudentResponseDto> searchStud(String firstName,String email,String courses);

    List<StudentResponseDto> getAllStudentCustom();
    List<StudentResponseDto> getStudentByDeptCustom(@RequestParam  String departmentName);

    StudentResponseDto uploadProfileImage(Long id, MultipartFile file);

    Resource downloadImage(Long id);
}
