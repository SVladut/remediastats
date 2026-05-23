package com.example.remediaStats.modules.taskuri.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTaskRequest {
    private String title;
    private String description;
    private String priority; // SCAZUTA, MEDIE, RIDICATA, CRITICA
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dueDate;
    
    private Long assignedTo;
    private Long gestiuneId;
    private Long comandaNormalaId;
    private Long comenzaSpecialaId;
}
