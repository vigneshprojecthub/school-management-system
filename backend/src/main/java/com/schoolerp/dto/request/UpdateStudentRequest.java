package com.schoolerp.dto.request;
import lombok.Data;
@Data public class UpdateStudentRequest {
    private String phone;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String bloodGroup;
    private Integer rollNumber;
    private Long classId;
}
