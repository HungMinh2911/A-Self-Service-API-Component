package com.Self_Service.Self_Service.dto.request.Auth;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
@FieldDefaults (level =  AccessLevel.PRIVATE)
public class IntrospectRequest {
    String token;
}
