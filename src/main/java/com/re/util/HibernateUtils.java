package com.re.util;

import org.hibernate.SessionFactory;

// lớp giả lập để không hiển thị lỗi trong code ( đề bài chỉ yêu cầu làm file md và sửa lại code không kêu làm hoàn chỉnh)
public class HibernateUtils {
    private static final SessionFactory sessionFactory = null;

    public static SessionFactory getSessionFactory(){
        return sessionFactory;
    }
}
