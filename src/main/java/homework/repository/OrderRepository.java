package homework.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Modifying
    @Transactional
    @Query("UPDATE Order o SET o.status = 'CANCELLED' WHERE o.id = :orderId")
    void cancelFraudulentOrder(@Param("orderId") Long orderId);
}
//Phần 1 – Phân tích logic
//
//Nguyên nhân chính khiến câu lệnh UPDATE không tác động được vào cơ sở dữ liệu nằm ở cơ chế hoạt động của Spring Data JPA.
//
//Trong Spring Data JPA, các phương thức sử dụng @Query mặc định được hiểu là truy vấn đọc dữ liệu (SELECT). Tuy nhiên,
// câu lệnh trong bài lại là một câu lệnh UPDATE – tức là truy vấn làm thay đổi dữ liệu. Khi không có annotation bổ sung,
// framework sẽ không nhận diện đây là một truy vấn ghi (write query), ফলে nó không thực thi việc cập nhật xuống database.
//
//Ngoài ra, các thao tác thay đổi dữ liệu như UPDATE, DELETE còn yêu cầu phải được thực thi trong một transaction.
// Nếu không có transaction, thay đổi sẽ không được commit xuống database, dẫn đến việc dữ liệu không bị thay đổi dù hệ thống
// không báo lỗi.
//
//Vì vậy, dù method được gọi thành công và không có exception, nhưng thực tế câu lệnh UPDATE không được thực thi đúng cách,
// khiến trạng thái đơn hàng trong database vẫn giữ nguyên là PROCESSING.