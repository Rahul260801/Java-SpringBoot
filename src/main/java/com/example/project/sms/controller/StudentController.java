package com.example.project.sms.controller;

import com.example.project.sms.dto.StudentProjectionDto;
import com.example.project.sms.dto.StudentRequestDto;
import com.example.project.sms.dto.StudentResponseDto;
import com.example.project.sms.entity.Student;
import com.example.project.sms.payload.ApiResponse;
import com.example.project.sms.projection.StudentProjection;
import com.example.project.sms.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;


//up-5
@RestController
@RequestMapping("/api")
@Tag(
        name = "SMS",
        description = "APIs for Managing studnet"
)
public class StudentController {
    @Autowired
    public final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @Operation(
            summary = "Get Students by ID",
            description = "Retrives active student by id"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Student retrive successfully"
            ), @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = "404",
                            description = "No student found"

            )
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentResponseDto>> getById(@Parameter(description = "StudentID",required = true) @PathVariable Long id) {
        StudentResponseDto students = studentService.getId(id);
        ApiResponse<StudentResponseDto> response = new ApiResponse<>(
                true,
                LocalDateTime.now(),
                HttpStatus.OK.value(),
                "Student fetch successfully",
                students
        );
        return ResponseEntity.ok(response);
    }
    @GetMapping("/getAll")
    public ResponseEntity<ApiResponse<List<StudentResponseDto>>> getAll(){
        List<StudentResponseDto> students = studentService.getAll();
        ApiResponse<List<StudentResponseDto>> response = new ApiResponse<>(
                true,
                LocalDateTime.now(),
                HttpStatus.OK.value(),
                "Student fetch successfully",
                students
        );
        return ResponseEntity.ok(response);
    }
    @PostMapping
    public ResponseEntity <ApiResponse<StudentResponseDto>> createStud(@Valid @RequestBody StudentRequestDto dto){
        StudentResponseDto saveStud=studentService.saveStud(dto);
        ApiResponse <StudentResponseDto> res= new ApiResponse<>(
                true,
                LocalDateTime.now(),
                HttpStatus.CREATED.value(),
                "Student created  successfully",
                saveStud
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }
    @PutMapping("/update/{id}")
    public ResponseEntity <ApiResponse<StudentResponseDto>> updateStudent(@PathVariable Long id,@Valid @RequestBody StudentRequestDto dto){
        StudentResponseDto stu = studentService.updateStud(id,dto);
        ApiResponse<StudentResponseDto> res=new ApiResponse<>(
                true,
                LocalDateTime.now(),
                HttpStatus.OK.value(),
                "Student updated  successfully",
                stu
        );
        return ResponseEntity.ok(res);
    }
    @PatchMapping("/partUpdate/{id}")
    public ResponseEntity <ApiResponse<StudentResponseDto>> partialUpdate(@RequestBody StudentRequestDto dto,@PathVariable Long id){
        StudentResponseDto students = studentService.partUpdate(dto,id);
        ApiResponse<StudentResponseDto> resp = new ApiResponse<>(
                true,
                LocalDateTime.now(),
                HttpStatus.OK.value(),
                "Student updated  successfully",
                students
        );
        return ResponseEntity.ok(resp);
    }
    @GetMapping("/email/{email}")
    public ResponseEntity<StudentResponseDto> getStudentByEmail(@PathVariable String email){
        return ResponseEntity.ok(studentService.getStudentByEmail(email));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity <ApiResponse<Object>> deleteById(@PathVariable Long id){
        studentService.deleteById(id);
         ApiResponse<Object> response =new ApiResponse<>(
                 true,
                 LocalDateTime.now(),
                 HttpStatus.OK.value(),
                 "student deleted successfully",
                 null
         );
        return ResponseEntity.ok(response);
    }
    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Long>> getStudentCountByCourse(@RequestParam String courseName){
        Long count = studentService.getStudentCountByCourse(courseName);
        return ResponseEntity.ok(new ApiResponse<>(
                true,
                LocalDateTime.now(),
                HttpStatus.OK.value(),
                "Student count fetched successfully",
                count
        ));
    }
    @GetMapping("/search")
    public ResponseEntity<List<StudentResponseDto>>getStudents(@RequestParam String firstName, @RequestParam String course){
       return ResponseEntity.ok(studentService.getStudentByFirstNameAndCourse(firstName,course));
    }
    @GetMapping("/nativeEmail/{email}")
    public ResponseEntity<StudentResponseDto> getStudentByEmailNative(@PathVariable String email){
        StudentResponseDto response = studentService.getStudentByEmailNative(email);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/sort")
    public ResponseEntity<List<StudentResponseDto>> getSorted(){
        return ResponseEntity.ok(studentService.getAllStudentSortByFirstName());
    }
    @GetMapping("/page")
    public ResponseEntity<Page<StudentResponseDto>> getAllStudents(Pageable pageable){
        return ResponseEntity.ok(studentService.getStudent(pageable));
    }


    @GetMapping("/projection")
    public ResponseEntity<List<StudentProjection>> getStudentProjection(){
        return ResponseEntity.ok(studentService.getStudentProjection());
    }

    @GetMapping("/projection/dto")
    public List<StudentProjectionDto> getStudentProjectionDto(){
        return studentService.getProjectionDto();
    }


    @GetMapping("/search/projection")
    public ResponseEntity<ApiResponse<List<StudentResponseDto>>> search(
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String email,
            @RequestParam(required=false) String courses
    ) {

        List<StudentResponseDto> students =
                studentService.searchStud(firstName, email,courses);

        ApiResponse<List<StudentResponseDto>> response = new ApiResponse<>(
                true,
                LocalDateTime.now(),
                HttpStatus.OK.value(),
                "Student search success",
                students
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/custom")
    public List<StudentResponseDto> getAllCustom(){
        return studentService.getAllStudentCustom();
    }
    @GetMapping("/custom/dept")
    public List<StudentResponseDto> getAllCustomDept(String departmentName){
        return studentService.getStudentByDeptCustom(departmentName);
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping(value = "/{id}/image",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<StudentResponseDto> uploadProfile(@PathVariable Long id, @RequestParam("file")MultipartFile file){
        return ResponseEntity.ok(studentService.uploadProfileImage(id,file));
    }

    @Operation(
            summary = "Downlaod image",
            description = "Downlaod image with id"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode= "200",
                    description = "Image download success"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode= "404",
                    description = "Image not found"
            )

    }
    )
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}/image")
    public ResponseEntity<Resource> downloadImage(@PathVariable Long id) {

        Resource resource = studentService.downloadImage(id);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}
