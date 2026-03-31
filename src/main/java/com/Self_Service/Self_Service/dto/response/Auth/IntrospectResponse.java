package com.Self_Service.Self_Service.dto.response.Auth;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults( level =  AccessLevel.PRIVATE)
public class IntrospectResponse {
    boolean valid;
}
