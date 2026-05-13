package com.re.service;

import com.re.entity.Order;
import com.re.entity.Product;
import com.re.util.HibernateUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class OrderService {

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
}
