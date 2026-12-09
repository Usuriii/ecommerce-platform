package model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum OrderStatus {
    NEW,
    PROCESSING,
    COMPLETED,
    REJECTED
}
