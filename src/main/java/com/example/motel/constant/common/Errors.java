package com.example.motel.constant.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Errors {
    INVALID_CREDENTIALS("Sai tên đăng nhập hoặc mật khẩu"),
    USER_INACTIVE("Tài khoản đã bị khóa"),
    REFRESH_TOKEN_INVALID("Refresh token không hợp lệ hoặc đã hết hạn"),
    OBJ_USING("Đối tượng đang được sử dụng"),
    PROPERTY_NOT_FOUND("Không tìm thấy nhà trọ"),
    TENANT_NOT_FOUND("Không tìm thấy khách thuê"),
    WHOLE_HOUSE_NOT_ALLOWED("Nhà trọ này không cho thuê nguyên căn"),
    PROPERTY_NOT_ACTIVE("Nhà trọ không đang hoạt động, không thể cho thuê nguyên căn"),
    WHOLE_HOUSE_ROOM_NOT_READY("Không thể thuê nguyên căn vì còn phòng đang thuê, đặt trước, bảo trì hoặc ngưng dùng"),
    WHOLE_HOUSE_CONTRACT_OVERLAP("Đã có hợp đồng nguyên căn chồng lấn thời gian"),
    ROOM_CONTRACT_OVERLAP("Đã có hợp đồng thuê phòng lẻ chồng lấn thời gian"),
    INVALID_CONTRACT_DATE("Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc"),
    TENANT_OVER_CAPACITY("Số khách thuê vượt quá sức chứa của nhà"),
    INVALID_RENTAL_TYPE("Hình thức cho thuê không hợp lệ");

    private final String message;
}
