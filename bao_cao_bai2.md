# Báo Cáo Bài 2: Hoàn kho khi Hủy đơn (Inventory Management)

## Phần 1 - Phân tích
**Vấn đề:** 
Khi không sử dụng Transaction, Hibernate/JDBC sẽ chạy ở chế độ Auto-commit (tự động lưu ngay lập tức). Nếu lệnh cập nhật trạng thái đơn hàng (lệnh 1) thành công nhưng lệnh hoàn kho (lệnh 2) thất bại, lệnh 1 đã bị "ghi chết" vào Database và không thể quay lui (rollback).

**Hệ quả:** 
Trạng thái đơn hàng đã chuyển thành `CANCELLED` nhưng kho không được cộng lại số lượng. Sản phẩm đó sẽ "biến mất" khỏi hệ thống bán hàng vì thực tế trong kho vẫn còn nhưng trên hệ thống báo hết, dẫn đến việc thất thoát hàng hóa và mất cơ hội kinh doanh.

## Phần 2 - Thực thi Code
Code xử lý Hủy đơn hàng và Hoàn kho an toàn với Transaction:

```java
public void cancelOrder(Long orderId) {
    Session session = HibernateUtils.getSessionFactory().openSession();
    Transaction tx = session.beginTransaction();

    try {
        Order order = session.get(Order.class, orderId);
        if (order == null) {
            throw new Exception("Đơn hàng không tồn tại!");
        }

        // Bước 1: Hủy đơn hàng
        order.setStatus("CANCELLED");

        // Bước 2: Hoàn kho (Giả sử đơn hàng có 1 sản phẩm chính)
        Product product = session.get(Product.class, order.getProductId());
        product.setStock(product.getStock() + order.getQuantity());

        tx.commit();
    } catch (Exception e) {
        if (tx != null) tx.rollback();
        System.out.println("Lỗi: " + e.getMessage());
    } finally {
        session.close();
    }
}
```