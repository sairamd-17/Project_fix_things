package com.fixai.session.dto;

import com.fixai.device.dto.DeviceResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SessionDetailResponse extends SessionResponse {

    private DeviceResponse device;
    private Integer evidenceCount;
    private Boolean hasDiagnosis;
    private Boolean hasReport;
}
