package com.orhanararat.courier.tracking.location.dto.response;

import lombok.*;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourierInfoResponseDto implements Serializable {

    @Serial
    private static final long serialVersionUID = -8037131620915151785L;

    private Long id;

    private String firstName;

    private String lastName;

    private String plateNumber;

    private String phoneNumber;
}
