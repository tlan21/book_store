package com.library.management.sql;
import java.util.ArrayList;
import java.util.List;
public class QueryCollector {
    private static final ThreadLocal<List<String>> TL = ThreadLocal.withInitial(ArrayList::new);

    public static void add(String sql) { TL.get().add(sql); }

    /** Lấy toàn bộ SQL trong request hiện tại và clear */
    public static String drainAsString() {
        List<String> list = TL.get();
        TL.remove();
        return String.join(";\n", list);
    }

    /** Chủ động clear khi bắt đầu request (tuỳ chọn) */
    public static void clear() { TL.remove(); }
}
