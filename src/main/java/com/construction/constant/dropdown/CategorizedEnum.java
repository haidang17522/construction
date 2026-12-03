package com.construction.constant.dropdown;

import java.util.List;

/**
 * Enum có thể chia nhỏ thành nhiều nhóm để phục vụ dropdown.
 *
 * <p>Mỗi giá trị của enum khai báo thuộc nhóm nào qua
 * {@link #valuesByCategory(String)}. Khi client gửi
 * {@code ?categories=A,B}, service sẽ hợp nhất danh sách của các nhóm theo
 * đúng thứ tự client gửi và loại bỏ trùng.</p>
 *
 * <p>Ví dụ: {@code GET /v1/dropdowns/subject-type?categories=CUSTOMER_IND,CUSTOMER_ORG}</p>
 *
 * <p>Enum không implement interface này thì không hỗ trợ tham số
 * {@code categories}; service sẽ trả về toàn bộ giá trị như cũ.</p>
 */
public interface CategorizedEnum extends BaseEnum {

    /**
     * Trả về các giá trị thuộc nhóm {@code category}, theo thứ tự khai báo.
     *
     * @param category tên nhóm
     * @return danh sách giá trị thuộc nhóm; rỗng nếu không có nhóm này
     */
    List<? extends CategorizedEnum> valuesByCategory(String category);

    /**
     * Tên nhóm được hỗ trợ, dùng để kiểm tra param và gợi ý cho client.
     *
     * @return danh sách tên nhóm
     */
    List<String> supportedCategories();
}
